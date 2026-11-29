package com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/** Strict, typed model intent. World and ticket validation belong to shared rules. */
public abstract class WhaleCommand {
    public enum Mode { LOCAL, TACTICAL, DIRECT }
    public enum Tactic { PRESSURE, FLANK, KITE, DEFEND, REPOSITION, RECOVER, PREDICT }
    public enum Action { MOVE, ATTACK, CAST, WAIT, COMMAND }
    public enum Order { MOVE_TO, FOCUS }
    public enum Skill { PUNCH, LEAP, SHIELD, RICE, PREDICT_PUNCH, MIRAGE }
    public enum Direction { N, NE, E, SE, S, SW, W, NW }
    public enum Reason { EMPTY, TOO_LONG, MALFORMED_JSON, DUPLICATE_KEY, UNKNOWN_FIELD, INVALID_VALUE, UNSUPPORTED_MODE }

    public static final class Invalid extends IllegalArgumentException {
        private final Reason reason;
        Invalid(Reason reason) { super(reason.name()); this.reason = reason; }
        public Reason reason() { return reason; }
    }
    public static final class Point {
        private final int x, y;
        private Point(int x, int y) { this.x = x; this.y = y; }
        public int x() { return x; }
        public int y() { return y; }
    }
    public static final class Tactical extends WhaleCommand {
        private final Tactic tactic;
        private final String candidateId;
        private Tactical(Tactic tactic, String candidateId, String yell) {
            super(yell);
            this.tactic = tactic; this.candidateId = candidateId;
        }
        public Tactic tactic() { return tactic; }
        public String candidateId() { return candidateId; }
    }
    public static final class Direct extends WhaleCommand {
        private final Action action;
        private final String focus, target, fish;
        private final Point step, destination, cell;
        private final Skill skill;
        private final Direction direction;
        private final Order order;
        private final Boolean overclock;
        private Direct(Action action, String focus, String target, Point step, Point destination,
                       Skill skill, Direction direction, Point cell, String yell, String fish, Order order,
                       Boolean overclock) {
            super(yell);
            this.action = action; this.focus = focus; this.target = target;
            this.step = step; this.destination = destination;
            this.skill = skill; this.direction = direction; this.cell = cell;
            this.fish = fish; this.order = order;
            this.overclock = overclock;
        }
        public Action action() { return action; }
        public String focus() { return focus; }
        public String target() { return target; }
        public Point step() { return step; }
        public Point destination() { return destination; }
        public Skill skill() { return skill; }
        public Direction direction() { return direction; }
        public Point cell() { return cell; }
        public String fish() { return fish; }
        public Order order() { return order; }
        public Boolean overclock() { return overclock; }
    }
    private final String yell;
    private WhaleCommand(String yell) { this.yell = yell; }
    public final String yell() { return yell; }

    /** Cosmetic text must not enter the persistent action trace. */
    public final WhaleCommand withoutYell() {
        if (yell == null) return this;
        if (this instanceof Tactical) {
            Tactical t = (Tactical) this;
            return new Tactical(t.tactic, t.candidateId, null);
        }
        Direct d = (Direct) this;
        return new Direct(d.action, d.focus, d.target, d.step, d.destination, d.skill, d.direction, d.cell, null,
                d.fish, d.order, d.overclock);
    }

    public static String sanitizeYell(String raw) {
        if (raw == null) return null;
        boolean letter = false;
        int length = 0;
        for (int i = 0; i < raw.length(); ) {
            int cp = raw.codePointAt(i);
            int type = Character.getType(cp);
            if (++length > 80 || type == Character.CONTROL || type == Character.FORMAT
                    || type == Character.SURROGATE || type == Character.LINE_SEPARATOR
                    || type == Character.PARAGRAPH_SEPARATOR || "_￥￡€[]{}<>`".indexOf(cp) >= 0) return null;
            letter |= Character.isLetter(cp);
            i += Character.charCount(cp);
        }
        return letter ? raw.trim() : null;
    }

    public static final class Codec {
        public static final int MAX_BODY_BYTES = 2048;
        private Codec() {}
        public static WhaleCommand decode(Mode mode, String visibleText) {
            if (mode == null || mode == Mode.LOCAL) throw new Invalid(Reason.UNSUPPORTED_MODE);
            if (visibleText == null || visibleText.trim().isEmpty()) throw new Invalid(Reason.EMPTY);
            if (visibleText.getBytes(StandardCharsets.UTF_8).length > MAX_BODY_BYTES)
                throw new Invalid(Reason.TOO_LONG);
            Object parsed = new Parser(visibleText).parse();
            Map<String,Object> root = object(parsed);
            if (integer(root.get("version")) != 1) throw new Invalid(Reason.INVALID_VALUE);
            if (mode == Mode.TACTICAL) {
                fields(root, "version", "tactic", "candidateId", "yell");
                return new Tactical(enumeration(Tactic.class, root.get("tactic")), id(root.get("candidateId")), optionalYell(root));
            }
            Action action = enumeration(Action.class, root.get("action"));
            Boolean overclock = root.containsKey("overclock") ? bool(root.get("overclock")) : null;
            String focus = root.containsKey("focus") ? id(root.get("focus")) : null;
            String target = null;
            Point step = null, destination = null, cell = null;
            Skill skill = null;
            Direction direction = null;
            String fish = null;
            Order order = null;
            switch (action) {
                case MOVE:
                    fields(root, "version", "action", "focus", "step", "destination", "overclock");
                    if (root.containsKey("step") == root.containsKey("destination")) throw new Invalid(Reason.INVALID_VALUE);
                    if (root.containsKey("step")) {
                        step = point(root.get("step"), "dx", "dy", 1);
                        if (step.x == 0 && step.y == 0) throw new Invalid(Reason.INVALID_VALUE);
                    } else destination = point(root.get("destination"), "x", "y", 6);
                    break;
                case ATTACK:
                    fields(root, "version", "action", "focus", "target", "overclock");
                    target = id(root.get("target"));
                    if (focus != null && !focus.equals(target)) throw new Invalid(Reason.INVALID_VALUE);
                    break;
                case CAST:
                    fields(root, "version", "action", "focus", "skill", "aim", "yell", "overclock");
                    skill = enumeration(Skill.class, root.get("skill"));
                    if (skill == Skill.RICE || skill == Skill.MIRAGE) {
                        if (root.containsKey("aim") || (skill == Skill.MIRAGE && focus != null)) {
                            throw new Invalid(Reason.INVALID_VALUE);
                        }
                    } else {
                        Map<String,Object> aim = object(root.get("aim"));
                        if (skill == Skill.LEAP) {
                            fields(aim, "cell");
                            cell = point(aim.get("cell"), "x", "y", 6);
                        } else {
                            fields(aim, "direction");
                            direction = enumeration(Direction.class, aim.get("direction"));
                        }
                    }
                    break;
                case WAIT:
                    fields(root, "version", "action", "focus", "overclock");
                    break;
                case COMMAND:
                    fish = id(root.get("fish"));
                    order = enumeration(Order.class, root.get("order"));
                    if (order == Order.MOVE_TO) {
                        fields(root, "version", "action", "fish", "order", "destination", "yell", "overclock");
                        destination = point(root.get("destination"), "x", "y", 6);
                    } else {
                        fields(root, "version", "action", "fish", "order", "target", "yell", "overclock");
                        target = id(root.get("target"));
                    }
                    break;
                default: throw new Invalid(Reason.INVALID_VALUE);
            }
            return new Direct(action, focus, target, step, destination, skill, direction, cell, optionalYell(root), fish, order,
                    overclock);
        }
        private static String optionalYell(Map<String,Object> root) {
            Object value = root.get("yell");
            return value instanceof String ? sanitizeYell((String) value) : null;
        }
        private static Map<String,Object> object(Object value) {
            if (!(value instanceof Map)) throw new Invalid(Reason.INVALID_VALUE);
            @SuppressWarnings("unchecked") Map<String,Object> result = (Map<String,Object>) value;
            return result;
        }
        private static void fields(Map<String,Object> map, String... names) {
            Set<String> allowed = new HashSet<>();
            Collections.addAll(allowed, names);
            for (String name : map.keySet()) if (!allowed.contains(name)) throw new Invalid(Reason.UNKNOWN_FIELD);
        }
        private static int integer(Object value) {
            if (!(value instanceof Integer)) throw new Invalid(Reason.INVALID_VALUE);
            return (Integer) value;
        }
        private static Boolean bool(Object value) {
            if (!(value instanceof Boolean)) throw new Invalid(Reason.INVALID_VALUE);
            return (Boolean) value;
        }
        private static Point point(Object value, String xKey, String yKey, int limit) {
            Map<String,Object> map = object(value);
            fields(map, xKey, yKey);
            if (map.size() != 2) throw new Invalid(Reason.INVALID_VALUE);
            int x = integer(map.get(xKey)), y = integer(map.get(yKey));
            if (x < -limit || x > limit || y < -limit || y > limit || x == 0 && y == 0 && limit == 6)
                throw new Invalid(Reason.INVALID_VALUE);
            return new Point(x,y);
        }
        private static String id(Object value) {
            if (!(value instanceof String)) throw new Invalid(Reason.INVALID_VALUE);
            String id = (String) value;
            if (id.isEmpty() || id.length() > 64 || !id.equals(id.trim())) throw new Invalid(Reason.INVALID_VALUE);
            for (int i = 0; i < id.length(); i++) if (id.charAt(i) < 0x21 || id.charAt(i) > 0x7e)
                throw new Invalid(Reason.INVALID_VALUE);
            return id;
        }
        private static <E extends Enum<E>> E enumeration(Class<E> type, Object value) {
            if (!(value instanceof String)) throw new Invalid(Reason.INVALID_VALUE);
            try { return Enum.valueOf(type, (String) value); }
            catch (IllegalArgumentException ignored) { throw new Invalid(Reason.INVALID_VALUE); }
        }
    }

    /** Small RFC-8259 parser: no coercion, trailing input, duplicate keys or lenient extensions. */
    private static final class Parser {
        private static final Object JSON_NULL = new Object();
        private static final Object NON_INT_NUMBER = new Object();
        private final String text;
        private int pos;
        Parser(String text) { this.text = text; }
        Object parse() {
            skip(); Object value = value(0); skip();
            if (pos != text.length()) throw new Invalid(Reason.MALFORMED_JSON);
            return value;
        }
        private Object value(int depth) {
            if (depth > 8 || pos >= text.length()) throw new Invalid(Reason.MALFORMED_JSON);
            char c = text.charAt(pos);
            if (c == '{') return object(depth+1);
            if (c == '[') return array(depth+1);
            if (c == '"') return string();
            if (c == '-' || c >= '0' && c <= '9') return number();
            if (text.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (text.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (text.startsWith("null", pos)) { pos += 4; return JSON_NULL; }
            throw new Invalid(Reason.MALFORMED_JSON);
        }
        private Map<String,Object> object(int depth) {
            pos++; skip(); Map<String,Object> result = new LinkedHashMap<>();
            if (eat('}')) return result;
            while (true) {
                if (pos >= text.length() || text.charAt(pos) != '"') throw new Invalid(Reason.MALFORMED_JSON);
                String key = string(); skip(); require(':'); skip();
                Object item = value(depth); if (result.containsKey(key)) throw new Invalid(Reason.DUPLICATE_KEY);
                result.put(key,item); skip();
                if (eat('}')) return result;
                require(','); skip();
            }
        }
        private Object array(int depth) {
            pos++; skip(); java.util.List<Object> items = new java.util.ArrayList<>();
            if (eat(']')) return items;
            while (true) {
                items.add(value(depth)); skip();
                if (eat(']')) return items;
                require(','); skip();
            }
        }
        private String string() {
            require('"'); StringBuilder result = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') return completeString(result);
                if (c < 0x20) throw new Invalid(Reason.MALFORMED_JSON);
                if (c == '\\') {
                    if (pos >= text.length()) throw new Invalid(Reason.MALFORMED_JSON);
                    char escaped = text.charAt(pos++);
                    if (escaped == 'u') {
                        if (pos + 4 > text.length()) throw new Invalid(Reason.MALFORMED_JSON);
                        int code;
                        try { code = Integer.parseInt(text.substring(pos,pos+4),16); }
                        catch (NumberFormatException error) { throw new Invalid(Reason.MALFORMED_JSON); }
                        pos += 4; c = (char) code;
                    } else {
                        int offset = "\"\\/bfnrt".indexOf(escaped);
                        if (offset < 0) throw new Invalid(Reason.MALFORMED_JSON);
                        c = "\"\\/\b\f\n\r\t".charAt(offset);
                    }
                }
                result.append(c);
            }
            throw new Invalid(Reason.MALFORMED_JSON);
        }
        private String completeString(StringBuilder value) {
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                if (c >= 0xd800 && c <= 0xdbff) {
                    if (++i == value.length() || value.charAt(i) < 0xdc00 || value.charAt(i) > 0xdfff)
                        throw new Invalid(Reason.MALFORMED_JSON);
                } else if (c >= 0xdc00 && c <= 0xdfff) {
                    throw new Invalid(Reason.MALFORMED_JSON);
                }
            }
            return value.toString();
        }
        private Object number() {
            int begin = pos;
            if (eat('-') && pos >= text.length()) throw new Invalid(Reason.MALFORMED_JSON);
            if (eat('0')) {
                if (pos < text.length() && Character.isDigit(text.charAt(pos))) throw new Invalid(Reason.MALFORMED_JSON);
            } else {
                if (pos >= text.length() || text.charAt(pos) < '1' || text.charAt(pos) > '9')
                    throw new Invalid(Reason.MALFORMED_JSON);
                while (pos < text.length() && text.charAt(pos) >= '0' && text.charAt(pos) <= '9') pos++;
            }
            boolean integral = true;
            if (eat('.')) { integral = false; digits(); }
            if (eat('e') || eat('E')) {
                integral = false;
                if (!eat('+')) eat('-');
                digits();
            }
            if (!integral) return NON_INT_NUMBER;
            try { return Integer.valueOf(text.substring(begin,pos)); }
            catch (NumberFormatException error) { return NON_INT_NUMBER; }
        }
        private void digits() {
            int start = pos;
            while (pos < text.length() && text.charAt(pos) >= '0' && text.charAt(pos) <= '9') pos++;
            if (start == pos) throw new Invalid(Reason.MALFORMED_JSON);
        }
        private void skip() { while (pos < text.length() && " \t\r\n".indexOf(text.charAt(pos)) >= 0) pos++; }
        private boolean eat(char c) { if (pos < text.length() && text.charAt(pos) == c) { pos++; return true; } return false; }
        private void require(char c) { if (!eat(c)) throw new Invalid(Reason.MALFORMED_JSON); }
    }
}
