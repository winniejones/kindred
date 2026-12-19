package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import com.kindred.ui.java2d.Java2dRenderer;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class VisualSnapshots {
    private static final int WIDTH = 560;
    private static final int HEIGHT = 420;
    private static final Map<String, KindredTheme> THEMES = Map.of(
            "forest", KindredTheme.FOREST, "dusk", KindredTheme.DUSK);

    public static void main(String[] args) throws Exception {
        if (args.length != 3 || !(args[0].equals("verify") || args[0].equals("update"))) {
            throw new IllegalArgumentException("Expected verify/update, fixture directory and report directory");
        }
        Locale.setDefault(Locale.ROOT);
        boolean update = args[0].equals("update");
        var fixtures = Path.of(args[1]);
        var references = fixtures.resolve("expected");
        var report = Path.of(args[2]);
        var font = Font.createFont(Font.TRUETYPE_FONT, fixtures.resolve("DejaVuSans-subset.ttf").toFile())
                .deriveFont(16f);
        var failures = new ArrayList<String>();
        Set<Path> expected = new HashSet<>();
        for (var theme : THEMES.entrySet()) {
            for (var entry : Story.Entry.values()) {
                if (!entry.id.matches("[a-z0-9-]+")) throw new IllegalStateException(entry.id);
                var key = Path.of(theme.getKey(), entry.id + ".png");
                var reference = references.resolve(key);
                if (!expected.add(reference)) throw new IllegalStateException("Duplicate " + key);
                var actual = render(entry, theme.getValue(), font);
                if (update) {
                    write(reference, actual);
                    continue;
                }
                var actualFile = report.resolve("actual").resolve(key);
                var diffFile = report.resolve("diff").resolve(key);
                Files.deleteIfExists(actualFile);
                Files.deleteIfExists(diffFile);
                if (!Files.isRegularFile(reference)) {
                    failures.add("Missing " + key);
                    write(actualFile, actual);
                    continue;
                }
                var baseline = ImageIO.read(reference.toFile());
                if (baseline == null || baseline.getWidth() != WIDTH || baseline.getHeight() != HEIGHT) {
                    failures.add("Invalid image or dimensions " + key);
                    write(actualFile, actual);
                    continue;
                }
                var diff = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
                int changed = compare(baseline, actual, diff);
                if (changed > 0) {
                    failures.add(key + " changed pixels = " + changed);
                    write(actualFile, actual);
                    write(diffFile, diff);
                }
            }
        }
        if (Files.isDirectory(references)) {
            try (var files = Files.walk(references)) {
                files.filter(p -> p.toString().endsWith(".png") && !expected.contains(p))
                        .forEach(p -> failures.add("Obsolete reference " + p));
            }
        }
        if (!failures.isEmpty()) {
            throw new AssertionError(String.join("\n", failures) + "\nSee " + report);
        }
        System.out.println((update ? "Updated " : "Verified ") + expected.size() + " snapshots");
    }

    private static BufferedImage render(Story.Entry entry, KindredTheme theme, Font font) {
        var image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        try {
            graphics.setFont(font);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                    RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            graphics.setColor(new Color(theme.pressed()));
            graphics.fillRect(0, 0, WIDTH, HEIGHT);
            var story = entry.factory.create(theme, text -> {
                if (font.canDisplayUpTo(text) >= 0) throw new IllegalStateException("Missing glyph in " + entry.id);
                return graphics.getFontMetrics().stringWidth(text);
            });
            story.arrange(WIDTH, HEIGHT);
            story.stage().resume();
            story.stage().paint(new Java2dRenderer(graphics));
            return image;
        } finally {
            graphics.dispose();
        }
    }

    static int compare(BufferedImage expected, BufferedImage actual, BufferedImage diff) {
        int changed = 0;
        for (int y = 0; y < actual.getHeight(); y++) {
            for (int x = 0; x < actual.getWidth(); x++) {
                int pixel = actual.getRGB(x, y);
                if (pixel != expected.getRGB(x, y)) {
                    diff.setRGB(x, y, 0xffff3070);
                    changed++;
                } else {
                    diff.setRGB(x, y, (pixel & 0x00fcfcfc) >>> 2);
                }
            }
        }
        return changed;
    }

    private static void write(Path path, BufferedImage image) throws IOException {
        Files.createDirectories(path.getParent());
        if (!ImageIO.write(image, "png", path.toFile())) throw new IOException("Cannot encode " + path);
    }
}
