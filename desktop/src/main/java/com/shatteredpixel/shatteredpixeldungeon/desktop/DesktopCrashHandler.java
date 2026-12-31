package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.shatteredpixel.shatteredpixeldungeon.scenes.SupporterScene;
import com.watabou.noosa.Game;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.awt.AWTError;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.function.Consumer;

/** Must also work before the renderer and message bundles are initialized. */
final class DesktopCrashHandler {
	private DesktopCrashHandler() {}

	static void show(String title, String trace) {
		String name = title == null ? "蜕变地牢" : title;
		String message = prepare(name, trace, report -> {
			StringSelection selection = new StringSelection(report);
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
		});
		try {
			TinyFileDialogs.tinyfd_messageBox(name, message, "ok", "error", false);
		} catch (RuntimeException | LinkageError unavailable) {
			System.err.println(message);
		}
	}

	static String prepare(String name, String trace, Consumer<String> clipboard) {
		Package pkg = DesktopLauncher.class.getPackage();
		String id = pkg.getImplementationTitle();
		if (id == null) id = System.getProperty("Implementation-Title", DesktopLauncher.class.getPackage().getName());
		// Early launch failures may occur before the game has read its manifest.
		String version = Game.version != null ? Game.version : pkg.getSpecificationVersion();
		if (version == null) version = System.getProperty("Specification-Version", "?");
		String code = Game.versionCode != 0 ? Integer.toString(Game.versionCode) : pkg.getImplementationVersion();
		if (code == null) code = System.getProperty("Implementation-Version", "?");
		String details = name + " " + version + " (" + code + ")\n"
				+ "Package: " + id + "\nOS: " + System.getProperty("os.name") + " "
				+ System.getProperty("os.arch") + "   Java: " + System.getProperty("java.version");
		String report = details + "\n---------------------\n" + trace;
		String action;
		try {
			clipboard.accept(report);
			action = "完整错误报告已复制到剪贴板。请将报告和出错前的操作发到任一交流群。";
		} catch (RuntimeException | LinkageError | AWTError unavailable) {
			System.err.println(report);
			action = "剪贴板不可用。请截图并将出错前的操作发到任一交流群。";
		}

		boolean graphics = trace.contains("Couldn’t create window") || trace.contains("Couldn't create window");
		String reason = graphics ? "游戏窗口创建失败，请检查显卡驱动及 OpenGL 2.0 支持。" : "游戏遇到错误，无法继续运行。";
		String summary = trace.replace("\r", "").replace("\t", "  ")
				.replace("com.shatteredpixel.shatteredpixeldungeon.", "")
				.replace("com.watabou.", "").replace("com.badlogic.gdx.", "");
		int limit = Math.min(summary.length(), 1000);
		int lines = 0;
		for (int i = 0; i < limit; i++) {
			if (summary.charAt(i) == '\n' && ++lines == 20) limit = i;
		}
		if (limit < summary.length()) summary = summary.substring(0, limit) + "\n…";
		// tinyfd has trouble with quotes. Keep the clipboard copy intact.
		return (reason + "\n" + action + "\nQQ群 " + SupporterScene.GROUP_ONE + "、"
				+ SupporterScene.GROUP_TWO + "、" + SupporterScene.GROUP_THREE
				+ "\n\n" + details + "\n\n" + summary).replace('\'', '’').replace('"', '”');
	}
}
