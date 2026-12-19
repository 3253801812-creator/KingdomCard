/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardRarity;
import cardgame.CardType;
import cardgame.PanelFrame;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LinearGradientPaint;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

final class Theme {
    static final Color BG_TOP = new Color(2698544);
    static final Color BG_BOTTOM = new Color(1514272);
    static final Color PANEL = new Color(0x232932);
    static final Color PANEL_HI = new Color(3159873);
    static final Color BORDER = new Color(6647930);
    static final Color BORDER_SOFT = new Color(4344661);
    static final double TICK_BASE_MS = 33.0;
    static final Color TEXT = new Color(15328732);
    static final Color TEXT_DIM = new Color(11843772);
    static final Color TEXT_FAINT = new Color(9344927);
    static final Color PLAYER = new Color(8559786);
    static final Color ENEMY = new Color(14705498);
    static final Color HP_GREEN = new Color(6080906);
    static final Color HP_AMBER = new Color(14725194);
    static final Color HP_RED = new Color(14507863);
    static final Color GOLD = new Color(11574137);
    static final Color POISON = new Color(8558186);
    static final Color WEAKEN = new Color(9867436);
    static final Color BLOCK = new Color(10197119);
    static final Color TYPE_ATTACK = new Color(10180443);
    static final Color TYPE_FUNCTION = new Color(5149586);
    static final Color TYPE_EQUIPMENT = new Color(6258857);
    static final Color RARITY_COMMON = new Color(6601066);
    static final Color RARITY_RARE = new Color(5214168);
    static final Color RARITY_EPIC = new Color(10972118);
    static final Color RARITY_MYTH = new Color(0xDD5252);
    static final Color RARITY_LEGEND = new Color(15251531);
    static final int CARD_W = 148;
    static final int CARD_H = 200;
    static final int CARD_GAP = 10;
    private static final String FAMILY = Theme.pickFamily();
    static final int VERSION_TAG_H = 22;
    static final int VERSION_TAG_MARGIN = 12;

    /*
     * WARNING - void declaration
     */
    private static void installSwingPalette() {
        void object;
        String[] stringArray = new String[]{"ScrollPane", "TextField", "FormattedTextField", "PopupMenu", "OptionPane"};
        int n = stringArray.length;
        boolean bl = false;
        while (object < n) {
            String string = stringArray[object];
            UIManager.put(string + ".border", new PanelFrame(PanelFrame.Style.STONE));
            ++object;
        }
        stringArray = new String[]{"Panel", "OptionPane", "Button", "ToggleButton", "Label", "CheckBox", "RadioButton", "ComboBox", "TabbedPane", "ScrollPane", "Viewport", "Slider", "Spinner", "ToolBar", "Menu", "MenuItem", "PopupMenu", "ToolTip"};
        for (String string : stringArray) {
            UIManager.put(string + ".background", new ColorUIResource(PANEL));
            UIManager.put(string + ".foreground", new ColorUIResource(TEXT));
            UIManager.put(string + ".font", new FontUIResource(Theme.plain(14)));
        }
        for (String string : new String[]{"TextField", "FormattedTextField", "TextArea", "EditorPane", "TextPane", "List", "Table", "Tree"}) {
            UIManager.put(string + ".background", new ColorUIResource(BG_BOTTOM));
            UIManager.put(string + ".foreground", new ColorUIResource(TEXT));
            UIManager.put(string + ".caretForeground", new ColorUIResource(TEXT));
            UIManager.put(string + ".selectionBackground", new ColorUIResource(new Color(6575419)));
            UIManager.put(string + ".selectionForeground", new ColorUIResource(TEXT));
        }
        UIManager.put("control", new ColorUIResource(PANEL));
        UIManager.put("controlText", new ColorUIResource(TEXT));
        UIManager.put("controlHighlight", new ColorUIResource(BORDER));
        UIManager.put("controlLtHighlight", new ColorUIResource(BORDER));
        UIManager.put("controlShadow", new ColorUIResource(BG_BOTTOM));
        UIManager.put("TabbedPane.selected", new ColorUIResource(PANEL_HI));
        UIManager.put("TabbedPane.unselectedBackground", new ColorUIResource(PANEL));
        UIManager.put("TabbedPane.tabAreaBackground", new ColorUIResource(BG_BOTTOM));
        UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(PANEL));
        UIManager.put("TabbedPane.focus", new ColorUIResource(GOLD));
        UIManager.put("TabbedPane.selectHighlight", new ColorUIResource(BORDER));
        UIManager.put("TabbedPane.highlight", new ColorUIResource(BORDER_SOFT));
        UIManager.put("TabbedPane.light", new ColorUIResource(BORDER_SOFT));
        UIManager.put("ScrollBar.background", new ColorUIResource(BG_BOTTOM));
        UIManager.put("ScrollBar.thumb", new ColorUIResource(BORDER_SOFT));
        UIManager.put("ScrollBar.thumbHighlight", new ColorUIResource(BORDER));
        UIManager.put("ScrollBar.thumbShadow", new ColorUIResource(BG_BOTTOM));
        UIManager.put("ScrollBar.track", new ColorUIResource(BG_BOTTOM));
        UIManager.put("ScrollBar.trackHighlight", new ColorUIResource(PANEL));
        UIManager.put("ScrollBar.darkShadow", new ColorUIResource(BORDER_SOFT));
        UIManager.put("ScrollBar.highlight", new ColorUIResource(BORDER_SOFT));
        UIManager.put("ToolTip.background", new ColorUIResource(new Color(3420202)));
        UIManager.put("ToolTip.foreground", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(new PanelFrame(PanelFrame.Style.STONE), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT));
        UIManager.put("Button.select", new ColorUIResource(new Color(6575419)));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(new Color(6575419)));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXT));
        List<Object> list = Arrays.asList(Float.valueOf(0.3f), Float.valueOf(0.0f), new ColorUIResource(PANEL_HI), new ColorUIResource(PANEL), new ColorUIResource(BG_BOTTOM));
        for (String string : new String[]{"Button", "ToggleButton", "CheckBox", "RadioButton", "ScrollBar", "Slider"}) {
            UIManager.put(string + ".gradient", list);
        }
    }

    private Theme() {
    }

    private static String pickFamily() {
        String[] stringArray = new String[]{"Microsoft YaHei", "\u5fae\u8f6f\u96c5\u9ed1", "Microsoft YaHei UI", "SimHei", "Noto Sans CJK SC", "PingFang SC"};
        try {
            List<String> list = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            for (String string : stringArray) {
                if (!list.contains(string)) continue;
                return string;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "SansSerif";
    }

    static String family() {
        return FAMILY;
    }

    static Font font(int n, int n2) {
        return new Font(FAMILY, n, n2);
    }

    static Font bold(int n) {
        return new Font(FAMILY, n >= 20 ? 1 : 0, n);
    }

    static Font plain(int n) {
        return new Font(FAMILY, 0, n);
    }

    static void aa(Graphics2D graphics2D) {
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics2D.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    static Color typeColor(CardType cardType) {
        switch (cardType) {
            case ATTACK: {
                return TYPE_ATTACK;
            }
            case EQUIPMENT: {
                return TYPE_EQUIPMENT;
            }
        }
        return TYPE_FUNCTION;
    }

    static Color rarityColor(CardRarity cardRarity) {
        if (cardRarity == null) {
            return RARITY_COMMON;
        }
        switch (cardRarity) {
            case COMMON: {
                return RARITY_COMMON;
            }
            case RARE: {
                return RARITY_RARE;
            }
            case EPIC: {
                return RARITY_EPIC;
            }
            case MYTH: {
                return RARITY_MYTH;
            }
            case LEGEND: {
                return RARITY_LEGEND;
            }
        }
        return RARITY_COMMON;
    }

    static Color mix(Color color, Color color2, double d) {
        d = Math.max(0.0, Math.min(1.0, d));
        return new Color((int)((double)color.getRed() + (double)(color2.getRed() - color.getRed()) * d), (int)((double)color.getGreen() + (double)(color2.getGreen() - color.getGreen()) * d), (int)((double)color.getBlue() + (double)(color2.getBlue() - color.getBlue()) * d), (int)((double)color.getAlpha() + (double)(color2.getAlpha() - color.getAlpha()) * d));
    }

    static Color alpha(Color color, int n) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, n)));
    }

    static void vGradient(Graphics2D graphics2D, int n, int n2, int n3, int n4, Color color, Color color2) {
        graphics2D.setPaint(new GradientPaint(n, n2, color, n, n2 + n4, color2));
        graphics2D.fillRect(n, n2, n3, n4);
    }

    static void roundFill(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, Color color) {
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics2D2.setColor(color);
        graphics2D2.fill(Theme.pixelBox(n, n2, n3, n4));
        graphics2D2.dispose();
    }

    static void roundOutline(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, Color color, float f) {
        if (n3 <= 0 || n4 <= 0) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        graphics2D2.setColor(Theme.alpha(color, Math.min(color.getAlpha(), 100)));
        graphics2D2.setStroke(new BasicStroke(0.8f));
        graphics2D2.draw(Theme.pixelBox(n, n2, n3, n4));
        graphics2D2.dispose();
    }

    static Shape pixelBox(int n, int n2, int n3, int n4) {
        int n5 = Math.min(3, Math.max(0, Math.min(n3, n4) / 4));
        return new Polygon(new int[]{n + n5, n + n3 - n5, n + n3 - n5, n + n3, n + n3, n + n3 - n5, n + n3 - n5, n + n5, n + n5, n, n, n + n5}, new int[]{n2, n2, n2 + n5, n2 + n5, n2 + n4 - n5, n2 + n4 - n5, n2 + n4, n2 + n4, n2 + n4 - n5, n2 + n4 - n5, n2 + n5, n2 + n5}, 12);
    }

    static void roundVGradient(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, Color color, Color color2) {
        if (n3 <= 0 || n4 <= 0) {
            return;
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        graphics2D2.clip(Theme.pixelBox(n, n2, n3, n4));
        graphics2D2.setPaint(new GradientPaint(n, n2, color, (float)n + (float)n3 * 0.35f, n2 + n4, color2));
        graphics2D2.fillRect(n, n2, n3, n4);
        graphics2D2.setStroke(new BasicStroke(0.8f));
        graphics2D2.setColor(new Color(255, 255, 255, 35));
        graphics2D2.drawLine(n + 4, n2 + 1, n + n3 - 4, n2 + 1);
        graphics2D2.setColor(new Color(255, 255, 255, 18));
        graphics2D2.drawLine(n + 1, n2 + 4, n + 1, n2 + n4 - 4);
        graphics2D2.dispose();
    }

    static void glow(Graphics2D graphics2D, int n, int n2, int n3, int n4, int n5, Color color, int n6) {
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        Theme.aa(graphics2D2);
        for (int i = 4; i >= 1; --i) {
            graphics2D2.setColor(new Color(0, 0, 0, 5 + i));
            graphics2D2.setStroke(new BasicStroke(i));
            graphics2D2.draw(Theme.pixelBox(n, n2 + 2, n3, n4));
        }
        graphics2D2.setColor(Theme.alpha(color, 48));
        graphics2D2.setStroke(new BasicStroke(0.8f));
        graphics2D2.draw(Theme.pixelBox(n, n2, n3, n4));
        graphics2D2.dispose();
    }

    private static Font readingFont(String string, Font font) {
        if (string != null && string.matches("[\\s\\d+\\-\u2212\u00d7xX%/.,:]+")) {
            return font.deriveFont(1);
        }
        return font;
    }

    static void text(Graphics2D graphics2D, String string, int n, int n2, Font font, Color color) {
        font = Theme.readingFont(string, font);
        graphics2D.setFont(font);
        graphics2D.setColor(color);
        graphics2D.drawString(string, n, n2);
    }

    static void textCenter(Graphics2D graphics2D, String string, int n, int n2, Font font, Color color) {
        font = Theme.readingFont(string, font);
        graphics2D.setFont(font);
        graphics2D.setColor(color);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        graphics2D.drawString(string, n - fontMetrics.stringWidth(string) / 2, n2);
    }

    static void textRight(Graphics2D graphics2D, String string, int n, int n2, Font font, Color color) {
        font = Theme.readingFont(string, font);
        graphics2D.setFont(font);
        graphics2D.setColor(color);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        graphics2D.drawString(string, n - fontMetrics.stringWidth(string), n2);
    }

    static void textCenterShadow(Graphics2D graphics2D, String string, int n, int n2, Font font, Color color) {
        font = Theme.readingFont(string, font);
        graphics2D.setFont(font);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        int n3 = n - fontMetrics.stringWidth(string) / 2;
        if (font.getSize() >= 20) {
            graphics2D.setColor(new Color(0, 0, 0, 65));
            graphics2D.drawString(string, n3 + 1, n2 + 1);
        }
        graphics2D.setColor(color);
        graphics2D.drawString(string, n3, n2);
    }

    static Rectangle versionTagBounds(Graphics2D graphics2D, int n, int n2) {
        FontMetrics fontMetrics = graphics2D.getFontMetrics(Theme.plain(12));
        int n3 = fontMetrics.stringWidth("tv1.74") + 22;
        return new Rectangle(n - n3 - 12, n2 - 22 - 12, n3, 22);
    }

    static void drawVersionTag(Graphics2D graphics2D, int n, int n2) {
        String string = "tv1.74";
        Rectangle rectangle = Theme.versionTagBounds(graphics2D, n, n2);
        if (rectangle.x < 0 || rectangle.y < 0) {
            return;
        }
        Font font = Theme.plain(12);
        FontMetrics fontMetrics = graphics2D.getFontMetrics(font);
        Theme.roundFill(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, rectangle.height / 2, Theme.alpha(PANEL, 200));
        Theme.roundOutline(graphics2D, rectangle.x, rectangle.y, rectangle.width, rectangle.height, rectangle.height / 2, Theme.alpha(BORDER, 160), 1.0f);
        Theme.textCenter(graphics2D, string, rectangle.x + rectangle.width / 2, rectangle.y + rectangle.height / 2 + fontMetrics.getAscent() / 2 - 2, font, TEXT_DIM);
    }

    static List<String> wrap(Graphics2D graphics2D, String string, Font font, int n) {
        if (string.indexOf(10) >= 0) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (String string2 : string.split("\n", -1)) {
                if (string2.isEmpty()) {
                    arrayList.add("");
                    continue;
                }
                arrayList.addAll(Theme.wrap(graphics2D, string2, font, n));
            }
            return arrayList;
        }
        font = Theme.readingFont(string, font);
        graphics2D.setFont(font);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        int n2 = 0;
        int n3 = string.length();
        while (n2 < n3) {
            String string3;
            char c = string.charAt(n2);
            if (Theme.isCjk(c)) {
                string3 = String.valueOf(c);
                ++n2;
            } else if (c == ' ') {
                string3 = " ";
                ++n2;
            } else {
                int n4;
                for (n4 = n2; n4 < n3 && !Theme.isCjk(string.charAt(n4)) && string.charAt(n4) != ' '; ++n4) {
                }
                string3 = string.substring(n2, n4);
                n2 = n4;
            }
            String string4 = stringBuilder.toString() + string3;
            if (fontMetrics.stringWidth(string4) > n && stringBuilder.length() > 0) {
                if (string3.length() == 1 && "\uff0c\u3002\uff1b\uff1a\uff01\uff1f\u3001\uff09\u3011.,;:!?".contains(string3) && stringBuilder.length() > 1) {
                    char c2 = stringBuilder.charAt(stringBuilder.length() - 1);
                    arrayList.add(stringBuilder.substring(0, stringBuilder.length() - 1));
                    stringBuilder.setLength(0);
                    stringBuilder.append(c2);
                } else {
                    arrayList.add(stringBuilder.toString());
                    stringBuilder.setLength(0);
                }
                if (string3.equals(" ")) continue;
            }
            stringBuilder.append(string3);
        }
        if (stringBuilder.length() > 0) {
            arrayList.add(stringBuilder.toString());
        }
        return arrayList;
    }

    static String ellipsize(Graphics2D graphics2D, String string, Font font, int n) {
        int n2;
        FontMetrics fontMetrics = graphics2D.getFontMetrics(font);
        if (fontMetrics.stringWidth(string) <= n) {
            return string;
        }
        for (n2 = string.length(); n2 > 0 && fontMetrics.stringWidth(string.substring(0, n2) + "\u2026") > n; --n2) {
        }
        return n2 == 0 ? "" : string.substring(0, n2) + "\u2026";
    }

    private static boolean isCjk(char c) {
        return c >= '\u2e80' && c <= '\u9fff' || c >= '\uf900' && c <= '\ufaff' || c >= '\uff00' && c <= '\uffef';
    }

    static int drawWrappedCenter(Graphics2D graphics2D, String string, int n, int n2, Font font, Color color, int n3, int n4) {
        List<String> list = Theme.wrap(graphics2D, string, font, n3);
        int n5 = n2 + graphics2D.getFontMetrics(font).getAscent();
        for (String string2 : list) {
            Theme.textCenter(graphics2D, string2, n, n5, font, color);
            n5 += n4;
        }
        return list.size() * n4;
    }

    static int wrappedHeight(Graphics2D graphics2D, String string, Font font, int n, int n2) {
        return Theme.wrap(graphics2D, string, font, n).size() * n2;
    }

    static Color hpColor(double d) {
        if (d > 0.6) {
            return Theme.mix(HP_AMBER, HP_GREEN, (d - 0.6) / 0.4);
        }
        if (d > 0.3) {
            return Theme.mix(HP_RED, HP_AMBER, (d - 0.3) / 0.3);
        }
        return HP_RED;
    }

    static LinearGradientPaint diagGradient(int n, int n2, int n3, int n4, Color color, Color color2) {
        return new LinearGradientPaint(new Point2D.Float(n, n2), new Point2D.Float(n + n3, n2 + n4), new float[]{0.0f, 1.0f}, new Color[]{color, color2});
    }

    static {
        Theme.installSwingPalette();
    }
}

