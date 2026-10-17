"""Cross-process write gate shared by the game backend and admin console."""

import errno
import os
import sqlite3
import threading
import time
from contextlib import contextmanager
from functools import wraps
from http.server import ThreadingHTTPServer
from pathlib import Path

try:
    import fcntl
except ImportError:
    fcntl = None
    import msvcrt


class DatabaseBusyError(RuntimeError):
    """Raised when a write cannot enter the bounded write gate."""


_thread_locks = {}
_thread_locks_guard = threading.Lock()


def _thread_lock(path: Path):
    key = str(path.resolve())
    with _thread_locks_guard:
        return _thread_locks.setdefault(key, threading.Lock())


@contextmanager
def write_gate(path=None, timeout=4.0):
    """Acquire a bounded lock that works across service processes on Linux."""
    if path is None:
        path = os.environ.get(
            "TPD_CLOUD_WRITE_LOCK",
            "/opt/tpd-cloud/cloud_data/talent_cloud.sqlite3.write.lock",
        )
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    thread_lock = _thread_lock(path)
    deadline = time.monotonic() + max(0.0, float(timeout))
    if not thread_lock.acquire(timeout=max(0.0, float(timeout))):
        raise DatabaseBusyError("write gate is busy")

    handle = None
    acquired = False
    try:
        handle = path.open("a+b")
        if fcntl is None and path.stat().st_size == 0:
            handle.write(b"0")
            handle.flush()
        while True:
            try:
                if fcntl is not None:
                    fcntl.flock(handle.fileno(), fcntl.LOCK_EX | fcntl.LOCK_NB)
                else:
                    handle.seek(0)
                    msvcrt.locking(handle.fileno(), msvcrt.LK_NBLCK, 1)
                acquired = True
                break
            except OSError as error:
                if error.errno not in (errno.EACCES, errno.EAGAIN, errno.EDEADLK):
                    raise
                if time.monotonic() >= deadline:
                    raise DatabaseBusyError("write gate is busy") from error
                time.sleep(0.02)
        yield
    finally:
        if handle is not None:
            if acquired:
                if fcntl is not None:
                    fcntl.flock(handle.fileno(), fcntl.LOCK_UN)
                else:
                    handle.seek(0)
                    msvcrt.locking(handle.fileno(), msvcrt.LK_UNLCK, 1)
            handle.close()
        thread_lock.release()


class ClosingConnection(sqlite3.Connection):
    def __exit__(self, *args):
        try:
            return super().__exit__(*args)
        finally:
            self.close()


def connect_database(path):
    return sqlite3.connect(path, timeout=3.0, factory=ClosingConnection)


def database_request(method):
    @wraps(method)
    def handle(self):
        try:
            try:
                return method(self)
            except DatabaseBusyError:
                self._send_json({"ok": False, "error": "server_busy"}, status=503,
                                headers=[("Retry-After", "2")])
            except sqlite3.OperationalError as error:
                busy = "locked" in str(error).lower() or "busy" in str(error).lower()
                self.log_error("Database operation failed: %s", error)
                self._send_json({"ok": False, "error": "server_busy" if busy else "database_error"},
                                status=503 if busy else 500,
                                headers=[("Retry-After", "2")] if busy else None)
        except (BrokenPipeError, ConnectionResetError):
            self.close_connection = True
    return handle


class BoundedHTTPServer(ThreadingHTTPServer):
    daemon_threads = True
    request_queue_size = 64

    def __init__(self, address, handler, max_workers=16):
        self._workers = threading.BoundedSemaphore(max_workers)
        super().__init__(address, handler)

    def process_request(self, request, address):
        if not self._workers.acquire(blocking=False):
            try:
                request.settimeout(1)
                body = b'{"ok":false,"error":"server_busy"}'
                request.sendall(b"HTTP/1.1 503 Service Unavailable\r\n"
                                b"Content-Type: application/json; charset=utf-8\r\n"
                                b"Retry-After: 2\r\nConnection: close\r\nContent-Length: "
                                + str(len(body)).encode() + b"\r\n\r\n" + body)
            except OSError:
                pass
            finally:
                self.shutdown_request(request)
            return
        try:
            request.settimeout(15)
            super().process_request(request, address)
        except Exception:
            self._workers.release()
            raise

    def process_request_thread(self, request, address):
        try:
            super().process_request_thread(request, address)
        finally:
            self._workers.release()
