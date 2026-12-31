package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.*;
// backwards compatible until v0.9.4, before, returned void (21de6d38)
import static com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.teleportToLocation;
import static java.util.Arrays.copyOfRange;

import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.SpecialPackageStats;
import com.shatteredpixel.shatteredpixeldungeon.journal.TalentCatalog;
// Commands
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
// needed for HelpWindow
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;

import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
// WndTextInput (added in v0.9.4)
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndWhaleChallenge;
// Output
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Scroll of Debug uses ClassLoader to get every class that can be directly created and provides a command interface with which to interact with them.
 *
 *
 * @author  <a href="https://github.com/zrp200/scrollofdebug">
 *              Zrp200
 * @version v2.2.0
 *
 * @apiNote Compatible with Shattered Pixel Dungeon v1.3.0+, and compatible with any LibGDX Shattered Pixel Dungeon version (post v0.8) with minimal changes.
 * **/
@SuppressWarnings({"rawtypes", "unchecked"})
public class ScrollOfDebug extends TestItem {
    public static final String AC_EXECUTE = "EXECUTE";

    {
        image = ItemSpriteSheet.SCROLL_HOLDER;
        defaultAction = AC_EXECUTE;
    }

    static String lastCommand = ""; // used with '!!'

    /** this is where all the game files are supposed to be located. **/
    private static final String ROOT = "com.shatteredpixel.shatteredpixeldungeon";
    private boolean accessDenied;

    private enum Command {
        HELP(null, // ...
                "[COMMAND | all]",
                "Gives more information on commands",
                "Specifying a command after the help will give an explanation for how to use that command."),
        // todo add more debug-oriented commands
        CHANGES(null, "", "Gives a history of changes to Scroll of Debug."),
        // generation commands.
        GIVE(Item.class,
                "<item> [+<level>] [x<quantity>] [-f|--force] [identify|--identify] [<method> [<args..>] ]",
                "Creates and puts into your inventory the generated item",
                "Any method specified will be called prior to collection.",
                "Specifying _level_ will set the level of the item to the indicated amount using Item#level. This is the method called when restoring items from a save file. If it's not giving you want you want, please try passing \"upgrade\" <level> as your method.",
                "_--force_ (or _-f_ for short) will disable all on-pickup logic (specifically Item#doPickUp) that may be affecting how the item gets collected into your inventory.",
                "Generated items keep their natural identification state by default. Use _identify_ or _--identify_ to identify the item before collection."),
        SPAWN(Mob.class,
                "<mob> [x<quantity>|(-p|--place)] [<method>]",
                "Creates the indicated mob and places them on the depth.",
                "Specifying [quantity] will attempt to spawn that many mobs ",
                "_-p_ allows manual placement, though it cannot be combined with a quantity argument."),
        SET(Trap.class,
                "<trap>",
                "Sets a trap at an indicated position"),
        AFFECT(Buff.class,
                "<buff> [<duration>] [<method> [<args..>]]",
                "Allows you to attach a buff to a character in sight.",
                "This can be potentially hazardous if a buff is applied to something that it was not designed for.",
                "Specifying _duration_ will attempt to set the duration of the buff. In the cases of buffs that are active in nature (e.g. buffs.Burning), you may need to call a method to properly set its duration.",
                "The method is called after the buff is attached, or on the existing buff if one existed already. This means you can say \"affect doom detach\" to remove doom from that character."),
        SEED(Blob.class,
                "<blob> [<amount>]",
                "Seed a blob of the specified amount to a targeted tile"),
        USE(Object.class, "<object> method [args]", "Use a specified method from a desired class.",
                "It may be handy to see _inspect_ to see usable methods for your object",
                "If you set a variable from this command, the return value of the method will be stored into the variable."),
        INSPECT(Object.class, "<object>", "Gives a list of supported methods for the indicated class."),
        GOTO(null, "<depth>", "Sends your character to the indicated depth."),
        CHALLENGE(null, "大肥鱼", "Starts Dafeiyu's offline challenge from Surface Town."),
        WARP(null, "[<cell>]", "Targeted teleportation. Optionally takes a cell location, most easily assigned by variable"),
        MACRO(null, "<name>",
                "Store a sequence of scroll of debug commands to a single name",
                "Macros are a way to store and reproduce multiple scroll of debug commands at once.",
                "This is an experimental feature. Anything that prompts the player should be at the last line of a macro.",
                "Macros can call other macros",
                "To take parameters, write '%n', where n is the nth input after the macro name when calling it. For example `mymacro rat` can reference 'rat' via '%1'.",
                "Macros are saved and are kept independent of run."
        ),
        VARIABLES(null,
                "_@_<variable> [ [COMMAND ...] | i[nv] | c[ell] ]",
                "store game objects for later use as method targets or parameters",
                "The variables can be referenced later with their names for the purposes of methods from commands, as well as the _use_ and _inspect_ commands.",
                "You can see all active variable names by typing _@_.",
                "Specifying \"inv\" (or \"i\") will have the game prompt you to select an item from your inventory.",
                "Specifying \"cell\" (or \"c\") will allow you to select a tile. ",
                "When selecting a cell, you may or may not be able to directly select things in the tile you select, depending on the Scroll of Debug implementation.",
                "Please note that variables are not saved when you close the game."
        );

        final Class<?> paramClass;
        final String syntax;
        // a short description intended to fit on one line.
        final String summary;
        // more details on usage. a length of 1 will be treated as an extended description, more will be treated as a list.
        final String[] notes;

        Command(Class<?> paramClass, String syntax, String summary, String... notes) {
            this.paramClass = paramClass;
            this.syntax = syntax;
            this.summary = summary;
            this.notes = notes;
        }

        @Override public String toString() { return name().toLowerCase(); }

        String key(String suffix) {
            return "cmd_" + name().toLowerCase(Locale.ENGLISH) + "_" + suffix;
        }

        String message(String suffix, String fallback) {
            String key = key(suffix);
            return Messages.canget(ScrollOfDebug.class, key) ? Messages.get(ScrollOfDebug.class, key) : fallback;
        }

        String summary() {
            return message("summary", summary);
        }

        String note(int index) {
            return message("note" + (index + 1), notes[index]);
        }

        String documentation() { return documentation(this, syntax, summary()); }
        static String documentation(Object command, String syntax, String description) {
            return String.format("_%s_ %s\n%s", command, syntax, description);
        }

        // adds more information depending on what the paramClass actually is.
        String fullDocumentation(PackageTrie trie, boolean showClasses) {
            String documentation = documentation();
            if(notes.length > 0) {
                documentation += "\n";
                if(notes.length == 1) documentation += "\n" + note(0);
                else for(int i = 0; i < notes.length; i++) documentation += "\n_-_ " + note(i);
            }
            if(showClasses && paramClass != null && !paramClass.isPrimitive() && paramClass != Object.class) {
                documentation += "\n\n_" + Messages.get(ScrollOfDebug.class, "valid_classes") + "_:" + listAllClasses(trie,paramClass);
            }
            return documentation;
        }
        String fullDocumentation(PackageTrie trie) { return fullDocumentation(trie, true); }


        static Command get(String string) { try {
            return string.equals("@") ? VARIABLES :
                    string.equals("挑战") ? CHALLENGE : valueOf(string.toUpperCase(Locale.ROOT));
        } catch (Exception e) { return null; } }
    }

    // -- macro logic
    private static final String MACROS = "debug_macros";
    private static HashMap<String, String> macros = null;

    // always returns non-null value
    private static Map<String, String> getMacros() {
        if (macros == null) {
            macros = new HashMap<>();
        }
        return macros;
    }

    /** creates or modifies macro with value. If value is empty, delete the macro. **/
    public static void setMacro(String macro, String value) {
        getMacros();
        if(value.isEmpty() ? macros.remove(macro) == null : value.equals(macros.put(macro, value))) return;
        Dungeon.saveGame(GamesInProgress.curSlot);
    }

    public static void storeMacrosInBundle(Bundle bundle) {
        Bundle macroBundle = new Bundle();
        for (Map.Entry<String, String> entry : getMacros().entrySet()) {
            macroBundle.put(entry.getKey(), entry.getValue());
        }
        bundle.put(MACROS, macroBundle);
    }

    public static void restoreMacrosFromBundle(Bundle bundle) {
        macros = new HashMap<>();
        if (!bundle.contains(MACROS)) {
            return;
        }
        Bundle macroBundle = bundle.getBundle(MACROS);
        if (macroBundle.isNull()) {
            return;
        }
        for (String key : macroBundle.getKeys()) {
            macros.put(key, macroBundle.getString(key));
        }
    }

    // -- general logic

    // fixme should be able to buffer a store location for a macro
    private String storeLocation;

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_EXECUTE);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_EXECUTE)) {
            openCommandWindow();
        }
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (action.equals(AC_EXECUTE)) {
            return Messages.get(this, "ac_execute");
        }
        return super.actionName(action, hero);
    }

    private void openCommandWindow() {
        GameScene.show(new WndTextInput(Messages.get(this, "input_title"), null, lastCommand, 160, false,
                Messages.get(this, "execute"), Messages.get(this, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if(positive) interpretText(text);
            }
        });
    }

    private String[] handleVariables(String[] input) {
        storeLocation = null;
        if (input.length > 0 && input[0].startsWith(Variable.MARKER)) {
            // drop from the start, save for later.
            storeLocation = input[0];
            if (storeLocation.length() == 1) {
                if (input.length > 1)
                    GLog.w(Messages.get(this, "discarded_args"));
                // list them all
                StringBuilder s = new StringBuilder();
                for (Map.Entry<String, Variable> e : Variable.assigned.entrySet())
                    if (e.getValue().isActive()) {
                        s.append("\n_").append(e.getKey()).append("_ - ").append(e.getValue());
                    }
                GameScene.show(new HelpWindow(Messages.get(this, "active_variables") + "\n" + s));
                return null;
            }
            input = Arrays.copyOfRange(input, 1, input.length);

            // variable-specific actions
            if (input.length == 0) {
                GLog.p("%s = %s", storeLocation, Variable.toString(storeLocation));
                return input;
            }
            String vCommand = input[0].toLowerCase();
            if (vCommand.matches("i(nv(entory)?)?")) {
                Variable.putFromInventory(storeLocation);
                return null;
            } else if (vCommand.matches("c(ell)?")) {
                Variable.putFromCell(storeLocation);
                return null;
            }

        }
        return input;
    }

    /** split text apart, handle !!, store last command **/
    public void interpretText(String text) {
        // !! handling
        {
            Matcher m = Pattern.compile("!!").matcher(text);
            if (m.find()) {
                GLog.newLine();
                GLog.i("> %s", text = m.replaceAll(lastCommand));
                GLog.newLine();
            }
        }
        lastCommand = text;

        String[] initialInput = text.trim().split("[\\s\\p{Zs}]+");
        Callback init = null;

        final String[] input = handleVariables(initialInput);

        if (input == null || input.length == 0) return;

        interpret(input);
    }

    // returns whether a macro exists
    public boolean handleMacro(String[] input) {
        String macro = getMacros().get(input[0]);
        if(macro == null) return false; // only false output of handleMacro

        Pattern argPattern = Pattern.compile("%(\\d)");
        // avoid stupid infinite loops caused by parameter substitution
        // I want to allow it but infinite loops are dumb
        int[] placeholders = new int[input.length];
        Arrays.fill(placeholders, -2); // -2 is unprocessed
        for (int i = 0; i < input.length; i++) {
            if (placeholders[i] > -2) continue; // already processed
            int cur = i;
            StringBuilder loop = new StringBuilder();
            do {
                if (loop.length() > 0) loop.append("->");
                loop.append(cur);
                if (placeholders[cur] != -2) {
                    GLog.n(Messages.get(this, "infinite_parameter_loop", loop));
                    return true;
                }
                Matcher matcher = argPattern.matcher(input[cur]);
                cur = placeholders[cur] = matcher.matches() ? Integer.parseInt(matcher.group(1)) : -1;
            } while(cur >= 0 && placeholders[cur] != -1);
        }
        String[] lines = macro.split("\n");
        for (String line : lines) {
            try {
                while (true) {
                    Matcher argMatcher = argPattern.matcher(line);
                    if (argMatcher.find()) {
                        int index = Integer.parseInt(argMatcher.group(1));
                        argMatcher.reset();
                        line = argMatcher.replaceFirst(input[index]);
                        continue;
                    }
                    break;
                }
                String[] line_input = handleVariables(line.split(" "));
                if (line_input == null) break; // fixme should also indicate end of parsing
                // todo fix for when command isn't actually...given
                GLog.newLine();
                GLog.i("> " + line);

                // interpret until we can't
                if (!interpret(line_input)) {
                    return true;
                }
            } catch (Exception ex) {
                reportException(ex);
                break;
            }
        }
        return true;
    }

    // todo have redirect-able output for better logging
    // command logic
    // returns true if another command is safely called after it.
    // errors generally return false to stop macro flow.
    public boolean interpret(String... input) {
        Command command = Command.get(input[0]);

        if (command == null) {
            // fixme drawbacks of the current system make it impossible to verify macro call safety
            if (handleMacro(input)) {
                return true; // dig your own grave...
            }
            if (Dungeon.branch == TowerLevel.BRANCH && Dungeon.isChallenged(Challenges.TEST_MODE)) {
                TowerBossGenerator.Entry boss = TowerBossGenerator.findByName(String.join(" ", input));
                if (boss != null) {
                    int target = Dungeon.scheduleTowerBossOverride(boss.id());
                    if (target == 0) return denyAccess("restricted_access");
                    GLog.p(Messages.get(this, "tower_boss_scheduled",
                            Dungeon.displayDepthLabel(target, TowerLevel.BRANCH), boss.displayName()));
                    return true;
                }
            }
            GLog.w(Messages.get(this, "invalid_command", input[0]));
            return false;
        }

        if (command == Command.CHALLENGE) {
            if (input.length != 2 || !input[1].equals("大肥鱼")) {
                GLog.w(Messages.get(this, "challenge_usage"));
            } else if (!WndWhaleChallenge.openFromDebugScroll()) {
                GLog.w(Messages.get(this, "challenge_unavailable"));
            }
            return false; // Stop the macro at the pre-battle input boundary.
        }
        if(command == Command.CHANGES) {
            GameScene.show(new HelpWindow(Messages.get(this, "changelog")));
        }
        else if(command == Command.HELP) {
            String output = null;
            boolean all = false;
            if (input.length > 1) {
                // we only care about the initial argument.
                Command cmd = Command.get(input[1]);
                if (cmd != null) output = cmd.fullDocumentation(getTrie());
                else all = input[1].equalsIgnoreCase("all");
            }
            if (output == null) {
                StringBuilder builder = new StringBuilder();
                for (Command cmd : Command.values()) {
                    if (all) {
                        // extensive. help is omitted because we are using help.
                        if (cmd != Command.HELP) {
                            builder.append("\n\n")
                                    .append(cmd.fullDocumentation(getTrie(), false));
                        }
                    } else {
                        // use documentation. (show syntax in addition to description)
                        builder.append('\n').append(cmd.documentation()).append('\n');
                    }
                }
                output = builder.toString().trim();
            }
            GameScene.show(new HelpWindow(output));
            return false;
        }
        else if (command == Command.MACRO) {
            getMacros();
            if (input.length == 1) {
                StringBuilder msg = new StringBuilder();
                msg.append(command.documentation());
                if(!macros.isEmpty()) {
                    msg.append("\n_").append(Messages.get(this, "defined_macros")).append("_:");
                    for(String macro : macros.keySet()) {
                        msg.append("\n_-_ ").append(macro);
                    }
                }
                GameScene.show(new HelpWindow(msg.toString()));
                return false;
            }
            final String macro = input[1];
            boolean macroExists = macros.containsKey(macro);
            String failureReason =
                    macroExists ? null : // avoid checks if it already exists
                            Command.get(macro) != null ? Messages.get(this, "macro_failure_existing") :
                                    // should I print out the offending part???
                                    !macro.matches("[A-Za-z_][\\w$_]*") ? Messages.get(this, "macro_failure_name")
                                            : null;
            if (failureReason != null) {
                GLog.n(Messages.get(this, "invalid_macro_name", failureReason));
            } else GameScene.show(new WndTextInput(
                    Messages.get(this, "macro_title", input[1]), Messages.get(this, "macro_body"),
                    macroExists ? macros.get(macro) : "",
                    Integer.MAX_VALUE, // ????
                    true, Messages.get(this, "confirm"), Messages.get(this, "cancel")
            ) {
                @Override public void onSelect(boolean positive, String text) {
                    if (positive) setMacro(macro, text);
                }
            });
            return false;
        }
        else if (command == Command.WARP) {
            Object storedVariable = input.length > 1 ? Variable.get(input[1]) : null;
            if (storedVariable instanceof Integer) {
                // backport note: prior to 1.0.0 there was no return value
                return teleportToLocation(hero, (int)storedVariable);
            }
            else if (input.length > 1) {
                GLog.w(Messages.get(this, "invalid_argument", storedVariable == null ? input[1] : storedVariable));
            } else {
                GameScene.selectCell(new CellSelector.Listener() {
                    @Override
                    public void onSelect(Integer cell) {
                        if (cell != null) teleportToLocation(hero, cell);
                    }

                    @Override
                    public String prompt() {
                        return Messages.get(ScrollOfDebug.class, "prompt_warp");
                    }
                });
            }
            return false;
        }
        else if(input.length > 1) {
            Object storedVariable = Variable.get(input[1]);

            if(command == Command.GOTO) {
                if(storedVariable instanceof Integer) {
                    gotoDepth((Integer)storedVariable);
                }
                else try {
                    gotoDepth(Integer.parseInt(input[1]));
                } catch (NumberFormatException e) {
                    GLog.w(Messages.get(this, "invalid_depth", input[1]));
                    // should I report this exception too?
                    // false to stop at failure
                    return false;
                }
                return true;
            }

            Class _cls = storedVariable != null ? storedVariable.getClass()
                    : getTrie().findClass(input[1], command.paramClass);

            if(command == Command.INSPECT || command == Command.USE && input.length == 2) {
                Class cls = _cls;
                if(cls == null) {
                    Command c = Command.get(input[1]);
                    if(c != null) cls = c.paramClass;
                }
                if(cls != null) {
                    boolean isGameClass = cls.getName().contains(ROOT); // dirty hack to allow seeing methods for out of package stuff
                    StringBuilder message = new StringBuilder();
                    for(Map.Entry<Class,Set<Method>> entry : hierarchy(cls).entrySet()) {
                        Class inspecting = entry.getKey();
                        String className = inspecting.getName();
                        if (isGameClass) {
                            int i = className.indexOf(ROOT);
                            if(i == -1) continue;
                            className = className.substring(i+ROOT.length()+1);
                        }
                        message.append("\n\n_").append(className).append("_");
                        Object[] enumConstants = inspecting.getEnumConstants();
                        if(enumConstants != null) for(Object member : entry.getKey().getEnumConstants()) {
                            message.append("\n_->_ ").append(member.toString().replaceAll("_"," "));
                        }
                        for(Field f : inspecting.getFields()) {
                            if(f.isEnumConstant()) continue;
                            if(f.getDeclaringClass() != inspecting) continue;
                            int modifiers = f.getModifiers();
                            Class t = f.getType();
                            // wonder if this should be sorted (possibly static -> instance)
                            // also need to revisit the use of symbols, - is duplicated inappropriately.
                            message.append("\n_")
                                    .append(Modifier.isStatic(modifiers) ? '-' : '#')
                                    .append('_').append(f.getName().replaceAll("_"," "));
                            if(Modifier.isFinal(modifiers)) {
                                boolean showValue = Modifier.isStatic(modifiers);
                                if(showValue) try {
                                    // no point in showing if we're just going to get a meaningless hash
                                    showValue = t.isPrimitive()
                                            || t.getMethod("toString")
                                            .getDeclaringClass() != Object.class;
                                } catch (NoSuchMethodException e) { showValue = false; }
                                if(showValue) try {
                                    message.append("=").append(f.get(null));
                                } catch (IllegalAccessException e) {/* do nothing*/}
                                else {
                                    message.append(": ").append(t.getSimpleName());
                                }
                            } else {
                                // this signifies that the getter can be accessed this way. hopefully no one was dumb enough to duplicate the name.
                                message.append(" [<")
                                        .append(f.getType().getSimpleName())
                                        .append(">]");
                            }
                        }
                        for(Method m : entry.getValue()) {
                            message.append("\n_").append(Modifier.isStatic(m.getModifiers()) ? '*' : '-').append("_")
                                    .append(m.getName());
                            Class[] types = m.getParameterTypes();
                            int left = types.length;
                            for(Class c : m.getParameterTypes()) {
                                StringBuilder param = new StringBuilder("<");
                                param.append(c.getSimpleName().toLowerCase());
                                // varargs handling. Not supported, but...maybe someday?
                                if(--left == 0 && m.isVarArgs()) param.append("..");
                                param.append('>');
                                // optional handling, currently only hero is handled.
                                // todo have similar methods be merged, with the offending parameters marked as optional.
                                if(c == Hero.class || c != Object.class && c.isInstance(Dungeon.level)) {
                                    param.insert(0,'[').append(']');
                                }
                                message.append(' ').append(param);
                            }
                        }
                    }
                    GameScene.show(new HelpWindow(
                            Messages.get(this, "inspection_title", input[1])
                                    + message.toString() ));
                    return false;
                }
            }

            final Class cls = _cls;

            if(command == Command.USE && input.length > 2) {
                if (cls == null) {
                    GLog.w(Messages.get(this, "class_not_found", input[1]));
                    return false;
                }
                if (!isDebugTargetAllowed(cls)) return denyAccess("restricted_access");
                Object o =
                        storedVariable != null ? storedVariable : // use the variable if available.
                                cls == Hero.class ? Dungeon.hero :
                                        cls != Object.class && cls.isInstance(Dungeon.level) ? Dungeon.level :
                                                canInstantiate(cls) ? Reflection.newInstance(cls) :
                                                        null;
                if(!executeMethod(o, cls, input, 2)) {
                    if (!accessDenied) GLog.w(Messages.get(this, "method_not_found", cls, input[2]));
                    return false;
                }
                return true;
            }

            boolean valid = true;
            Object o = null; try {
                o = Reflection.newInstanceUnhandled(cls);
                if(o != null) Variable.put(storeLocation, o);
            } catch (Exception e) { valid = false; }
            if (valid) switch (command) {
                case SPAWN: Mob mob = (Mob)o;
                    // process args
                    int quantity = 1;
                    boolean manualPlace = false;
                    boolean qSpecified = false;
                    if(input.length > 2) {
                        String opt = input[2];
                        // is this a forced use of regex?
                        Matcher matcher = Pattern.compile("x(\\d+)").matcher(opt);
                        if(matcher.find()) {
                            quantity = Integer.parseInt(matcher.group(1));
                            qSpecified = true;
                        } else if(opt.matches("-p|--place")) {
                            manualPlace = true;
                        }
                    }
                    if(manualPlace) {
                        GameScene.selectCell(new CellSelector.Listener() {
                            @Override public String prompt() {
                                return Messages.get(ScrollOfDebug.class, "prompt_place_mob", mob.name());
                            }
                            @Override public void onSelect(Integer cell) {
                                if(cell == null) return;
                                // damn it evan for making me copy paste this
                                if(level.findMob(cell) != null
                                        || !level.passable[cell]
                                        || level.solid[cell]
                                        || !level.openSpace[cell] && mob.properties().contains(Char.Property.LARGE)
                                ) {
                                    GLog.w(Messages.get(ScrollOfDebug.class, "cannot_place_mob", mob.name()));
                                    return;
                                }
                                mob.pos = cell;
                                GameScene.add(mob);
                                // doing this means that I can't actually let you select cells for methods; it'll be immediately cancelled.
                                executeMethod(mob,input,3);
                                GLog.w(Messages.get(ScrollOfDebug.class, "spawned", mob.name()));
                            }
                        });
                        return false; // DO NOT USE THIS IN MACROS DO NOT USE THIS IN MACROS
                    } else {
                        int spawned = 0;
                        boolean canExecute = true;
                        // nonstandard for loop that generates mobs. first mob is the original one.
                        for(Mob m = mob; m != null && spawned++ < quantity; m = (Mob)Reflection.newInstance(cls)) {
                            m.pos = level.randomRespawnCell(m);
                            if(m.pos == -1) break;
                            GameScene.add(m);
                            // if it fails we don't want to flood the screen with messages.
                            if(canExecute) canExecute = executeMethod(m, input, qSpecified?3:2);
                        }
                        spawned--;
                        GLog.w(Messages.get(this, "spawned_count", mob.name(), spawned));
                    }
                    return true;
                case SET:
                    Trap t = (Trap)o;
                    GameScene.selectCell(new CellSelector.Listener() {
                        @Override
                        public void onSelect(Integer cell) {
                            if(cell ==  null || cell == -1) return;
                            // currently manually set traps are always revealed.
                            Dungeon.level.setTrap(t.set(cell).reveal(), cell);
                            Level.set(cell, Terrain.TRAP);
                        }
                        @Override public String prompt() {
                            return Messages.get(ScrollOfDebug.class, "prompt_set_trap");
                        }
                    });
                    return false; // game selectors do not stack well
                case GIVE: Item item = (Item)o;
                    // todo add enchants/glyphs for weapons/armor?
                    // process modifiers left to right (so later ones have higher precedence)
                    boolean collect = false;
                    boolean identify = false;
                    int methodIndex = input.length;
                    for (int i = 2; i < input.length; i++) {
                        if (isGiveIdentificationOption(input[i])) {
                            identify = true;
                        } else if (input[i].startsWith("--force") || input[i].equalsIgnoreCase("-f")
                                || input[i].matches("[\\-x+]\\d+")) {
                            continue;
                        } else {
                            methodIndex = i;
                            break;
                        }
                    }
                    if (identify) {
                        item.identify();
                    }
                    for(int i=2; i < methodIndex; i++) {
                        if(input[i].startsWith("--force") || input[i].equalsIgnoreCase("-f")) {
                            collect = true;
                        }
                        else if(input[i].matches("[\\-x+]\\d+")) {
                            switch (input[i].charAt(0)) {
                                case 'x':
                                    item.quantity(Integer.parseInt(input[i].substring(1)));
                                    break;
                                case '-':
                                case '+':
                                    item.level(Integer.parseInt(input[i]));
                                    break;
                            }
                        }
                    }
                    if (methodIndex < input.length && !executeMethod(item,input,methodIndex)) {
                        GLog.w(Messages.get(this, "unrecognized_option", input[methodIndex]));
                        return interpret("help", input[0]);
                    }
                    Item toPickUp = collect ? new Item() {
                        // create wrapper item that simulates doPickUp while actually just calling collect.
                        { image = item.image; }
                        @Override public boolean collect(Bag container) {
                            return item.collect(container);
                        }
                    } : item;
                    String itemName = item.name();
                    if (toPickUp.doPickUp(curUser)) {
                        // ripped from Hero#actPickUp, kinda.
                        boolean important = item.unique && (item instanceof Scroll || item instanceof Potion);
                        String pickupMessage = Messages.get(curUser, "you_now_have", itemName);
                        if(important) GLog.p(pickupMessage); else GLog.i(pickupMessage);
                        // attempt to nullify turn usage.
                        curUser.spend(-curUser.cooldown());
                    } else {
                        GLog.n(Messages.get(curUser, "you_cant_have", itemName));
                    }
                    return true;
                case AFFECT:
                    Buff buff = (Buff)o;
                    // fixme perhaps have special logic for when additional arguments in general are passed to non-flavor buffs.
                    GameScene.selectCell(new CellSelector.Listener() {
                        @Override public String prompt() {
                            return Messages.get(ScrollOfDebug.class, "prompt_affect_char");
                        }
                        @Override public void onSelect(Integer cell) {
                            Char target;
                            if(cell == null || cell == -1 || (target = Actor.findChar(cell)) == null) return;
                            Buff added = null;
                            int index = 2;

                            boolean success = false;

                            if (index < input.length
                                    && (input[index].equalsIgnoreCase("detach")
                                    || input[index].equalsIgnoreCase("remove"))) {
                                Buff existing = target.buff(cls);
                                if (existing != null) existing.detach();
                                return;
                            }

                            if(index >= input.length)
                            {
                                // no additional arguments.
                                added = Buff.affect(target, cls);
                            }
                            else {
                                if(buff instanceof FlavourBuff) {
                                    try {
                                        added = Buff.affect(target,cls,Float.parseFloat(input[index]));
                                        index++;
                                    } catch (NumberFormatException e) {
                                        added = Buff.affect(target,cls);
                                    }
                                } else {
                                    added = Buff.affect(target, cls);
                                    // check some common methods for active buffs
                                    String[] methodNames = {"set", "reset", "prolong", "extend"};
                                    for(String methodName : methodNames) {
                                        if(success = executeMethod(added, methodName, copyOfRange(input,index,input.length)))
                                            break;
                                    }
                                }
                                // attempt to call a specified method.
                                if(!success &&
                                        index < input.length
                                        && !executeMethod(added, input, index)
                                ) GLog.w(Messages.get(ScrollOfDebug.class, "unsupported_method", input[index]));
                            }
                            if(added == null) {
                                added = Buff.affect(target, cls);
                            }
                            // manual announce.
                            if(added.icon() == BuffIndicator.NONE && !added.announced) {
                                int color; switch(added.type) {
                                    case POSITIVE:
                                        color = CharSprite.POSITIVE;
                                        break;
                                    case NEGATIVE:
                                        color = CharSprite.NEGATIVE;
                                        break;
                                    default:
                                        color = CharSprite.NEUTRAL;
                                }
                                String buffName; try {
                                    // Evan attempted to screw me over by changing toString implementations of buff to a new name() method (see be01254)
                                    // Unfortunately for him, I can just check for it.
                                    buffName = (String)added.getClass()
                                            .getMethod("name")
                                            .invoke(added);
                                } catch(Exception e) { buffName = added.toString(); }
                                target.sprite.showStatus(color, buffName);
                            }
                        }
                    });
                    return false;
                case SEED:
                    int a = 1;
                    if(input.length > 2) try {
                        a = Integer.parseInt(input[2]);
                    } catch (Exception e) {/*do nothing*/}
                    final int amount = a;
                    GameScene.selectCell(new CellSelector.Listener() {
                        @Override public String prompt() {
                            return Messages.get(ScrollOfDebug.class, "prompt_seed_blob");
                        }
                        @Override public void onSelect(Integer cell) {
                            if(cell == null) return;
                            GameScene.add(Blob.seed(cell, amount, (Class<Blob>)cls));
                        }
                    });
                    return false;
            } else {
                GLog.w(Messages.get(this, "entity_not_found", command.paramClass.getSimpleName(), input[1]));
                return false;
            }
        } else {
            // fixme should be able to just call help directly...
            return interpret("help", input[0]); // bring up help for command
        }
        return true;
    }

    /** level transition was implemented in 1.3.0 **/
    private static final boolean before1_3_0;
    static {
        boolean preRework = false;
        try {
            Class.forName(ROOT + ".levels.features.LevelTransition");
        } catch (ClassNotFoundException e) { preRework = true; }
        before1_3_0 = preRework;
    }
    // force sends you to the corresponding depth.
    private static void gotoDepth(int targetDepth) {
            Mob.holdAllies( Dungeon.level );
            try { saveAll(); } catch (IOException e) {
                reportException("Unable to save game!", e);
                return;
            }
            try {
                // needed for certain implementations of this mechanic.
                Game.scene().destroy();
            } catch (Exception e) {
                // if it fails for some unknown reason I really don't care, move on.
                Game.reportException(e);
            }
            // if ascending, don't bother loading levels in between
            final int startDepth = depth;
            Level level;
            // attempt to load it directly
            depth = targetDepth;
            try {
                level = loadLevel(GamesInProgress.curSlot);
            } catch (IOException needToGenerateLevel) {
                // load each intermediate level to preserve seed generation logic if descending
                depth = startDepth;
                final Level origLevel = level = Dungeon.level;
                final int increment = targetDepth < depth ? targetDepth - depth : 1;
                while (depth != targetDepth) {
                    depth += increment;
                    try {
                        level = loadLevel(GamesInProgress.curSlot);
                    } catch (IOException e) {
                        // generating a new level before the feature rework incremented the level automatically.
                        if (before1_3_0) depth--;
                        level = newLevel();
                        if (depth != targetDepth) try {
                            // need to overwrite Dungeon.level to save a level's generation
                            Dungeon.level = level;
                            Dungeon.saveLevel(GamesInProgress.curSlot);
                        } catch (IOException ex) {
                            // skip to dest level
                            Game.reportException(e);
                            depth = targetDepth - increment;
                        } finally {
                            Dungeon.level = origLevel;
                        }
                    }
                }
            }
            switchLevel(level, -1);
            Game.switchScene(GameScene.class);
    }

    @Override public String desc() {
        StringBuilder builder = new StringBuilder(Messages.get(this, "desc") + "\n\n" + Messages.get(this, "supported_commands"));
        for(Command cmd : Command.values()) builder.append(
                // this should hopefully fit on one line.
                String.format("_- %s_: %s\n", cmd, cmd.summary())
        );
        return builder.append("\n").append(Messages.get(this, "warning"))
                .toString();
    }
    @Override public boolean isIdentified() {
        return true;
    }
    public boolean isKnown() { return true; }
    {
        unique = true;
    }


    private boolean denyAccess(String message) {
        accessDenied = true;
        GLog.w(Messages.get(this, message));
        return false;
    }

    private static boolean isDebugTargetAllowed(Class<?> type) {
        String name = type.getName();
        if (name.equals(ROOT + ".SPDSettings") || name.equals(ROOT + ".SaveManager")
                || name.startsWith(ROOT + ".services.") || name.startsWith(ROOT + ".custom.testmode.Variable")
                || name.startsWith(ROOT + ".custom.testmode.ScrollOfDebug")) return false;
        // Keep game objects and ordinary data usable, without exposing reflection or file APIs.
        return type.getName().startsWith(ROOT + ".")
                || type == Object.class || type == String.class || type == Boolean.class
                || type == Character.class || type == Byte.class || type == Short.class
                || type == Integer.class || type == Long.class || type == Float.class || type == Double.class
                || Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type)
                || Map.Entry.class.isAssignableFrom(type) || type == Bundle.class
                || type == com.watabou.utils.SparseArray.class || type == com.watabou.utils.Point.class
                || type == com.watabou.utils.PointF.class || type == com.watabou.utils.Rect.class;
    }

    private static boolean canMutate(Class<?> type) {
        if (!SPDSettings.isInternalTestRun() || !isDebugTargetAllowed(type)) return false;
        return Item.class.isAssignableFrom(type) || Actor.class.isAssignableFrom(type)
                || Level.class.isAssignableFrom(type) || type == Statistics.class
                || Collection.class.isAssignableFrom(type) || Map.class.isAssignableFrom(type)
                || type == Bundle.class;
    }

    private static boolean isReadMethod(Class<?> type, String name) {
        Class<?> owner = statisticsOwner(type);
        if (owner != null) return isStatisticsRead(owner, name);
        return Arrays.asList("toString", "name", "title", "desc", "description", "info", "hashCode",
                "equals", "size", "isEmpty", "contains", "containsKey", "containsValue", "get", "count",
                "isAlive", "isIdentified", "isKnown", "level", "buffedLvl", "STRReq", "value", "energyVal")
                .contains(name);
    }

    static int normalizeChallengeMask(String text) {
        int mask = Integer.parseInt(text);
        int allowed = 0;
        for (int flag : Challenges.MASKS) allowed |= flag;
        if (mask < 0 || (mask & ~allowed) != 0 || (mask & Challenges.TEST_MODE) == 0) {
            throw new IllegalArgumentException("Invalid testing challenge mask");
        }
        if ((mask & Challenges.EXTREME_ENVIRONMENT) != 0) mask |= Challenges.HARSH_ENVIRONMENT;
        return mask;
    }

    private boolean changeChallenges(String text) throws IOException {
        if (Dungeon.newCycle || !SPDSettings.isInternalTestRun() || hero == null || !hero.isAlive() || !hero.ready || level == null) {
            return denyAccess("restricted_access");
        }
        int next = normalizeChallengeMask(text);
        int previous = Dungeon.challenges;
        Dungeon.challenges = next;
        try {
            Dungeon.saveAll();
        } catch (IOException error) {
            Dungeon.challenges = previous;
            throw error;
        }
        Dungeon.observe();
        return true;
    }

    private static Class<?> statisticsOwner(Class<?> type) {
        for (Class<?> parent = type; parent != null; parent = parent.getSuperclass()) {
            for (Class<?> owner = parent; owner != null; owner = owner.getEnclosingClass()) {
                if (owner == Statistics.class || owner == TalentCatalog.class || owner == Journal.class
                        || owner == SpecialPackageStats.class || owner == Rankings.class || owner == Badges.class) {
                    return owner;
                }
            }
        }
        return null;
    }

    private static boolean isStatisticsRead(Class<?> owner, String method) {
        if (Arrays.asList("toString", "name", "ordinal", "equals", "hashCode", "compareTo", "values", "valueOf")
                .contains(method)) return true;
        if (owner == Statistics.class) {
            return method.equals("vaultMirrorPackageChoice") || method.equals("inferLegacySpecialPackageChoice");
        } else if (owner == TalentCatalog.class) {
            return Arrays.asList("entities", "entities2", "title", "next", "totalEntities", "totalSeen",
                    "useCount", "appearanceCount", "useRate", "transformSpellCount", "serverUseCount",
                    "serverAppearanceCount", "serverUseRate", "serverTransformSpellCount", "localStatsBundle")
                    .contains(method);
        } else if (owner == Journal.class) {
            return method.equals("specialPackageStats");
        } else if (owner == SpecialPackageStats.class) {
            return Arrays.asList("count", "totalChoices", "choiceCounts").contains(method);
        } else if (owner == Rankings.class) {
            return Arrays.asList("totalNumber", "wonNumber", "isInHeroHall", "recordsForCycle", "heroHallRecords", "desc")
                    .contains(method);
        } else if (owner == Badges.class) {
            return Arrays.asList("totalUnlocked", "isUnlocked", "allUnlocked", "showCompletionProgress", "title", "desc")
                    .contains(method);
        }
        return false;
    }

    private boolean storeMethodResult(Object result, boolean statistics) {
        if (storeLocation == null || result == null) return true;
        // A live map/array would allow a later command to bypass the statistics owner checks.
        if (statistics && !(result instanceof String || result instanceof Number || result instanceof Boolean
                || result instanceof Character || statisticsOwner(result.getClass()) != null)) {
            return denyAccess("statistics_variable");
        }
        Variable.put(storeLocation, result);
        return true;
    }

    // todo change return type to integer to indicate how many spaces were used, possibly add option to force all to be used. This would allow stacking.
    // variant that derives class from the object given
    <T> boolean executeMethod(T obj, String methodName, String... args) {
        return executeMethod(obj, (Class<T>)obj.getClass(), methodName, args);
    }
    // fixme there's no way to know how many arguments were actually used, which forces this to be the last command.
    /** dynamic method execution logic **/
    <T> boolean executeMethod(T obj, Class<? super T> cls, String methodName, String... args) {
        accessDenied = false;
        if (!isDebugTargetAllowed(cls) || obj != null && !isDebugTargetAllowed(obj.getClass())) {
            return denyAccess("restricted_access");
        }
        Class<?> owner = statisticsOwner(obj == null ? cls : obj.getClass());
        if (owner == null) owner = statisticsOwner(cls);
        ArrayList<Method> methods = new ArrayList<>();
        for(Method method : cls.getMethods()) {
            if(args.length > method.getParameterTypes().length) continue; // prevents arbitrary hiding.
            if(method.getName().equalsIgnoreCase(methodName)) methods.add(method);
        }
        Collections.sort(methods, (m1, m2) -> m2.getParameterTypes().length - m1.getParameterTypes().length );
        for(Method method : methods) {
            Class<?> methodOwner = owner != null ? owner : statisticsOwner(method.getDeclaringClass());
            boolean read = isReadMethod(method.getDeclaringClass(), method.getName())
                    && (args.length == 0 || !method.getName().equals("level"));
            boolean badgeValidation = SPDSettings.isInternalTestRun() && method.getDeclaringClass() == Badges.class
                    && method.getName().startsWith("validate");
            if (!read && !badgeValidation && !canMutate(method.getDeclaringClass())) {
                return denyAccess("statistics_read_only");
            }
            Object[] arguments; try { arguments = getArguments(method.getParameterTypes(), args); }
            catch (Exception e) { continue; }
            try {
                Object result = method.invoke(obj, arguments);
                if(result != null) {
                    printMethodOutput(cls,method,method.getModifiers(),result,arguments);
                    return storeMethodResult(result, methodOwner != null);
                }
                return true;
            } catch (Exception e) {
                // fixme distinguish properly between methods that don't exist and methods that failed to call so errors can be reported here
                // this is a straight up guess, and if it doesn't work as expected, remove the if-else clause entirely and just call Game.reportException
                if (e instanceof IllegalArgumentException) {
                    Game.reportException(e);
                } else {
                    reportException(e);
                    break;
                }
            }
        }
        // check if it is actually a field.
        try {
            Field field = null;
            // this is needed because it's currently not case sensitive, while getField() is.
            for(Field f : cls.getFields()) {
                if(f.getName().equalsIgnoreCase(methodName)) {
                    field = f;
                    break;
                }
            }
            if(field == null) return false;
            boolean statistics = owner != null || statisticsOwner(field.getDeclaringClass()) != null;
            if (args.length > 0 && cls == Dungeon.class && field.getName().equals("challenges")) {
                return args.length == 1 && changeChallenges(args[0]);
            }
            if (args.length > 0 && (!canMutate(field.getDeclaringClass()) || Modifier.isFinal(field.getModifiers())
                    || !(field.getType().isPrimitive() || field.getType().isEnum() || field.getType() == String.class))) {
                return denyAccess("statistics_read_only");
            }
            Object result;
            if(args.length == 0) {
                result = field.get(obj);
            }
            // fixme this will need to be revisited when I implement stacking of methods
            else if(args.length == 1) {
                // convert the argument to a proper object and assign
                // fixme should not have to do this much wrangling
                field.set(obj, result=getArguments(new Class[]{field.getType()}, args)[0]);
            } else throw new IllegalArgumentException();
            printMethodOutput(cls,field,field.getModifiers(), result);
            return storeMethodResult(result, statistics);
        } catch(Exception e) {/*not a valid match*/}
        return false;
    }

    static boolean isGiveIdentificationOption(String option) {
        return option.equalsIgnoreCase("identify") || option.equalsIgnoreCase("--identify");
    }
    // shortcut methods that interpret input to get the arguments needed
    <T> boolean executeMethod(T obj, Class<? super T> cls, String[] input, int startIndex) {
        return startIndex < input.length && executeMethod(obj, cls, input[startIndex++], startIndex < input.length
                ? copyOfRange(input, startIndex, input.length)
                : new String[0]
        );
    }
    <T> boolean executeMethod(T obj, String[] input, int startIndex) { return executeMethod(obj, (Class<T>)obj.getClass(), input, startIndex); }

    // prints out the result of a method call.
    static void printMethodOutput(Class cls, Member m, int modifiers, Object result, Object... arguments) {
        String argsAsString = Arrays.deepToString(arguments);
        String argFormat = m instanceof Method ? "(%5$s):" : " =";
        Object display = result;
        if (result != null && result.getClass().isArray()) {
            Object[] elements = new Object[Array.getLength(result)];
            for (int i = 0; i < elements.length; i++) elements[i] = Array.get(result, i);
            display = Arrays.deepToString(elements);
        }
        GLog.w("%s%s%s"+argFormat+" %4$s",
                cls.getSimpleName(),
                Modifier.isStatic(modifiers) ? '.' : '#',
                m.getName(),
                // this displays arrays properly.
                display,
                // snip first and last brace
                argsAsString.substring(1,argsAsString.length()-1)
        );
    }

    // throws an exception if it fails. This removes the need for me to handle errors at all.
    Object[] getArguments(Class[] params, String[] input) throws Exception {
        // todo make a #getArgument(Class, String... input)
        Object[] args = new Object[params.length];
        int j = 0;
        for(int i=0; i < params.length; i++) {
            Class type = params[i];
            args[i] = Variable.get(input[j], type);
            if(args[i] != null) j++; // successful variable call.
            // primitive type checks
            else if (type == int.class || type == Integer.class) {
                args[i] = Integer.parseInt(input[j++]);
            }
            else if (type == char.class || type == Character.class) {
                // check if it's a length of 1. If it is, just use that, otherwise fail.
                String fullStr = input[j++];
                if (fullStr.length() != 1) throw new NumberFormatException("Unable to coerce " + fullStr + "to char");
                args[i] = fullStr.charAt(0);
            }
            else if (type == long.class || type == Long.class)
                args[i] = Long.parseLong(input[j++]);
            // being through, nothing actually uses these (I hope)
            else if (type == short.class || type == Short.class)
                args[i] = Short.parseShort(input[j++]);
            else if (type == byte.class || type == Byte.class)
                args[i] = Byte.parseByte(input[j++]);
            else if (type == double.class || type == Double.class)
                args[i] = Double.parseDouble(input[j++]);
            else if (type == float.class || type == Float.class)
                args[i] = Float.parseFloat(input[j++]);
            else if (type == String.class)
                args[i] = input[j++];
            else if (type == Boolean.class || type == boolean.class) {
                boolean result = Boolean.parseBoolean(input[j]);
                // parseBoolean returns false if given invalid input
                if (!result && !"false".equalsIgnoreCase(input[j])) {
                    throw new NumberFormatException(input[j]);
                }
                args[i] = result;
                j++;
            }

            else if(input[j].equalsIgnoreCase("null")) {
                // sometimes you want this.
                args[i] = null;
                j++;
                continue;
            }
            else if (Enum.class.isAssignableFrom(type)) {
                for (String name : new String[]{
                        input[j], input[j].toUpperCase(), input[j].toLowerCase()
                })
                    try {
                        args[i] = Enum.valueOf(type, name);
                    } catch (IllegalArgumentException e) {/*continue*/}
                j++;
            }
            else {
                // note: the only drawback of this is that it makes it harder to pass the class version of hero or level as an Object.
                // -- substitution logic for major dungeon objects
                if(type.isInstance(curUser) && input[j].equalsIgnoreCase("hero")) {
                    type = Hero.class;
                    j++;
                }
                if(type.isInstance(Dungeon.level) && input[j].equalsIgnoreCase("level")) {
                    type = Dungeon.level.getClass();
                    j++; // for easier understanding.
                }

                Class<?> argumentClass = type == Hero.class || Class.class.isAssignableFrom(type)
                        || type == Dungeon.level.getClass() ? null : getTrie().findClass(input[j], type);
                if (argumentClass != null && !isDebugTargetAllowed(argumentClass)) {
                    throw new IllegalArgumentException("Unsupported debug argument type");
                }
                args[i] =
                        type == Hero.class ? curUser :// autofill hero
                        Class.class.isAssignableFrom(type) ? getTrie().findClass(input[j++], Object.class) :
                        type == Dungeon.level.getClass() ? Dungeon.level : // level autofill
                        // blindly instantiate, any error indicates invalid method.
                        Reflection.newInstanceUnhandled(argumentClass);
                if (argumentClass != null) j++;
            }
            // todo determine the exact cases where this is reached.
            if (args[i] == null) throw new IllegalArgumentException("No argument for " + type.getName());
            if (args[i] instanceof Float && !Float.isFinite((Float)args[i])
                    || args[i] instanceof Double && !Double.isFinite((Double)args[i])) {
                throw new NumberFormatException("Non-finite debug argument");
            }
        }
        return args;
    }


    /**
     * force add scroll of debug if in an "indev" build, force remove otherwise
     *
     * this was in GameScene before. Adding this to GameScene is equivalent to the old behavior, and should result in far less conflicts
     * **/
    public static void handleDebug() {
        // by default only added in "indev" builds.
        handleDebug(DeviceCompat.isDebug());
    }
    /** force add scroll of debug if [supported], force remove otherwise **/
    public static void handleDebug(boolean supported) {
        ScrollOfDebug debug = Dungeon.hero.belongings.getItem(ScrollOfDebug.class);
        if(supported) {
            if(debug == null) {
                debug = new ScrollOfDebug();
                if(!debug.collect()) Dungeon.hero.belongings.backpack.items.add(debug);
            }
            if(!Dungeon.quickslot.contains(debug)) {
                for(int slot = 0; slot < Dungeon.quickslot.SIZE; slot++) if(Dungeon.quickslot.getItem(slot) == null) {
                    Dungeon.quickslot.setSlot(slot, debug);
                    break;
                }
            }
        } else if(debug != null) {
            // attempt to remove scroll of debug automatically.
            debug.detachAll(Dungeon.hero.belongings.backpack);
            Dungeon.quickslot.clearItem(debug);
        }
    }

    TreeMap<Class,Set<Method>> hierarchy(Class base) {
        TreeMap<Class, Set<Method>> map = new TreeMap<>((c1, c2) -> {
            int res = 0;
            if (c1.isAssignableFrom(c2)) res++;
            if (c2.isAssignableFrom(c1)) res--;
            return res;
        });
        for (Method m : base.getMethods()) {
            Class key = m.getDeclaringClass();
            Set<Method> value = map.get(key);
            if(value == null) map.put(key, value = new HashSet<>());
            value.add(m);
        }
        return map;
    }

    // ensures name uniqueness for help display. treemap so things are sorted.
    private static class ClassNameMap extends HashMap<String, Class> {
        ArrayList<String> getNames() {
            ArrayList<String> names = new ArrayList<>();
            for(Map.Entry<String,Class> entry : entrySet()) {
                if(entry.getValue() != null) names.add(entry.getKey());
            }
            Collections.sort(names);
            return names;
        }

        @Override public Class put(String key, Class cls) {
            String newKey = key;
            if(containsKey(key)) {
                // null means it's been moved.
                Class existing = get(key);
                if(existing != null) { // if it hasn't already been moved.
                    // assumes we can't create conflicts this way.
                    super.put(key, null);
                    put(extendPath(key,existing), existing);
                }
                newKey = extendPath(key, cls);
            }
            //noinspection StringEquality
            return key == newKey ? super.put(key, cls) : put(newKey, cls);
        }

        private static String extendPath(String name, Class cls) {
            if(cls == null) return name;

            String fullName = cls.getName();

            int right = fullName.indexOf(name);
            if(right == 0) return name;

            int left = fullName.lastIndexOf('$', right-2);
            if(left == -1) left = fullName.lastIndexOf('.', right-2);

            return fullName.substring(left+1, right) + name;
        }
    }

    // reflection logic.

    public static ClassLoader loader = ScrollOfDebug.class.getClassLoader();
    public static volatile PackageTrie trie = null; // loaded when needed.

    static PackageTrie getTrie() {
        if (trie == null) {
            synchronized (ScrollOfDebug.class) {
                if (trie == null) {
                    try {
                        trie = PackageTrie.getClassesForPackage(ROOT);
                    } catch (ClassNotFoundException e) {
                        Game.reportException(e);
                        trie = new PackageTrie(ROOT);
                    }
                }
            }
        }
        return trie;
    }

    static String listAllClasses(PackageTrie trie, Class<?> parent) {
        ClassNameMap names = new ClassNameMap();
        for(Class cls : trie.getAllClasses()) {
            if(parent.isAssignableFrom(cls)) names.put(cls.getSimpleName(), cls);
        }
        StringBuilder result = new StringBuilder();
        if(!names.isEmpty()) {
            for(String name : names.getNames()) if(canInstantiate(names.get(name))) result.append("\n_-_ ").append(name);
        }
        return result.toString();
    }


    // including RKPD2 scrolling window code.
    private static class HelpWindow extends Window {
        private static final int WIDTH_MIN=120, WIDTH_MAX=220, SCROLLBAR_GUTTER=6;
        ScrollPane scrollPane;
        HelpWindow(String message) {
            int width = WIDTH_MIN;

            RenderedTextBlock text = PixelScene.renderTextBlock(6);
            text.text(message, width);
            while (PixelScene.landscape()
                    && text.bottom() > (PixelScene.MIN_HEIGHT_L - 10)
                    && width < WIDTH_MAX) {
                text.maxWidth(width += 20);
            }

            int height = (int)Math.ceil(text.bottom());
            int maxHeight = Math.max(60, (int)(PixelScene.uiCamera.height * 0.7));
            boolean needScrollPane = height > maxHeight;
            if(needScrollPane) height = maxHeight;
            resize((int)Math.ceil(text.width()) + (needScrollPane ? SCROLLBAR_GUTTER : 0), height);
            if(needScrollPane) {
                add(scrollPane = new ScrollPane(new Component()) {
                    {
                        content.add(text);
                    }
                    // vertical margin is required to prevent text from getting cut off.
                    final float VERTICAL_MARGIN = 1;
                    @Override
                    protected void layout() {
                        text.setPos(0, VERTICAL_MARGIN);
                        // also set the width of the scroll pane
                        content.setSize(width = text.right(), text.bottom()+VERTICAL_MARGIN);
                        width += SCROLLBAR_GUTTER; // keep text clear of the scrollbar.
                        super.layout();
                    }
                });
                scrollPane.setSize(width + SCROLLBAR_GUTTER, height);
            }
            else {
                add(text);
            }
        }

        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            // this prevents issues in the full ui mode.
            if(scrollPane != null) scrollPane.setSize(scrollPane.width(), scrollPane.height());
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }
    }

    // report exception via HelpWindow
    // should only be used if it terminates execution of whatever command was running
    // wonder if I should split this into another file...
    public static void reportException(CharSequence msg, Exception e) {
        Game.reportException(e); // also log normally
        // print stack trace directly to help window for faster error identification
        StringWriter s = new StringWriter();
        PrintWriter p = new PrintWriter(s);
        if (msg != null) p.print(msg + "\n\n");
        e.printStackTrace(p);
        GameScene.show(new HelpWindow(s.toString().replace(ROOT + ".", "")));
    }
    public static void reportException(Exception e) { reportException(null, e);}

    /** this checks if we can create this class using Reflection. **/
    public static boolean canInstantiate(Class c) {
        // check if there's a valid constructor
        try { c.getConstructor(); } catch (NoSuchMethodException e) { return false; }
        return !( Modifier.isAbstract(c.getModifiers()) || Reflection.isMemberClass(c) && !Reflection.isStatic(c) );
    }

    private static final String CHANGELOG
        = ""
        +"_2.2.0_:"
            +"\n_-_ Removed LibGDX StringBuilder reliance"
            +"\n_-_ moved GameScene logic to ScrollOfDebug to streamline adding it from subtrees"
            +"\n_-_ Moved interpret and related methods to the top level of Scroll of Debug"
            +"\n_-_ Fixed crash on Android builds"
        +"_2.1.1_:"
            +"\n_-_ Fix _use_ crashing when the class passed to it doesn't exist"
            +"\n_-_ Displayed crash output now filters out the root package to avoid overflowing"
            +"\n"
        +"_2.1.0_:"
            +"\n_-_ Goto now loads intermediate depths. Load time is increased slightly, but is now seed-stable"
            +"\n_-_ Add warp command"
            +"\n"
        +"_2.0.0_:"
            +"\n_-_ Added experimental macro support; macros are chains of commands stored together under an alias, saved between sessions"
            +"\n_-_ Implemented workaround allowing scroll of debug to work even when it can't find any classes"
            +"\n_-_ argument autofill now works with Object parameters, autofills level in more cases, and works with all primitives"
            +"\n_-_ some minor changes to method execution logic, will eventually print errors directly as stack trace in a scrollable window"
            +"\n_-_ fixed formatting in this command"
            +"\n"
        +"_1.2.2_:"
            +"\n_-_ Goto no longer relies on version code in any form."
            +"\n_-_ Variables now attempt to show their ingame name rather than built-in toString."
            +"\n_-_ Seeing the value of a specific variable now uses the same template as when setting them."
            +"\n_-_ Fixed variables being cleared when cancelling a command to set them."
            +"\n_-_ Fixed goto crash when warping to post-v1.3.0 demon halls."
            +"\n_-_ Fixed erroneous assertion in goto description; it does not generate depths in between."
            +"\n"
        +"_1.2.1_:"
            +"\n_-_ Implemented goto, which immediately sends the hero to the targeted depth."
            +"\n_-_ Fixed 1.4.X shattered changes breaking give command text output."
            +"\n"
        +"_1.2.0_:"
            +"\n_-_ Implemented variables! You are now able to store the result of commands that create game objects, as well as anything generated from the use command. You can also store stuff from the map (variable name followed by 'cell' or 'c') and your inventory (variable name followed by 'inv' or 'i')."
            +"\n_-_ Adjusted some descriptions of commands, and added more detail to their extended descriptions."
            +"\n_- help all_ no longer displays all usable classes for every command. To get the functionality, please use _help <command>_."
            +"\n_-_ For methods, Level arguments are now optional (autofilled with Dungeon.level)"
            +"\n_-_ You can now pass 'null' to methods."
            +"\n_-_ Fixed info window for Scroll of Debug being too big for most devices."
            +"\n_-_ Fixed cases where hero wouldn't be inferred when used in methods"
            +"\n_-_ Fixed not being able to pass true to methods expecting true or false"
        +"\n\n"
        +"_1.1.1_:"
            +"\n_-_ methods that have less parameters than given arguments are now ignored, preventing inappropriate hiding of fields"
            +"\n_-_ fields are no longer case sensitive"
            +"\n_-_ fixed bug making inspection field types way longer"
            +"\n_-_ Fixed scrollpane issues. Really."
            +"\n_-_ There is, however, a bug caused by resizing your window while a help window is active. So don't do that."
        +"\n\n_1.1.0_:"
            +"\n_-_ Actually fixed scrollpane issues this time"
            +"\n_-_ Added the ability to retrieve and set public fields of objects, though such functionality cannot be used to pass them to methods at this time."
        +"\n\n_1.0.0_:"
            +"\n_-_ Changes to Shattered Pixel Dungeon in v1.3.0 mean scroll of debug no longer directly supports versions before it."
            +"\n_-_ Changed formatting style of commands."
            +"\n_-_ Enumerated types now list their values in _inspect_"
            +"\n_- give_ now only requires a - to give degraded items, rather than +-"
            +"\n_- give_ now rejects more invalid inputs."
            +"\n_-_ Scroll of Debug's add implementation only triggers when it is not in the player's inventory."
            +"\n_-_ Fixed scrollpanes being offset incorrectly in full shpd view"
        +"\n\n\n_0.4.0_:"
            +"\n_-_ Added this command."
            +"\n_-_ Added _use_ command, which can call a desired method on any game class that supports it (see _inspect_ for valid methods)."
            +"\n_-_ Including _!!_ in a command will replace it with the previously written command."
            +"\n_- spawn_ command now supports either a quantity argument or a --place (-p) option for manual placing of the mob."
            +"\n_- spawn_ command now supports methods, which are called directly after placing the mob."
            +"\n_-_ When calling methods that yield output, the output is now displayed in the game log."
            +"\n_-_ Scroll of Debug is now considered unique, and thus will not burn."
            +"\n_-_ Fixed more bugs in class finding for jar version caused by 0.3."
            +"\n_-_ Fixed Hero method arguments not being automatically resolved to the hero."
        +"\n\n\n_0.3.3_:"
            +"\n_-_ Scroll Of Debug now automatically adds itself to the first open quickslot, rather than always quickslot #3."
        +"\n_0.3.1, 0.3.2_:"
            +"\n_-_ Fixed faulty package logic caused by 0.3.0"
        +"\n_0.3.0_:"
            +"\n_-_ Scroll of Debug now works on Android";
}
