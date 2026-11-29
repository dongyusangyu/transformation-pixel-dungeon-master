package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class AgentMinPythonClient {

	interface RequestValidity {
		boolean isCurrent();
	}

	private volatile Socket socket;
	private BufferedReader in;
	private BufferedWriter out;

	public synchronized boolean connected() {
		return socket != null && socket.isConnected() && !socket.isClosed();
	}

	synchronized String requestAction(String observation, RequestValidity validity) {
		try {
			if (!validity.isCurrent() || !ensureConnected(validity) || !validity.isCurrent()) {
				return null;
			}
			out.write(observation);
			out.write('\n');
			out.flush();
			String response = in.readLine();
			// EOF clears policy metadata; an I/O error keeps the previous metadata.
			return response == null ? "" : response;
		} catch (IOException e) {
			close();
			AgentMinRuntimeLog.log("python bridge request failed: " + e.getMessage());
			return null;
		}
	}

	public void close() {
		Socket active = socket;
		try {
			if (active != null) active.close();
		} catch (IOException ignored) {
		}
	}

	private boolean ensureConnected(RequestValidity validity) throws IOException {
		if (connected()) {
			return true;
		}
		socket = new Socket();
		// A concurrent disable can now close the socket, including during connect.
		if (!validity.isCurrent()) {
			close();
			return false;
		}
		socket.connect(new InetSocketAddress(AgentMinBridgeConfig.HOST, AgentMinBridgeConfig.PORT), AgentMinBridgeConfig.TIMEOUT_MS);
		socket.setSoTimeout(AgentMinBridgeConfig.TIMEOUT_MS);
		in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
		out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
		AgentMinRuntimeLog.log("python bridge connected: " + AgentMinBridgeConfig.HOST + ":" + AgentMinBridgeConfig.PORT);
		return true;
	}
}
