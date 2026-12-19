/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.RunMap;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;

final class NodeIcon {
    private static final EnumMap<RunMap.NodeType, BufferedImage> ICONS = new EnumMap(RunMap.NodeType.class);

    private NodeIcon() {
    }

    static synchronized BufferedImage image(RunMap.NodeType nodeType) {
        BufferedImage bufferedImage = ICONS.get((Object)nodeType);
        if (bufferedImage != null) {
            return bufferedImage;
        }
        bufferedImage = new BufferedImage(100, 100, 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2D.setStroke(new BasicStroke(4.0f, 1, 1));
        NodeIcon.medallion(graphics2D, nodeType);
        switch (nodeType) {
            case NORMAL: {
                NodeIcon.claw(graphics2D);
                break;
            }
            case ELITE: {
                NodeIcon.elite(graphics2D);
                break;
            }
            case CAMPFIRE: {
                NodeIcon.campfire(graphics2D);
                break;
            }
            case CHEST: {
                NodeIcon.chest(graphics2D);
                break;
            }
            case SHOP: {
                NodeIcon.shop(graphics2D);
                break;
            }
            case EVENT: {
                NodeIcon.event(graphics2D);
                break;
            }
            case BOSS: {
                NodeIcon.boss(graphics2D);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown map node: " + String.valueOf((Object)nodeType));
            }
        }
        graphics2D.dispose();
        ICONS.put(nodeType, bufferedImage);
        return bufferedImage;
    }

    private static Path2D shape(int ... nArray) {
        Path2D.Double double_ = new Path2D.Double();
        ((Path2D)double_).moveTo(nArray[0], nArray[1]);
        for (int i = 2; i < nArray.length; i += 2) {
            ((Path2D)double_).lineTo(nArray[i], nArray[i + 1]);
        }
        double_.closePath();
        return double_;
    }

    private static void fill(Graphics2D graphics2D, Color color, int ... nArray) {
        graphics2D.setColor(color);
        graphics2D.fill(NodeIcon.shape(nArray));
    }

    private static void line(Graphics2D graphics2D, Color color, int n, int n2, int n3, int n4) {
        graphics2D.setColor(color);
        graphics2D.drawLine(n, n2, n3, n4);
    }

    private static void medallion(Graphics2D graphics2D, RunMap.NodeType nodeType) {
        Color color;
        Color color2;
        switch (nodeType) {
            case NORMAL: {
                color2 = new Color(7128263);
                color = new Color(1588294);
                break;
            }
            case ELITE: {
                color2 = new Color(15055728);
                color = new Color(4930868);
                break;
            }
            case CAMPFIRE: {
                color2 = new Color(15903331);
                color = new Color(5322028);
                break;
            }
            case CHEST: {
                color2 = new Color(15319677);
                color = new Color(4602158);
                break;
            }
            case SHOP: {
                color2 = new Color(10208967);
                color = new Color(0x34444C);
                break;
            }
            case EVENT: {
                color2 = new Color(13084910);
                color = new Color(3683152);
                break;
            }
            default: {
                color2 = new Color(15435127);
                color = new Color(5189687);
            }
        }
        graphics2D.setColor(new Color(0, 0, 0, 62));
        graphics2D.fillOval(17, 84, 66, 8);
        graphics2D.setPaint(new RadialGradientPaint(45.0f, 38.0f, 53.0f, new float[]{0.0f, 0.68f, 1.0f}, new Color[]{new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), 75), new Color(color.getRed(), color.getGreen(), color.getBlue(), 235), new Color(color.getRed(), color.getGreen(), color.getBlue(), 25)}));
        graphics2D.fillOval(8, 7, 84, 84);
        graphics2D.setStroke(new BasicStroke(2.4f, 1, 1));
        graphics2D.setColor(new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), 185));
        graphics2D.drawArc(12, 11, 76, 76, 42, 122);
        graphics2D.setColor(new Color(255, 255, 255, 48));
        graphics2D.drawArc(17, 16, 66, 66, 75, 72);
        graphics2D.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 175));
        graphics2D.drawArc(12, 11, 76, 76, 215, 135);
        graphics2D.setStroke(new BasicStroke(4.0f, 1, 1));
    }

    private static void star(Graphics2D graphics2D, Color color, int n, int n2, int n3) {
        NodeIcon.fill(graphics2D, color, n, n2 - n3, n + n3 / 3, n2 - n3 / 3, n + n3, n2, n + n3 / 3, n2 + n3 / 3, n, n2 + n3, n - n3 / 3, n2 + n3 / 3, n - n3, n2, n - n3 / 3, n2 - n3 / 3);
    }

    private static void claw(Graphics2D graphics2D) {
        Color color = new Color(14477541);
        NodeIcon.fill(graphics2D, new Color(2909553), 24, 51, 36, 29, 49, 58, 62, 25, 77, 47, 60, 79, 42, 72);
        NodeIcon.line(graphics2D, color, 33, 20, 29, 57);
        NodeIcon.line(graphics2D, color, 51, 16, 47, 55);
        NodeIcon.line(graphics2D, color, 70, 22, 64, 55);
        NodeIcon.fill(graphics2D, color, 29, 12, 38, 26, 31, 29);
        NodeIcon.fill(graphics2D, color, 48, 9, 57, 23, 49, 26);
        NodeIcon.fill(graphics2D, color, 67, 15, 76, 30, 67, 32);
        NodeIcon.line(graphics2D, new Color(8639455), 29, 62, 60, 79);
        NodeIcon.line(graphics2D, new Color(11986655), 35, 68, 56, 75);
        NodeIcon.fill(graphics2D, new Color(1786186), 29, 67, 42, 73, 60, 76, 69, 67, 65, 80, 48, 83);
        NodeIcon.star(graphics2D, new Color(12446175), 79, 29, 4);
    }

    private static void elite(Graphics2D graphics2D) {
        Color color = new Color(15056229);
        NodeIcon.fill(graphics2D, color, 23, 43, 12, 18, 35, 27, 41, 41);
        NodeIcon.fill(graphics2D, color, 77, 43, 88, 18, 65, 27, 59, 41);
        NodeIcon.line(graphics2D, new Color(16768141), 21, 21, 31, 34);
        NodeIcon.line(graphics2D, new Color(16768141), 79, 21, 69, 34);
        NodeIcon.fill(graphics2D, new Color(11900521), 25, 36, 50, 23, 75, 36, 77, 66, 61, 82, 39, 82, 23, 66);
        NodeIcon.fill(graphics2D, new Color(14531973), 30, 38, 49, 29, 45, 48, 31, 54);
        NodeIcon.fill(graphics2D, new Color(8547163), 53, 31, 71, 38, 70, 56, 57, 50);
        NodeIcon.fill(graphics2D, new Color(3157298), 31, 48, 45, 43, 43, 58, 33, 61);
        NodeIcon.fill(graphics2D, new Color(3157298), 69, 48, 55, 43, 57, 58, 67, 61);
        NodeIcon.fill(graphics2D, new Color(14243658), 36, 49, 42, 48, 40, 54);
        NodeIcon.fill(graphics2D, new Color(14243658), 64, 49, 58, 48, 60, 54);
        NodeIcon.fill(graphics2D, new Color(0x332C2C), 46, 64, 54, 64, 50, 72);
        NodeIcon.line(graphics2D, new Color(16765823), 48, 74, 52, 74);
        NodeIcon.line(graphics2D, color, 39, 83, 61, 83);
    }

    private static void campfire(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(5453102));
        graphics2D.fillOval(23, 68, 54, 17);
        NodeIcon.line(graphics2D, new Color(9132859), 20, 79, 79, 68);
        NodeIcon.line(graphics2D, new Color(9132859), 21, 67, 80, 80);
        NodeIcon.fill(graphics2D, new Color(14641211), 50, 13, 65, 34, 71, 56, 61, 72, 35, 72, 26, 57, 35, 39);
        NodeIcon.fill(graphics2D, new Color(15904078), 50, 25, 58, 42, 61, 57, 53, 69, 42, 68, 38, 55);
        NodeIcon.fill(graphics2D, new Color(16768888), 49, 40, 54, 53, 52, 66, 45, 64, 44, 53);
        NodeIcon.star(graphics2D, new Color(16763509), 24, 37, 5);
        NodeIcon.star(graphics2D, new Color(16763509), 76, 34, 4);
        NodeIcon.line(graphics2D, new Color(0xD99955), 32, 73, 68, 79);
    }

    private static void chest(Graphics2D graphics2D) {
        NodeIcon.fill(graphics2D, new Color(7030839), 18, 37, 32, 23, 68, 23, 82, 37, 82, 73, 18, 73);
        NodeIcon.fill(graphics2D, new Color(11891776), 19, 43, 81, 43, 75, 58, 25, 58);
        NodeIcon.fill(graphics2D, new Color(13998165), 22, 38, 33, 27, 67, 27, 78, 38, 76, 45, 24, 45);
        NodeIcon.line(graphics2D, new Color(16767381), 30, 31, 69, 31);
        NodeIcon.line(graphics2D, new Color(14858592), 19, 42, 81, 42);
        NodeIcon.line(graphics2D, new Color(14858592), 20, 72, 80, 72);
        NodeIcon.line(graphics2D, new Color(14858592), 30, 25, 30, 72);
        NodeIcon.line(graphics2D, new Color(14858592), 70, 25, 70, 72);
        NodeIcon.fill(graphics2D, new Color(15978879), 43, 43, 57, 43, 57, 60, 43, 60);
        NodeIcon.fill(graphics2D, new Color(5781794), 48, 48, 52, 48, 52, 54, 48, 54);
        graphics2D.setColor(new Color(15252077));
        graphics2D.fillOval(25, 64, 5, 5);
        graphics2D.fillOval(70, 64, 5, 5);
        NodeIcon.star(graphics2D, new Color(16769184), 79, 23, 4);
    }

    private static void shop(Graphics2D graphics2D) {
        Color color = new Color(2700347);
        NodeIcon.line(graphics2D, color, 24, 31, 24, 78);
        NodeIcon.line(graphics2D, color, 76, 31, 76, 78);
        NodeIcon.fill(graphics2D, new Color(14464375), 20, 30, 80, 30, 84, 48, 16, 48);
        for (int i = 0; i < 4; ++i) {
            NodeIcon.fill(graphics2D, i % 2 == 0 ? new Color(10379623) : new Color(15912332), 20 + i * 15, 32, 35 + i * 15, 32, 37 + i * 15, 48, 17 + i * 15, 48);
        }
        graphics2D.setStroke(new BasicStroke(2.0f, 1, 1));
        NodeIcon.line(graphics2D, new Color(16769189), 24, 35, 75, 35);
        NodeIcon.fill(graphics2D, new Color(5003617), 26, 52, 74, 52, 74, 76, 26, 76);
        NodeIcon.fill(graphics2D, new Color(13874561), 30, 62, 45, 62, 45, 74, 30, 74);
        NodeIcon.line(graphics2D, new Color(9795926), 33, 67, 42, 67);
        NodeIcon.fill(graphics2D, new Color(8483469), 53, 59, 65, 59, 67, 73, 52, 73);
        graphics2D.setColor(new Color(12247000));
        graphics2D.fillOval(56, 55, 7, 7);
        NodeIcon.fill(graphics2D, new Color(12289360), 20, 73, 80, 73, 76, 83, 24, 83);
        NodeIcon.line(graphics2D, new Color(16767386), 25, 76, 75, 76);
        graphics2D.setColor(new Color(16766840));
        graphics2D.fillOval(65, 55, 18, 18);
        graphics2D.setColor(new Color(9856057));
        graphics2D.fillOval(69, 59, 10, 10);
        NodeIcon.line(graphics2D, new Color(16772016), 73, 60, 73, 68);
        NodeIcon.star(graphics2D, new Color(16769699), 84, 23, 4);
        graphics2D.setStroke(new BasicStroke(4.0f, 1, 1));
    }

    private static void event(Graphics2D graphics2D) {
        graphics2D.setColor(new Color(5848451));
        graphics2D.fillOval(20, 20, 60, 60);
        graphics2D.setColor(new Color(13153771));
        graphics2D.setStroke(new BasicStroke(5.0f, 1, 1));
        graphics2D.drawArc(27, 27, 46, 46, 35, 275);
        graphics2D.setColor(new Color(15454463));
        graphics2D.drawArc(39, 39, 22, 22, 185, 255);
        NodeIcon.fill(graphics2D, new Color(15981716), 49, 10, 53, 20, 63, 24, 53, 28, 49, 38, 45, 28, 35, 24, 45, 20);
        graphics2D.fillOval(69, 67, 7, 7);
        NodeIcon.star(graphics2D, new Color(14271231), 19, 62, 5);
        NodeIcon.star(graphics2D, new Color(16769189), 77, 39, 4);
    }

    private static void boss(Graphics2D graphics2D) {
        NodeIcon.fill(graphics2D, new Color(12803408), 18, 35, 18, 14, 39, 31, 50, 12, 61, 31, 82, 14, 82, 35);
        NodeIcon.line(graphics2D, new Color(15974769), 19, 38, 81, 38);
        NodeIcon.star(graphics2D, new Color(16767629), 50, 27, 7);
        NodeIcon.fill(graphics2D, new Color(7027258), 25, 43, 50, 35, 75, 43, 72, 76, 59, 85, 41, 85, 28, 76);
        NodeIcon.fill(graphics2D, new Color(11032145), 30, 48, 47, 40, 45, 66, 32, 69);
        NodeIcon.fill(graphics2D, new Color(9193542), 70, 48, 53, 40, 55, 66, 68, 69);
        NodeIcon.fill(graphics2D, new Color(15778413), 33, 52, 46, 49, 43, 61, 34, 63);
        NodeIcon.fill(graphics2D, new Color(15778413), 67, 52, 54, 49, 57, 61, 66, 63);
        NodeIcon.fill(graphics2D, new Color(0x2E2229), 46, 68, 54, 68, 50, 76);
        NodeIcon.line(graphics2D, new Color(15305840), 41, 85, 59, 85);
    }
}

