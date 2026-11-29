/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3FileHandle;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences;
import com.badlogic.gdx.utils.SharedLibraryLoader;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.desktop.cli.AgentMinCliApplication;
import com.shatteredpixel.shatteredpixeldungeon.desktop.cli.AgentMinCliOptions;
import com.shatteredpixel.shatteredpixeldungeon.desktop.cli.AgentMinCliRuntime;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.services.news.NewsImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.UpdateImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates;
import com.watabou.noosa.Game;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Point;

import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DesktopLauncher {

	// Kept until JVM exit: a background save may outlive the window or CLI shutdown hook.
	private static DesktopProfileLock playerLock;

	private static String appTitle() {
		String title = DesktopLauncher.class.getPackage().getSpecificationTitle();
		return title != null ? title : System.getProperty("Specification-Title");
	}

	/** The existing desktop data location, resolved without loading preferences or graphics. */
	public static Path playerDataDirectory() {
		String title = appTitle();
		String home = System.getProperty("user.home");
		String os = System.getProperty("os.name");
		String identity = DesktopLauncher.class.getPackage().getImplementationTitle();
		if (identity == null) identity = System.getProperty("Implementation-Title");
		if (title == null || identity == null) return null;
		String vendor = identity.split("\\.")[1];
		if (SharedLibraryLoader.isWindows) {
			String parent = os.equals("Windows XP") ? "Application Data" : "AppData/Roaming";
			return Paths.get(home, parent, "." + vendor, title).toAbsolutePath();
		}
		if (SharedLibraryLoader.isMac) return Paths.get(home, "Library/Application Support", title).toAbsolutePath();
		if (SharedLibraryLoader.isLinux || os.contains("FreeBSD")) {
			String xdg = System.getenv("XDG_DATA_HOME");
			if (xdg == null) xdg = home + "/.local/share";
			return Paths.get(xdg + "/." + vendor + "/" + title.toLowerCase(Locale.ROOT).replace(" ", "-")).toAbsolutePath();
		}
		return null;
	}

	public static void main (String[] args) {
		final AgentMinCliOptions cliOptions;
		try {
			cliOptions = AgentMinCliOptions.parse(args);
		} catch (IllegalArgumentException invalid) {
			System.err.println("CLI 启动参数无效：" + invalid.getMessage());
			System.exit(2);
			return;
		}

		if (!DesktopLaunchValidator.verifyValidJVMState(args)){
			return;
		}

		//detection for FreeBSD (which is equivalent to linux for us)
		//TODO might want to merge request this to libGDX
		if (System.getProperty("os.name").contains("FreeBSD")) {
			SharedLibraryLoader.isLinux = true;
			//this overrides incorrect values set in SharedLibraryLoader's static initializer
			SharedLibraryLoader.isIos = false;
			SharedLibraryLoader.is64Bit = System.getProperty("os.arch").contains("64") || System.getProperty("os.arch").startsWith("armv8");
		}
		
		final String title = appTitle();
		if (!cliOptions.enabled || cliOptions.player) {
			try {
				Path directory = playerDataDirectory();
				if (directory == null) throw new IOException("PLAYER_DIRECTORY_UNAVAILABLE");
				playerLock = DesktopProfileLock.acquire(directory);
			} catch (IOException failure) {
				System.err.println("游戏资料目录被占用或不可用：" + failure.getMessage());
				System.exit(1);
				return;
			}
		}
		
		Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
			@Override
			public void uncaughtException(Thread thread, Throwable throwable) {
				if (isBenignWindowCloseThrowable(throwable)) {
					System.exit(0);
					return;
				}
				Game.reportException(throwable);
				StringWriter sw = new StringWriter();
				PrintWriter pw = new PrintWriter(sw);
				throwable.printStackTrace(pw);
				pw.flush();
				String exceptionMsg = sw.toString();
				if (cliOptions.enabled) {
					System.err.println(exceptionMsg);
					System.exit(1);
				}
				writeAgentMinCrashLog(exceptionMsg);
				if (agentMinEnabled()) {
					System.exit(1);
				}

				//shorten/simplify exception message to make it easier to fit into a message box
				exceptionMsg = exceptionMsg.replaceAll("\\(.*:([0-9]*)\\)", "($1)");
				exceptionMsg = exceptionMsg.replace("com.shatteredpixel.shatteredpixeldungeon.", "");
				exceptionMsg = exceptionMsg.replace("com.watabou.", "");
				exceptionMsg = exceptionMsg.replace("com.badlogic.gdx.", "");
				exceptionMsg = exceptionMsg.replace("\t", "  "); //shortens length of tabs

				//replace ' and " with similar equivalents as tinyfd hates them for some reason
				exceptionMsg = exceptionMsg.replace('\'', '’');
				exceptionMsg = exceptionMsg.replace('"', '”');

				if (exceptionMsg.length() > 1000){
					exceptionMsg = exceptionMsg.substring(0, 1000) + "...";
				}

				if (exceptionMsg.contains("Couldn’t create window")){
					TinyFileDialogs.tinyfd_messageBox(title + " Has Crashed!",
							title + " was not able to initialize its graphics display, sorry about that!\n\n" +
									"This usually happens when your graphics card has misconfigured drivers or does not support openGL 2.0+.\n\n" +
									"If you are certain the game should work on your computer, please message the developer (Evan@ShatteredPixel.com)\n\n" +
									"version: " + Game.version + "\n" +
									exceptionMsg,
							"ok", "error", false);
				} else {
					TinyFileDialogs.tinyfd_messageBox(title + " Has Crashed!",
							title + " has run into an error it cannot recover from and has crashed, sorry about that!\n\n" +
									"If you could, please email this error message to the developer (Evan@ShatteredPixel.com):\n\n" +
									"version: " + Game.version + "\n" +
									exceptionMsg,
							"ok", "error", false);
				}
				System.exit(1);
			}
		});
		
		Game.version = DesktopLauncher.class.getPackage().getSpecificationVersion();
		if (Game.version == null) {
			Game.version = System.getProperty("Specification-Version");
		}
		
		try {
			Game.versionCode = Integer.parseInt(DesktopLauncher.class.getPackage().getImplementationVersion());
		} catch (NumberFormatException e) {
			Game.versionCode = Integer.parseInt(System.getProperty("Implementation-Version"));
		}

		if (!cliOptions.enabled && UpdateImpl.supportsUpdates()){
			Updates.service = UpdateImpl.getUpdateService();
		}
		if (!cliOptions.enabled && NewsImpl.supportsNews()){
			News.service = NewsImpl.getNewsService();
		}
		
		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		
		config.setTitle( title );

		AgentMinCliRuntime cli = null;
		try {
			Path directory;
			if (cliOptions.enabled) {
				cli = AgentMinCliRuntime.open(cliOptions, cliOptions.player ? playerLock : null);
				directory = cli.directory();
				config.setInitialVisible(!cliOptions.hidden);
				if (cliOptions.hidden) config.disableAudio(true);
			} else {
				directory = playerLock.directory();
			}

			String basePath = directory.toString() + File.separator;
			Files.FileType baseFileType = Files.FileType.Absolute;
			config.setPreferencesConfig( basePath, baseFileType );
			SPDSettings.set( new Lwjgl3Preferences( new Lwjgl3FileHandle(basePath + SPDSettings.DEFAULT_PREFS_FILE, baseFileType) ));
			FileUtils.setDefaultFileProperties( baseFileType, basePath );

			config.setWindowSizeLimits( 720, 400, -1, -1 );
			Point p = SPDSettings.windowResolution();
			DisplayMode displayMode = Lwjgl3ApplicationConfiguration.getDisplayMode();
			p.x = Math.max(720, Math.min(p.x, displayMode.width));
			p.y = Math.max(400, Math.min(p.y, displayMode.height));
			SPDSettings.windowResolution(p);
			config.setWindowedMode( p.x, p.y );

			config.setMaximized(!cliOptions.hidden && !SPDSettings.fullscreen() && SPDSettings.windowMaximized());

			//going fullscreen on launch is a bit buggy
			// so game always starts windowed and then switches in DesktopPlatformSupport.updateSystemUI
			//config.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());

			//records whether window is maximized or not for settings
			DesktopWindowListener listener = new DesktopWindowListener();
			config.setWindowListener( listener );

			config.setWindowIcon("icons/icon_16.png", "icons/icon_32.png", "icons/icon_48.png",
					"icons/icon_64.png", "icons/icon_128.png", "icons/icon_256.png");

			DesktopPlatformSupport platform = cliOptions.hidden ? new DesktopPlatformSupport() {
				@Override public void updateSystemUI() {
					// Keep a real GL surface without saved fullscreen settings showing the test window.
				}
			} : new DesktopPlatformSupport(cliOptions.enabled ? null : WindowsWhaleCredentialStore.open());
			new Lwjgl3Application(cli == null ? new ShatteredPixelDungeon(platform)
					: new AgentMinCliApplication(platform, cli), config);
		} catch (IOException failure) {
			throw new IllegalStateException("CLI 资料目录或监听端口不可用。", failure);
		} finally {
			if (cli != null) cli.close();
		}
	}

	private static boolean isBenignWindowCloseThrowable(Throwable throwable) {
		for (Throwable current = throwable; current != null; current = current.getCause()) {
			String className = current.getClass().getName();
			String message = current.getMessage();
			if ("java.lang.NoClassDefFoundError".equals(className)
					&& message != null
					&& message.contains("com/badlogic/gdx/backends/lwjgl3/Lwjgl3Window$4$1")) {
				for (StackTraceElement element : current.getStackTrace()) {
					if ("com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window$4".equals(element.getClassName())
							&& "invoke".equals(element.getMethodName())) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static void writeAgentMinCrashLog(String exceptionMsg) {
		if (!agentMinEnabled()) {
			return;
		}
		String logPath = System.getenv("AGENTMIN_CRASH_LOG");
		String markerPath = System.getenv("AGENTMIN_CRASH_MARKER");
		String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
		if (logPath != null && logPath.length() > 0) {
			appendText(logPath, "\n===== AgentMin game crash " + time + " =====\n"
					+ "version: " + Game.version + "\n"
					+ exceptionMsg + "\n");
		}
		if (markerPath != null && markerPath.length() > 0) {
			appendText(markerPath, time + "\n");
		}
	}

	private static void appendText(String path, String text) {
		try {
			File file = new File(path);
			File parent = file.getParentFile();
			if (parent != null) {
				parent.mkdirs();
			}
			FileWriter writer = new FileWriter(file, true);
			try {
				writer.write(text);
			} finally {
				writer.close();
			}
		} catch (IOException ignored) {
			// Crash logging must never mask the original crash dialog.
		}
	}

	private static boolean agentMinEnabled() {
		return "true".equalsIgnoreCase(System.getenv("AGENTMIN_ENABLED"));
	}
}
