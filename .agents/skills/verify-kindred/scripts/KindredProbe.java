import com.kindred.GameMain;
import com.kindred.engine.entity.components.AnimationComponent;
import com.kindred.engine.entity.components.ColliderComponent;
import com.kindred.engine.entity.components.DeadComponent;
import com.kindred.engine.entity.components.ExperienceComponent;
import com.kindred.engine.entity.components.HealthComponent;
import com.kindred.engine.entity.components.NameComponent;
import com.kindred.engine.entity.components.PositionComponent;
import com.kindred.engine.entity.components.WanderAIComponent;
import com.kindred.engine.entity.core.EntityManager;
import com.kindred.engine.level.Level;
import com.kindred.engine.ui.UIButton;
import com.kindred.engine.ui.UIChatDisplay;
import com.kindred.engine.ui.UIComponent;
import com.kindred.engine.ui.UILabel;
import com.kindred.engine.ui.UIPanel;
import com.kindred.engine.ui.UITextInput;
import com.kindred.engine.ui.UIWindowPanel;
import com.kindred.engine.ui.Vector2i;
import com.kindred.game.forest.EnvironmentalSign;
import com.kindred.game.forest.ForestCrisisGreybox;
import com.kindred.game.forest.ForestCrisisState;
import com.kindred.game.forest.ForestCrisisWolfEncounter;
import com.kindred.game.forest.GreyboxPoint;
import com.kindred.game.forest.WolfRuntimeState;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.BufferCapabilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.ImageCapabilities;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Drives the unmodified game through its real key and mouse listeners and its real update and render methods,
 * one tick at a time, without a window. Private members are read by reflection so the game needs no test hooks.
 */
@SuppressWarnings("unchecked")
public class KindredProbe {
    private static final PrintStream CONSOLE = System.out;
    private static final int SCALE = GameMain.SCALE;
    private static final float DELTA = 1f / 60f;
    private static final int RENDER_EVERY = 10;
    private static final Pattern TOKEN = Pattern.compile("\"([^\"]*)\"|(\\S+)");
    private static final Pattern COMPARISON =
            Pattern.compile("(.+?)\\s+(==|!=|<=|>=|<|>|above|below|contains|lacks)\\s+(.+)");

    private final GameMain game;
    private final Path out;
    private final EntityManager entities;
    private final Level level;
    private final ForestCrisisGreybox greybox;
    private final Method update;
    private final Method render;
    private final Map<String, String> saved = new HashMap<>();
    private final List<String> failures = new ArrayList<>();
    private final List<String> shortcuts = new ArrayList<>();
    private final StringBuilder transcript = new StringBuilder();
    private int ticks;
    private int checks;
    private int shots;

    private static final class Abort extends RuntimeException {
        Abort(String message) {
            super(message);
        }
    }

    private static final class OffscreenGame extends GameMain {
        private final BufferedImage window =
                new BufferedImage(WINDOW_WIDTH * SCALE, WINDOW_HEIGHT * SCALE, BufferedImage.TYPE_INT_RGB);
        private final BufferStrategy strategy = new BufferStrategy() {
            @Override
            public BufferCapabilities getCapabilities() {
                return new BufferCapabilities(new ImageCapabilities(false), new ImageCapabilities(false), null);
            }

            @Override
            public Graphics getDrawGraphics() {
                return window.createGraphics();
            }

            @Override
            public boolean contentsLost() {
                return false;
            }

            @Override
            public boolean contentsRestored() {
                return false;
            }

            @Override
            public void show() {
            }
        };

        OffscreenGame() {
            setSize(WINDOW_WIDTH * SCALE, WINDOW_HEIGHT * SCALE);
        }

        @Override
        public BufferStrategy getBufferStrategy() {
            return strategy;
        }
    }

    private record Node(UIComponent component, String text, Rectangle bounds, Rectangle holder, int depth) {
    }

    private KindredProbe(GameMain game, Path out) throws Exception {
        this.game = game;
        this.out = out;
        entities = read(game, "entityManager");
        level = read(game, "level");
        greybox = read(game, "forestCrisisGreybox");
        update = GameMain.class.getDeclaredMethod("update", float.class);
        render = GameMain.class.getDeclaredMethod("render");
        update.setAccessible(true);
        render.setAccessible(true);
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[1]);
        Files.createDirectories(out);
        PrintStream gameOutput = new PrintStream(out.resolve("game-stdout.txt").toFile());
        System.setOut(gameOutput);
        System.setErr(gameOutput);
        int exit;
        try {
            exit = args[0].equals("window") ? window(out, Integer.parseInt(args[2]))
                    : run(out, Files.readAllLines(Path.of(args[2])), Long.parseLong(args[3]));
        } catch (Throwable error) {
            CONSOLE.println("ERROR the probe could not run the game, nothing was verified");
            error.printStackTrace(CONSOLE);
            exit = 2;
        }
        CONSOLE.flush();
        System.exit(exit);
    }

    private static int run(Path out, List<String> script, long seed) throws Exception {
        KindredProbe probe = new KindredProbe(new OffscreenGame(), out);
        probe.seed(seed);
        probe.advance(1);
        String current = "";
        int exit;
        try {
            for (String line : script) {
                current = line.strip();
                if (!current.isEmpty() && !current.startsWith("#")) {
                    probe.execute(current);
                }
            }
            exit = probe.failures.isEmpty() ? 0 : 1;
        } catch (Abort abort) {
            probe.fail(current + ": " + abort.getMessage());
            exit = 1;
        } catch (IllegalArgumentException | IndexOutOfBoundsException error) {
            probe.say("SCRIPT ERROR in '" + current + "': " + error.getMessage());
            exit = 2;
        }
        if (exit != 0) {
            probe.shot("failure");
        }
        return probe.finish(exit);
    }

    private int finish(int exit) throws Exception {
        List<String> errors = loggedErrors(out);
        errors.stream().limit(10).forEach(line -> say("GAME LOG " + line));
        if (!errors.isEmpty() && exit == 0) {
            exit = 1;
        }
        shortcuts.forEach(line -> say("SHORTCUT used, not evidence that a player can get here: " + line));
        say("RESULT " + (exit == 0 ? "PASS" : exit == 1 ? "FAIL" : "ERROR") + " checks=" + checks
                + " failed=" + failures.size() + " gameErrors=" + errors.size() + " ticks=" + ticks
                + " seconds=" + String.format("%.1f", ticks / 60.0) + " out=" + out);
        Files.writeString(out.resolve("transcript.txt"), transcript);
        return exit;
    }

    private static List<String> loggedErrors(Path out) throws Exception {
        Path log = out.resolve("game.log");
        if (!Files.exists(log)) {
            return List.of("game.log is missing, so logged errors could not be checked");
        }
        try (var lines = Files.lines(log)) {
            return lines.filter(line -> line.startsWith("ERROR")).distinct().toList();
        }
    }

    private void execute(String line) throws Exception {
        String[] parts = line.split("\\s+", 2);
        String rest = parts.length > 1 ? parts[1] : "";
        List<String> args = tokens(rest);
        switch (parts[0]) {
            case "tick" -> advance(Integer.parseInt(args.get(0)));
            case "wait" -> advance(Math.round(Float.parseFloat(args.get(0).replace("s", "")) * 60));
            case "press" -> {
                key(args.get(0), true);
                advance(2);
                key(args.get(0), false);
                advance(1);
            }
            case "hold" -> hold(args.get(0), Integer.parseInt(args.get(1)), args.contains("repeat"));
            case "down" -> key(args.get(0), true);
            case "up" -> key(args.get(0), false);
            case "type" -> type(rest);
            case "mouse" -> mouse(MouseEvent.MOUSE_MOVED, integer(args, 0), integer(args, 1));
            case "click" -> click(args);
            case "walk" -> walk(args);
            case "teleport" -> teleport(args, line);
            case "set" -> set(args, line);
            case "save" -> saved.put(args.get(0), value(args.get(1)));
            case "until" -> until(rest);
            case "expect" -> expect(rest);
            case "shot" -> {
                say("shot " + shot(args.isEmpty() ? "shot" : args.get(0)));
                return;
            }
            case "state" -> {
                printState(rest);
                return;
            }
            case "ui" -> {
                printUi();
                return;
            }
            case "check-ui" -> {
                printUiIssues();
                return;
            }
            default -> throw new IllegalArgumentException("unknown command");
        }
        if (!parts[0].equals("expect")) {
            say("ok   " + line);
        }
    }

    private void advance(int count) throws Exception {
        for (int i = 0; i < count; i++) {
            invoke(update, DELTA);
            ticks++;
            if (ticks % RENDER_EVERY == 0) {
                invoke(render);
            }
        }
    }

    private void invoke(Method method, Object... args) throws Exception {
        try {
            method.invoke(game, args);
        } catch (InvocationTargetException wrapped) {
            StackTraceElement at = wrapped.getCause().getStackTrace()[0];
            throw new Abort("game threw " + wrapped.getCause() + " at " + at);
        }
    }

    private void hold(String name, int count, boolean repeat) throws Exception {
        key(name, true);
        for (int i = 1; i <= count; i++) {
            advance(1);
            if (repeat && i >= 30 && i % 2 == 0) {
                key(name, true);
            }
        }
        key(name, false);
        advance(1);
    }

    private void key(String chord, boolean down) {
        String upper = chord.toUpperCase();
        boolean ctrl = upper.startsWith("CTRL+");
        String name = ctrl ? upper.substring(5) : upper;
        int code;
        try {
            code = KeyEvent.class.getField("VK_" + name).getInt(null);
        } catch (ReflectiveOperationException unknown) {
            throw new IllegalArgumentException("unknown key " + chord);
        }
        char typed = name.length() == 1 ? Character.toLowerCase(name.charAt(0))
                : name.equals("SPACE") ? ' ' : KeyEvent.CHAR_UNDEFINED;
        key(code, typed, ctrl ? KeyEvent.CTRL_DOWN_MASK : 0, down);
    }

    private void key(int code, char typed, int modifiers, boolean down) {
        KeyEvent event = new KeyEvent(game, down ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), modifiers, code, typed);
        for (KeyListener listener : game.getKeyListeners()) {
            if (down) {
                listener.keyPressed(event);
            } else {
                listener.keyReleased(event);
            }
        }
    }

    private void type(String text) throws Exception {
        for (char c : text.toCharArray()) {
            int code = KeyEvent.getExtendedKeyCodeForChar(c);
            int modifiers = Character.isUpperCase(c) ? KeyEvent.SHIFT_DOWN_MASK : 0;
            key(code, c, modifiers, true);
            advance(1);
            key(code, c, modifiers, false);
        }
        advance(1);
    }

    private void mouse(int id, int x, int y) throws Exception {
        int button = id == MouseEvent.MOUSE_MOVED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1;
        MouseEvent event = new MouseEvent(game, id, System.currentTimeMillis(), 0,
                x * SCALE, y * SCALE, 1, false, button);
        if (id == MouseEvent.MOUSE_MOVED) {
            for (MouseMotionListener listener : game.getMouseMotionListeners()) {
                listener.mouseMoved(event);
            }
        }
        for (MouseListener listener : game.getMouseListeners()) {
            if (id == MouseEvent.MOUSE_PRESSED) {
                listener.mousePressed(event);
            } else if (id == MouseEvent.MOUSE_RELEASED) {
                listener.mouseReleased(event);
            }
        }
        advance(1);
    }

    private void click(List<String> args) throws Exception {
        int x;
        int y;
        if (args.size() == 2 && args.get(0).matches("\\d+")) {
            x = integer(args, 0);
            y = integer(args, 1);
        } else {
            Rectangle target = target(args);
            x = (int) target.getCenterX();
            y = (int) target.getCenterY();
        }
        mouse(MouseEvent.MOUSE_MOVED, x, y);
        mouse(MouseEvent.MOUSE_PRESSED, x, y);
        mouse(MouseEvent.MOUSE_RELEASED, x, y);
        advance(1);
    }

    private Rectangle target(List<String> args) throws Exception {
        if (args.get(0).equals("chat-input")) {
            return nodes().stream().filter(node -> node.component instanceof UITextInput)
                    .findFirst().orElseThrow(() -> new Abort("no chat input is visible")).bounds;
        }
        String window = args.size() == 3 && args.get(1).equals("in") ? args.get(2) : null;
        for (Node node : nodes()) {
            boolean insideWindow = window == null || nodes().stream().anyMatch(other ->
                    other.component instanceof UIWindowPanel && window.equals(other.text)
                            && other.bounds.contains(node.bounds));
            if (node.component instanceof UIButton && args.get(0).equals(node.text) && insideWindow) {
                return node.bounds;
            }
        }
        throw new Abort("no visible button '" + args.get(0) + "'");
    }

    private void walk(List<String> args) throws Exception {
        GreyboxPoint goal = place(args);
        int within = args.contains("within") ? integer(args, args.indexOf("within") + 1) : 12;
        List<int[]> path = path(goal, within);
        for (int[] tile : path) {
            int size = level.getTileSize();
            step(true, tile[0] * size + size / 2);
            step(false, tile[1] * size + size / 2);
        }
        say("     walked " + path.size() + " tiles, now at " + player().x() + "," + player().y());
    }

    /** Moves one axis at a time with held arrow keys, because the player moves two pixels per tick. */
    private void step(boolean horizontal, int target) throws Exception {
        String held = null;
        int stuck = 0;
        int last = Integer.MIN_VALUE;
        while (true) {
            int at = horizontal ? player().x() : player().y();
            if (Math.abs(at - target) < 2) {
                break;
            }
            String wanted = at < target ? (horizontal ? "RIGHT" : "DOWN") : (horizontal ? "LEFT" : "UP");
            if (!wanted.equals(held)) {
                if (held != null) {
                    key(held, false);
                }
                key(wanted, true);
                held = wanted;
            }
            stuck = at == last ? stuck + 1 : 0;
            if (stuck > 90) {
                key(held, false);
                throw new Abort("player is stuck at " + player().x() + "," + player().y() + ", chat focused: " + value("chat.focused"));
            }
            last = at;
            advance(1);
        }
        if (held != null) {
            key(held, false);
            advance(1);
        }
    }

    private List<int[]> path(GreyboxPoint goal, int within) {
        int size = level.getTileSize();
        int width = level.getWidth();
        int[] start = {player().x() / size, player().y() / size};
        Map<Integer, Integer> cameFrom = new HashMap<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>(List.of(start));
        cameFrom.put(start[1] * width + start[0], -1);
        int goalTile = goal.y() / size * width + goal.x() / size;
        while (!queue.isEmpty()) {
            int[] tile = queue.poll();
            int key = tile[1] * width + tile[0];
            GreyboxPoint centre = new GreyboxPoint(tile[0] * size + size / 2, tile[1] * size + size / 2);
            if (key == goalTile || centre.distanceSquaredTo(goal) <= within * within) {
                List<int[]> path = new ArrayList<>();
                for (int at = key; at != -1; at = cameFrom.get(at)) {
                    path.add(new int[]{at % width, at / width});
                }
                Collections.reverse(path);
                return path;
            }
            for (int[] move : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int[] next = {tile[0] + move[0], tile[1] + move[1]};
                int nextKey = next[1] * width + next[0];
                if (!level.isSolid(next[0], next[1]) && !cameFrom.containsKey(nextKey)) {
                    cameFrom.put(nextKey, key);
                    queue.add(next);
                }
            }
        }
        throw new Abort("no walkable path to " + goal.x() + "," + goal.y());
    }

    private GreyboxPoint place(List<String> args) throws Exception {
        String name = args.get(0);
        if (name.matches("\\d+")) {
            return new GreyboxPoint(integer(args, 0), integer(args, 1));
        }
        return switch (name) {
            case "start" -> greybox.playerStart();
            case "shepherd" -> greybox.shepherdPosition();
            case "farm" -> greybox.shepherdsFarmApproach();
            case "aftermath" -> greybox.attackAftermathPosition();
            case "trail" -> greybox.predatorTrailPosition();
            case "safe-place" -> greybox.safePlaceCenter();
            default -> encounter().wolfStates().stream().filter(wolf -> wolf.id().equals(name))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("unknown place " + name)).position();
        };
    }

    private void teleport(List<String> args, String line) throws Exception {
        GreyboxPoint goal = place(args);
        GreyboxPoint from = player();
        PositionComponent position = entities.getComponent(playerId(), PositionComponent.class);
        position.x += goal.x() - from.x();
        position.y += goal.y() - from.y();
        shortcuts.add(line);
        advance(1);
    }

    private void set(List<String> args, String line) throws Exception {
        if (!args.get(0).equals("hp")) {
            throw new IllegalArgumentException("only 'set hp N' is supported");
        }
        entities.getComponent(playerId(), HealthComponent.class).currentHealth = Float.parseFloat(args.get(1));
        shortcuts.add(line);
        advance(1);
    }

    private void until(String rest) throws Exception {
        Matcher limit = Pattern.compile("(.*)\\s+within\\s+(\\d+)$").matcher(rest);
        if (!limit.matches()) {
            throw new IllegalArgumentException("until needs '<condition> within <ticks>'");
        }
        checks++;
        for (int i = 0; i < Integer.parseInt(limit.group(2)); i++) {
            if (holds(limit.group(1))) {
                return;
            }
            advance(1);
        }
        if (!holds(limit.group(1))) {
            throw new Abort("never happened; " + actual(limit.group(1)));
        }
    }

    private void expect(String condition) throws Exception {
        checks++;
        if (holds(condition)) {
            say("PASS " + condition);
        } else {
            fail(condition + "; " + actual(condition));
        }
    }

    private boolean holds(String condition) throws Exception {
        Matcher match = COMPARISON.matcher(condition);
        if (!match.matches()) {
            throw new IllegalArgumentException("cannot read condition '" + condition + "'");
        }
        String left = value(match.group(1));
        String right = operand(match.group(3).strip());
        return switch (match.group(2)) {
            case "contains" -> left.contains(right);
            case "lacks" -> !left.contains(right);
            case "==" -> same(left, right);
            case "!=" -> !same(left, right);
            case "<", "below" -> Double.parseDouble(left) < Double.parseDouble(right);
            case ">", "above" -> Double.parseDouble(left) > Double.parseDouble(right);
            case "<=" -> Double.parseDouble(left) <= Double.parseDouble(right);
            default -> Double.parseDouble(left) >= Double.parseDouble(right);
        };
    }

    private static boolean same(String left, String right) {
        try {
            return Math.abs(Double.parseDouble(left) - Double.parseDouble(right)) < 0.01;
        } catch (NumberFormatException text) {
            return left.equals(right);
        }
    }

    private String operand(String raw) {
        if (raw.startsWith("$")) {
            return Objects.requireNonNull(saved.get(raw.substring(1)), "nothing saved as " + raw);
        }
        return raw.startsWith("\"") && raw.endsWith("\"") && raw.length() > 1 ? raw.substring(1, raw.length() - 1) : raw;
    }

    private String actual(String condition) throws Exception {
        Matcher match = COMPARISON.matcher(condition);
        return match.matches() ? "was " + value(match.group(1)) : "";
    }

    private String value(String key) throws Exception {
        if (key.equals("ui.issues")) {
            return String.valueOf(uiIssues().size());
        }
        String value = state().get(key);
        if (value == null) {
            throw new IllegalArgumentException("unknown state key " + key + "; run 'state' to list them");
        }
        return value;
    }

    private Map<String, String> state() throws Exception {
        Map<String, String> state = new LinkedHashMap<>();
        int id = playerId();
        GreyboxPoint at = player();
        HealthComponent health = entities.getComponent(id, HealthComponent.class);
        ExperienceComponent xp = entities.getComponent(id, ExperienceComponent.class);
        AnimationComponent animation = entities.getComponent(id, AnimationComponent.class);
        state.put("tick", String.valueOf(ticks));
        state.put("player.x", String.valueOf(at.x()));
        state.put("player.y", String.valueOf(at.y()));
        state.put("player.hp", String.valueOf(health.currentHealth));
        state.put("player.maxHp", String.valueOf(health.maxHealth));
        state.put("player.level", String.valueOf(xp.currentLevel));
        state.put("player.xp", String.valueOf(xp.currentXP));
        state.put("player.xpToNext", String.valueOf(xp.xpToNextLevel));
        state.put("player.dead", String.valueOf(entities.hasComponent(id, DeadComponent.class)));
        state.put("player.attacking", String.valueOf(animation.isAttacking));
        state.put("player.facing", List.of("DOWN", "LEFT", "RIGHT", "UP").get(animation.direction));
        state.put("player.inThreatZone", String.valueOf(greybox.isInsideThreatZone(at)));
        state.put("player.inSafePlace", String.valueOf(greybox.isInsideSafePlace(at)));

        Map<String, Integer> wolfIds = read(game, "wolfEntityIds");
        for (WolfRuntimeState wolf : encounter().wolfStates()) {
            HealthComponent wolfHealth = entities.getComponent(wolfIds.get(wolf.id()), HealthComponent.class);
            state.put(wolf.id() + ".state", wolf.state().name());
            state.put(wolf.id() + ".x", String.valueOf(wolf.position().x()));
            state.put(wolf.id() + ".y", String.valueOf(wolf.position().y()));
            state.put(wolf.id() + ".hp", wolfHealth == null ? "gone" : String.valueOf(wolfHealth.currentHealth));
            state.put(wolf.id() + ".distance", String.valueOf(Math.round(Math.sqrt(wolf.position().distanceSquaredTo(at)))));
        }

        Object supplies = read(game, "forestCrisisRecoveryResources");
        state.put("supplies.bandages", String.valueOf((Object) read(supplies, "bandages")));
        state.put("supplies.food", String.valueOf((Object) read(supplies, "food")));
        state.put("supplies.foodActive", String.valueOf((Object) read(supplies, "foodRecoveryActive")));
        state.put("supplies.cacheClaimed", String.valueOf((Object) read(supplies, "emergencyCacheClaimed")));

        ForestCrisisState crisis = read(game, "forestCrisisState");
        state.put("crisis.predatorDefeats", String.valueOf(crisis.predatorDefeats()));
        state.put("crisis.readiness", crisis.evaluateOutcomeReadiness().name());
        for (EnvironmentalSign sign : EnvironmentalSign.values()) {
            state.put("crisis.sign." + sign, String.valueOf(crisis.hasDiscovered(sign)));
        }

        Object chat = read(read(game, "gameUILayout"), "chatWidget");
        UITextInput input = read(chat, "chatInput");
        List<String> lines = List.copyOf(KindredProbe.<List<String>>read(read(chat, "chatArea"), "lines"));
        state.put("chat.focused", String.valueOf(input.isFocused()));
        state.put("chat.draft", input.getText());
        state.put("chat.lines", String.valueOf(lines.size()));
        state.put("chat.last", lines.isEmpty() ? "" : lines.get(lines.size() - 1));
        state.put("chat", String.join(" | ", lines));

        List<Node> nodes = allNodes();
        for (Node node : nodes) {
            if (node.component instanceof UIWindowPanel) {
                state.put("window." + node.text + ".open", String.valueOf(node.component.active));
            }
        }
        for (Node node : nodes()) {
            if (node.component instanceof UIButton button && !node.text.equals("X")) {
                state.put("button." + node.text + ".toggled", String.valueOf(button.isToggled()));
            }
        }
        return state;
    }

    private void printState(String prefix) throws Exception {
        state().forEach((key, value) -> {
            if (key.startsWith(prefix)) {
                say("  " + key + " = " + value);
            }
        });
        if (prefix.isEmpty()) {
            Map<Integer, String> others = new TreeMap<>();
            for (int id : entities.getEntitiesWith(NameComponent.class, PositionComponent.class)) {
                PositionComponent at = entities.getComponent(id, PositionComponent.class);
                others.put(id, entities.getComponent(id, NameComponent.class).name + " at " + at.x + "," + at.y);
            }
            others.forEach((id, text) -> say("  entity " + id + " = " + text));
        }
    }

    private List<Node> nodes() throws Exception {
        return collect(true);
    }

    private List<Node> allNodes() throws Exception {
        return collect(false);
    }

    private List<Node> collect(boolean onlyActive) throws Exception {
        Rectangle window = new Rectangle(0, 0, GameMain.WINDOW_WIDTH, GameMain.WINDOW_HEIGHT);
        List<Node> nodes = new ArrayList<>();
        List<UIPanel> panels = read(read(game, "uiManager"), "panels");
        for (UIPanel panel : panels) {
            collect(panel, window, 0, onlyActive, nodes);
        }
        return nodes;
    }

    private void collect(UIComponent component, Rectangle holder, int depth, boolean onlyActive, List<Node> nodes)
            throws Exception {
        if (onlyActive && !component.active) {
            return;
        }
        String text = switch (component) {
            case UILabel label -> Objects.toString(label.text, "");
            case UIButton button -> button.label == null ? "" : Objects.toString(button.label.text, "");
            case UIWindowPanel window -> Objects.toString(read(window, "title"), "");
            case UITextInput input -> input.getText();
            default -> "";
        };
        Vector2i at = component.getAbsolutePosition();
        Rectangle bounds;
        Vector2i size = component instanceof UILabel ? null : KindredProbe.<Vector2i>readOptional(component, "size");
        if (size != null) {
            bounds = new Rectangle(at.x, at.y, size.x, size.y);
        } else {
            FontMetrics metrics = metrics(readOptional(component, "font"));
            bounds = new Rectangle(at.x, at.y, metrics.stringWidth(text), metrics.getHeight());
        }
        nodes.add(new Node(component, text, bounds, holder, depth));
        if (component instanceof UIPanel) {
            List<UIComponent> children = read(component, "components");
            for (UIComponent child : children) {
                collect(child, bounds, depth + 1, onlyActive, nodes);
            }
        }
    }

    private void printUi() throws Exception {
        for (Node node : nodes()) {
            say("  " + "  ".repeat(node.depth) + node.component.getClass().getSimpleName()
                    + (node.text.isEmpty() ? "" : " \"" + node.text + "\"") + " " + box(node.bounds));
        }
    }

    private void printUiIssues() throws Exception {
        List<String> issues = uiIssues();
        issues.forEach(issue -> say("UI   " + issue));
        say("check-ui: " + issues.size() + " issues");
    }

    /** Measures layout, text fit, target size and contrast. Whether the result looks good still needs a screenshot. */
    private List<String> uiIssues() throws Exception {
        invoke(render);
        BufferedImage frame = read(game, "image");
        List<String> issues = new ArrayList<>();
        List<Node> nodes = nodes();
        for (Node node : nodes) {
            String name = node.component.getClass().getSimpleName() + " \"" + node.text + "\" " + box(node.bounds);
            if (!node.bounds.isEmpty() && !node.holder.contains(node.bounds)) {
                issues.add("outside its container " + box(node.holder) + ": " + name);
            }
            if (node.component instanceof UIButton button) {
                int width = node.bounds.width * SCALE;
                int height = node.bounds.height * SCALE;
                if (width < 24 || height < 24) {
                    issues.add("target " + width + "x" + height + " px on screen, WCAG 2.5.8 asks 24x24: " + name);
                }
                if (!node.text.isEmpty()) {
                    Font font = button.label.getFont();
                    if (metrics(font).stringWidth(node.text) > node.bounds.width) {
                        issues.add("text is wider than the button: " + name);
                    }
                    contrast(frame, node.bounds, button.color, font, name, issues);
                }
            }
            if (node.component instanceof UILabel label && !node.text.isEmpty()) {
                contrast(frame, node.bounds, label.color, label.getFont(), name, issues);
            }
            if (node.component instanceof UIChatDisplay) {
                FontMetrics metrics = metrics(readOptional(node.component, "font"));
                List<String> lines = List.copyOf(KindredProbe.<List<String>>read(node.component, "lines"));
                for (String line : lines) {
                    int width = metrics.stringWidth(line);
                    if (width > node.bounds.width - 2) {
                        issues.add("chat line clipped, " + width + " of " + node.bounds.width + " px: \"" + line + "\"");
                    }
                }
                int visible = Math.min(lines.size(), node.bounds.height / (metrics.getHeight() + 2));
                if (visible < lines.size()) {
                    issues.add("chat shows about " + visible + " of " + lines.size() + " stored lines and cannot scroll");
                }
                if (visible > 0) {
                    contrast(frame, node.bounds, node.component.backgroundColor,
                            readOptional(node.component, "font"), "chat text " + box(node.bounds), issues);
                }
            }
        }
        for (int i = 0; i < nodes.size(); i++) {
            for (int j = i + 1; j < nodes.size(); j++) {
                Node a = nodes.get(i);
                Node b = nodes.get(j);
                if (isLeaf(a) && isLeaf(b) && a.bounds.intersects(b.bounds)) {
                    issues.add("overlap: \"" + a.text + "\" " + box(a.bounds) + " and \"" + b.text + "\" " + box(b.bounds));
                }
            }
        }
        return issues.stream().distinct().toList();
    }

    private static boolean isLeaf(Node node) {
        return !node.text.isEmpty() && (node.component instanceof UIButton || node.component instanceof UILabel);
    }

    private static void contrast(BufferedImage frame, Rectangle area, Color text, Font font, String name,
                                 List<String> issues) {
        Rectangle visible = area.intersection(new Rectangle(0, 0, frame.getWidth(), frame.getHeight()));
        Map<Integer, Integer> counts = new HashMap<>();
        for (int y = visible.y; y < visible.y + visible.height; y++) {
            for (int x = visible.x; x < visible.x + visible.width; x++) {
                counts.merge(frame.getRGB(x, y), 1, Integer::sum);
            }
        }
        counts.remove(text.getRGB() | 0xFF000000);
        if (counts.isEmpty()) {
            return;
        }
        int background = Collections.max(counts.entrySet(), Map.Entry.comparingByValue()).getKey();
        double a = luminance(text);
        double b = luminance(new Color(background));
        double ratio = (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
        int size = font == null ? 24 : font.getSize() * SCALE;
        boolean large = size >= 24 || font != null && font.isBold() && size >= 19;
        double needed = large ? 3 : 4.5;
        if (ratio < needed) {
            issues.add(String.format("contrast %.1f:1, needs %.1f:1 at %d px (text #%06X on #%06X): %s", ratio, needed,
                    size, text.getRGB() & 0xFFFFFF, background & 0xFFFFFF, name));
        }
    }

    private static double luminance(Color color) {
        double[] weights = {0.2126, 0.7152, 0.0722};
        float[] channels = color.getRGBColorComponents(null);
        double sum = 0;
        for (int i = 0; i < 3; i++) {
            double c = channels[i];
            sum += weights[i] * (c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4));
        }
        return sum;
    }

    private static FontMetrics metrics(Font font) {
        Graphics graphics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).getGraphics();
        return graphics.getFontMetrics(font == null ? graphics.getFont() : font);
    }

    private static String box(Rectangle box) {
        return "[" + box.x + "," + box.y + " " + box.width + "x" + box.height + "]";
    }

    private Path shot(String name) throws Exception {
        invoke(render);
        Path file = out.resolve(String.format("%02d-%s.png", ++shots, name.replaceAll("[^A-Za-z0-9-]", "-")));
        ImageIO.write(((OffscreenGame) game).window, "png", file.toFile());
        return file;
    }

    private void seed(long seed) throws Exception {
        for (int id : entities.getEntitiesWith(WanderAIComponent.class)) {
            Random random = read(entities.getComponent(id, WanderAIComponent.class), "random");
            random.setSeed(seed);
        }
        Random combat = read(read(game, "combatSystem"), "random");
        combat.setSeed(seed);
    }

    private int playerId() throws Exception {
        return read(game, "playerEntity");
    }

    /** The point the game measures from: the centre of the player's hitbox, not the sprite's corner. */
    private GreyboxPoint player() {
        try {
            PositionComponent position = entities.getComponent(playerId(), PositionComponent.class);
            ColliderComponent collider = entities.getComponent(playerId(), ColliderComponent.class);
            return new GreyboxPoint(position.x + collider.offsetX + collider.hitboxWidth / 2,
                    position.y + collider.offsetY + collider.hitboxHeight / 2);
        } catch (Exception error) {
            throw new IllegalStateException(error);
        }
    }

    private ForestCrisisWolfEncounter encounter() throws Exception {
        return read(game, "forestCrisisWolfEncounter");
    }

    private void fail(String message) {
        failures.add(message);
        say("FAIL " + message);
    }

    private void say(String line) {
        CONSOLE.println(line);
        transcript.append(line).append('\n');
    }

    private static int integer(List<String> args, int index) {
        return Integer.parseInt(args.get(index));
    }

    private static List<String> tokens(String text) {
        List<String> tokens = new ArrayList<>();
        Matcher match = TOKEN.matcher(text);
        while (match.find()) {
            tokens.add(match.group(1) != null ? match.group(1) : match.group(2));
        }
        return tokens;
    }

    private static <T> T read(Object target, String name) throws Exception {
        T value = readOptional(target, name);
        if (value == null) {
            throw new IllegalStateException(target.getClass().getSimpleName() + "." + name + " is missing or null");
        }
        return value;
    }

    private static <T> T readOptional(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return (T) field.get(target);
            } catch (NoSuchFieldException inherited) {
                continue;
            }
        }
        return null;
    }

    /** Starts the real main method in a real window. Covers what the offscreen run cannot: threads, timing and the window. */
    private static int window(Path out, int seconds) throws Exception {
        GameMain.main(new String[0]);
        Thread.sleep(1500);
        Frame frame = Frame.getFrames()[0];
        GameMain game = Objects.requireNonNull(find(frame), "no GameMain in the window");
        KindredProbe probe = new KindredProbe(game, out);
        int before = probe.player().x();
        SwingUtilities.invokeAndWait(() -> probe.key("RIGHT", true));
        Thread.sleep(500);
        SwingUtilities.invokeAndWait(() -> probe.key("RIGHT", false));
        int moved = probe.player().x() - before;
        Thread.sleep(seconds * 1000L);
        Matcher rate = Pattern.compile("UPS: (\\d+), FPS: (\\d+)").matcher(frame.getTitle());
        int ups = rate.find() ? Integer.parseInt(rate.group(1)) : 0;
        ImageIO.write(KindredProbe.<BufferedImage>read(game, "image"), "png", out.resolve("window.png").toFile());
        probe.say("canvas " + game.getWidth() + "x" + game.getHeight() + ", title " + frame.getTitle());
        probe.checks = 2;
        if (moved <= 0) {
            probe.fail("holding RIGHT for 0.5 s did not move the player");
        }
        if (ups < 55) {
            probe.fail("updates per second " + ups + ", expected about 60");
        }
        return probe.finish(probe.failures.isEmpty() ? 0 : 1);
    }

    private static GameMain find(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof GameMain game) {
                return game;
            }
            if (child instanceof Container nested) {
                GameMain game = find(nested);
                if (game != null) {
                    return game;
                }
            }
        }
        return null;
    }
}
