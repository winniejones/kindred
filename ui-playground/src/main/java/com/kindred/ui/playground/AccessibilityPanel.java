package com.kindred.ui.playground;

import com.kindred.ui.Bounds;
import com.kindred.ui.UiInspection;
import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import java.awt.*;
import java.util.Locale;

final class AccessibilityPanel extends JPanel {
    private final JLabel scope = new JLabel();
    private final JTextArea details = new JTextArea();
    private UiInspection last;

    AccessibilityPanel(KindredTheme theme) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        scope.setForeground(new Color(theme.accent()));
        add(scope, BorderLayout.NORTH);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setBackground(new Color(theme.pressed()));
        details.setForeground(new Color(theme.text()));
        details.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        details.setMargin(new Insets(8, 8, 8, 8));
        details.getAccessibleContext().setAccessibleName("Active accessibility scope");
        var scroll = new JScrollPane(details);
        scroll.setBorder(null);
        add(scroll);
    }

    private static String coordinates(Bounds b) {
        return b.x() + ", " + b.y() + "    " + b.width() + " × " + b.height();
    }

    void showSnapshot(UiInspection snapshot) {
        if (snapshot.equals(last)) return;
        last = snapshot;
        String layer = snapshot.modalDepth() == 0 ? "Preview" : "Modal " + snapshot.modalDepth();
        long warnings = snapshot.items().stream().filter(UiInspection.Item::unnamed).count();
        scope.setText(layer + (warnings > 0 ? "   ·   " + warnings + " unnamed" : "   ·   Logical pixels"));
        var text = new StringBuilder();
        int caret = 0;
        for (var item : snapshot.items()) {
            var semantics = item.semantics();
            if (item.focused()) caret = text.length();
            if (item.tabOrder() > 0) text.append('#').append(item.tabOrder()).append("   ");
            text.append(semantics.role().name().toLowerCase(Locale.ROOT));
            if (item.focused()) text.append("   • FOCUSED");
            if (item.disabled()) text.append("   • disabled");
            text.append('\n').append(item.unnamed() ? "! Missing name" : semantics.name());
            if (!semantics.value().isBlank()) text.append("   ·   ").append(semantics.value());
            text.append('\n').append(coordinates(item.bounds()));
            if (item.offscreen()) text.append("\nOffscreen");
            else if (!item.bounds().equals(item.visible())) text.append("\nVisible  ").append(coordinates(item.visible()));
            text.append("\n\n");
        }
        details.setText(text.isEmpty() ? "No semantic nodes" : text.toString());
        details.setCaretPosition(caret);
    }

    static void overlay(Graphics2D g, UiInspection snapshot, double scale) {
        if (scale <= 0) return;
        g.setFont(g.getFont().deriveFont(Font.BOLD, (float) (12 / scale)));
        for (var item : snapshot.items()) {
            if (item.offscreen()) continue;
            var b = item.visible();
            var ink = item.unnamed() ? new Color(0xff8989) : item.focused()
                    ? new Color(0xffd675) : new Color(0x71d7e8);
            g.setColor(ink);
            g.setStroke(new BasicStroke((float) ((item.focused() ? 3 : 1) / scale)));
            g.drawRect(b.x(), b.y(), b.width() - 1, b.height() - 1);
            String badge = item.unnamed() ? "!" : item.tabOrder() > 0 ? Integer.toString(item.tabOrder())
                    : item.semantics().role() == com.kindred.ui.UiSemantics.Role.DIALOG ? "MODAL" : "";
            if (badge.isEmpty()) continue;
            int w = g.getFontMetrics().stringWidth(badge) + 10;
            int h = g.getFontMetrics().getHeight() + 2;
            if (w > b.width() || h > b.height()) continue;
            int x = b.x() + b.width() - w;
            g.fillRect(x, b.y(), w, h);
            g.setColor(new Color(0x101c22));
            g.drawString(badge, x + 5, b.y() + g.getFontMetrics().getAscent() + 1);
        }
    }
}
