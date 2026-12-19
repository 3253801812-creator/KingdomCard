/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.ArtAssets;
import cardgame.Card;
import cardgame.CardType;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class PixelCardArt {
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();
    private static final V CAMERA = new V(0.0, 3.4, 6.5);
    private static final V FORWARD = new V(0.0, -0.28, -1.0).unit();
    private static final V RIGHT = new V(1.0, 0.0, 0.0);
    private static final V UP = RIGHT.cross(FORWARD).unit();
    private static final V LIGHT = new V(-3.0, 6.0, 4.0).unit();
    private static final int STEEL = 10270921;
    private static final int SILVER = 14477534;
    private static final int GOLD = 14464094;
    private static final int WOOD = 9590063;
    private static final int DARK = 2372422;
    private static final int TEAL = 5686717;
    private static final int RED = 11747395;
    private static final int GREEN = 6461771;
    private static final int PURPLE = 9462707;

    private PixelCardArt() {
    }

    static synchronized void paint(Graphics2D graphics2D, Card card, int n, int n2, int n3, int n4) {
        String string = card.id + ":" + card.name.replace("+", "");
        BufferedImage bufferedImage = CACHE.get(string);
        if (bufferedImage == null) {
            bufferedImage = PixelCardArt.render(card);
            CACHE.put(string, bufferedImage);
        }
        Graphics2D graphics2D2 = (Graphics2D)graphics2D.create();
        graphics2D2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics2D2.drawImage(bufferedImage, n, n2, n3, n4, null);
        graphics2D2.dispose();
    }

    private static BufferedImage render(Card card) {
        BufferedImage bufferedImage = ArtAssets.load("cards/" + card.id + ".png");
        if (bufferedImage != null) {
            return bufferedImage;
        }
        return PixelCardArt.renderNative(card);
    }

    static BufferedImage renderNative(Card card) {
        int n;
        Scene scene = new Scene();
        try {
            n = Integer.parseInt(card.id);
        }
        catch (NumberFormatException numberFormatException) {
            n = card.type == CardType.ATTACK ? 1 : (card.block > 0 ? 23 : 22);
        }
        PixelCardArt.compose(scene, n);
        BufferedImage bufferedImage = new BufferedImage(64, 64, 1);
        for (int i = 0; i < 64; ++i) {
            for (int j = 0; j < 64; ++j) {
                int n2;
                V v = CAMERA.add(RIGHT.mul(((double)j - 31.5) / 19.0)).add(UP.mul((31.5 - (double)i) / 19.0));
                Hit hit = scene.hit(v, FORWARD, 100.0);
                if (hit != null) {
                    V v2 = v.add(FORWARD.mul(hit.t));
                    V v3 = hit.shape.normal(v2);
                    double d = Math.max(0.0, v3.dot(LIGHT));
                    boolean bl = scene.hit(v2.add(v3.mul(0.025)), LIGHT, 100.0) != null;
                    double d2 = 0.22 + (bl ? 0.08 : 0.78) * d;
                    d2 = (double)Math.round(d2 * 6.0) / 6.0;
                    V v4 = LIGHT.sub(FORWARD).unit();
                    double d3 = Math.pow(Math.max(0.0, v3.dot(v4)), hit.shape.metal ? 15.0 : 40.0);
                    n2 = PixelCardArt.shade(hit.shape.color, d2, bl ? 0.0 : d3 * (hit.shape.metal ? 0.65 : 0.18));
                } else {
                    double d = (0.04 - v.y) / PixelCardArt.FORWARD.y;
                    if (d > 0.0) {
                        int n3;
                        V v5 = v.add(FORWARD.mul(d));
                        double d4 = Math.sqrt(v5.x * v5.x + v5.z * v5.z);
                        boolean bl = scene.hit(v5.add(new V(0.0, 0.04, 0.0)), LIGHT, 100.0) != null;
                        double d5 = bl ? 0.33 : Math.max(0.35, 0.8 - d4 * 0.1);
                        int n4 = n3 = n >= 32 ? 4801113 : 4018269;
                        if ((Math.floor(v5.x * 2.0) + Math.floor(v5.z * 2.0)) % 2.0 == 0.0) {
                            d5 *= 0.92;
                        }
                        n2 = PixelCardArt.shade(n3, d5, 0.0);
                    } else {
                        n2 = 1647408;
                    }
                }
                bufferedImage.setRGB(j, i, n2);
            }
        }
        return bufferedImage;
    }

    private static int shade(int n, double d, double d2) {
        int n2 = Math.min(255, (int)((double)(n >> 16 & 0xFF) * d + 255.0 * d2));
        int n3 = Math.min(255, (int)((double)(n >> 8 & 0xFF) * d + 244.0 * d2));
        int n4 = Math.min(255, (int)((double)(n & 0xFF) * d + 219.0 * d2));
        return n2 << 16 | n3 << 8 | n4;
    }

    private static void compose(Scene scene, int n) {
        switch (n) {
            case 1: {
                PixelCardArt.sword(scene, -0.7, 0.45, 0.25, 0.8, 2.65, -0.25, 10270921, false);
                break;
            }
            case 2: {
                PixelCardArt.sword(scene, -0.5, 0.5, 0.45, 0.75, 2.55, -0.4, 14477534, false);
                PixelCardArt.arc(scene, 0.0, 1.5, 0.0, 1.2, 14464094, 0);
                break;
            }
            case 3: {
                PixelCardArt.rock(scene, 0.0, 0.25, 0.0, 0.9);
                PixelCardArt.sword(scene, -0.4, 0.65, 0.4, 0.35, 2.9, -0.35, 10270921, false);
                PixelCardArt.sparks(scene, 0.0, 0.8, 11747395);
                break;
            }
            case 4: {
                PixelCardArt.sword(scene, -0.85, 0.5, -0.2, 0.75, 2.7, -0.5, 10270921, false);
                PixelCardArt.shield(scene, 0.35, 1.05, 0.55, 14464094, 0);
                break;
            }
            case 5: {
                PixelCardArt.plant(scene, -0.1, 0.0, 0.0, true);
                break;
            }
            case 6: {
                PixelCardArt.armor(scene, 10270921, 0);
                scene.bar(-0.1, 2.0, 0.42, 0.1, 1.4, 0.53, 0.055, 0.07, 2372422);
                break;
            }
            case 7: {
                scene.bar(-0.2, 0.25, 0.15, 0.1, 1.95, 0.0, 0.14, 0.13, 9590063);
                scene.orb(0.1, 1.95, 0.0, 0.24, 0.32, 0.23, 11747395);
                PixelCardArt.fire(scene, 0.1, 2.1, 0.0, 0.65);
                break;
            }
            case 8: {
                PixelCardArt.chest(scene);
                break;
            }
            case 9: {
                scene.box(0.0, 1.15, 0.0, 0.58, 0.75, 0.3, 11770483);
                scene.bar(-0.6, 1.8, 0.0, -1.0, 1.45, 0.1, 0.28, 0.3, 11770483);
                scene.bar(0.6, 1.8, 0.0, 1.0, 1.45, 0.1, 0.28, 0.3, 9599059);
                scene.orb(0.0, 1.9, 0.0, 0.23, 0.12, 0.24, 2372422);
                for (int i = 0; i < 4; ++i) {
                    scene.bar(-0.4 + (double)i * 0.25, 0.5, 0.29, -0.3 + (double)i * 0.2, 1.5, 0.3, 0.025, 0.025, 8414529);
                }
                break;
            }
            case 10: {
                PixelCardArt.shoe(scene, -0.5, 0.3, 0.15, false);
                PixelCardArt.shoe(scene, 0.45, 0.6, -0.35, false);
                break;
            }
            case 11: {
                PixelCardArt.sword(scene, -0.75, 0.4, 0.3, 0.8, 2.7, -0.4, 9590063, true);
                break;
            }
            case 12: {
                PixelCardArt.mushroom(scene, 11747395);
                break;
            }
            case 13: {
                PixelCardArt.bottle(scene, 0.0, 0.0, 0.0, 9462707, 1.0);
                break;
            }
            case 14: {
                for (int i = 0; i < 5; ++i) {
                    scene.orb(-0.7 + (double)i * 0.36, 0.2, 0.1, 0.38, 0.1, 0.65, 5686717);
                }
                PixelCardArt.sword(scene, -0.55, 0.5, 0.45, 0.7, 2.8, -0.3, 11747395, false);
                break;
            }
            case 15: {
                scene.bar(0.0, 0.3, 0.0, 0.0, 1.5, 0.0, 0.17, 0.16, 9590063);
                scene.bar(0.0, 1.5, 0.0, -0.7, 2.3, -0.1, 0.15, 0.15, 9590063);
                scene.bar(0.0, 1.5, 0.0, 0.7, 2.3, -0.1, 0.15, 0.15, 9590063);
                scene.bar(-0.7, 2.3, -0.1, 0.0, 1.8, 0.6, 0.035, 0.03, 13150846);
                scene.bar(0.7, 2.3, -0.1, 0.0, 1.8, 0.6, 0.035, 0.03, 13150846);
                scene.orb(0.0, 1.8, 0.6, 0.23, 0.2, 0.18, 10270921);
                break;
            }
            case 16: {
                PixelCardArt.sword(scene, -0.75, 0.4, 0.3, 0.8, 2.7, -0.4, 5686717, false);
                scene.orb(0.05, 1.5, 0.3, 0.13, 0.16, 0.12, 14464094);
                break;
            }
            case 17: {
                PixelCardArt.sword(scene, -0.5, 0.5, 0.45, 0.75, 2.7, -0.4, 5686717, false);
                PixelCardArt.arc(scene, -0.05, 1.6, -0.05, 1.2, 14477534, 0);
                PixelCardArt.arc(scene, 0.0, 1.5, 0.0, 1.0, 5686717, 1);
                break;
            }
            case 18: {
                PixelCardArt.sword(scene, -0.9, 0.4, 0.2, 0.35, 2.6, -0.2, 10270921, false);
                PixelCardArt.sword(scene, 0.7, 0.6, -0.5, -0.5, 2.5, -0.65, 5465721, false);
                break;
            }
            case 19: {
                PixelCardArt.cloak(scene, -0.35, 0.0, -0.45, false);
                PixelCardArt.sword(scene, 0.65, 0.65, 0.65, -0.15, 2.25, 0.5, 10270921, false);
                break;
            }
            case 20: {
                PixelCardArt.rock(scene, 0.0, 0.15, 0.0, 1.22);
                break;
            }
            case 21: {
                PixelCardArt.bottle(scene, 0.0, 0.0, 0.0, 11852870, 1.12);
                break;
            }
            case 22: {
                PixelCardArt.plant(scene, 0.0, 0.0, 0.0, false);
                break;
            }
            case 23: {
                PixelCardArt.armor(scene, 10270921, 1);
                break;
            }
            case 24: {
                PixelCardArt.mushroom(scene, 9462707);
                break;
            }
            case 25: {
                scene.solid(-0.68, 1.62, 0.0, 0.25, 0.65, 0.27, 11747395, false, 0.0);
                scene.solid(0.68, 1.62, 0.0, 0.25, 0.65, 0.27, 11747395, false, 0.0);
                for (int i = 0; i <= 10; ++i) {
                    double d = Math.PI + (double)i * Math.PI / 10.0;
                    scene.orb(Math.cos(d) * 0.68, 0.99 + Math.sin(d) * 0.6, 0.0, 0.27, 0.25, 0.27, 11747395);
                }
                scene.solid(-0.68, 2.18, 0.0, 0.255, 0.22, 0.28, 14477534, false, 0.0);
                scene.solid(0.68, 2.18, 0.0, 0.255, 0.22, 0.28, 14477534, false, 0.0);
                break;
            }
            case 26: {
                PixelCardArt.scroll(scene, -0.55, 0.65, 0.3, 14464094, -0.35);
                PixelCardArt.scroll(scene, 0.35, 1.15, -0.25, 6461771, 0.3);
                PixelCardArt.arc(scene, 0.0, 1.5, 0.0, 1.15, 5686717, 0);
                break;
            }
            case 27: {
                PixelCardArt.nest(scene);
                break;
            }
            case 28: {
                PixelCardArt.armor(scene, 10270921, 2);
                break;
            }
            case 29: {
                scene.orb(0.0, 1.35, 0.0, 0.85, 1.12, 0.58, 5663840);
                scene.box(-0.34, 1.6, 0.55, 0.22, 0.13, 0.09, 2372422);
                scene.box(0.34, 1.6, 0.55, 0.22, 0.13, 0.09, 2372422);
                scene.bar(0.0, 1.6, 0.62, 0.0, 0.95, 0.82, 0.16, 0.12, 10270921);
                scene.bar(-0.6, 2.15, 0.25, 0.45, 2.35, 0.15, 0.06, 0.06, 14464094);
                break;
            }
            case 30: {
                PixelCardArt.bow(scene, false);
                break;
            }
            case 31: {
                PixelCardArt.bow(scene, true);
                break;
            }
            case 32: {
                PixelCardArt.cloak(scene, -0.35, 0.0, -0.45, true);
                PixelCardArt.sword(scene, 0.5, 0.75, 0.7, 0.9, 2.2, 0.2, 5686717, false);
                scene.orb(-0.85, 0.3, 0.0, 0.5, 0.2, 0.45, 9462707);
                break;
            }
            case 33: {
                PixelCardArt.target(scene);
                scene.bar(-0.85, 0.6, 1.1, 0.05, 1.55, 0.25, 0.055, 0.055, 9590063);
                scene.orb(0.05, 1.55, 0.32, 0.15, 0.15, 0.16, 10270921);
                break;
            }
            case 34: {
                PixelCardArt.rock(scene, -0.4, 0.05, -0.2, 0.7);
                PixelCardArt.sword(scene, -0.65, 0.6, 0.4, 1.1, 2.55, -0.3, 14477534, false);
                break;
            }
            case 35: {
                PixelCardArt.rock(scene, -0.45, 0.1, 0.1, 0.65);
                PixelCardArt.rock(scene, 0.55, 0.1, -0.2, 0.6);
                PixelCardArt.fire(scene, 0.0, 0.7, 0.0, 1.6);
                PixelCardArt.sparks(scene, 0.0, 1.8, 14464094);
                break;
            }
            case 36: {
                for (int i = 0; i < 5; ++i) {
                    double d = 0.35 + (double)i * 0.46;
                    for (int j = 0; j < 11; ++j) {
                        double d2 = (double)j * 0.57 + (double)i * 0.6;
                        double d3 = 0.25 + (double)i * 0.17;
                        scene.orb(Math.cos(d2) * d3, d + 0.11 * Math.sin(d2), Math.sin(d2) * d3, d3 * 0.36, 0.13, d3 * 0.32, j % 3 == 0 ? 14477534 : 5686717);
                    }
                }
                scene.box(-0.8, 1.1, 0.45, 0.2, 0.1, 0.16, 9590063);
                break;
            }
            case 37: {
                PixelCardArt.shield(scene, 0.0, 1.25, 0.0, 5686717, 1);
                scene.bar(-0.5, 1.2, 0.65, 0.5, 1.2, 0.65, 0.11, 0.1, 6461771);
                scene.bar(0.0, 0.7, 0.65, 0.0, 1.7, 0.65, 0.11, 0.1, 6461771);
                PixelCardArt.arc(scene, 0.0, 1.4, -0.3, 1.2, 9462707, 1);
                break;
            }
            case 38: {
                PixelCardArt.bottle(scene, -0.55, 0.05, 0.3, 11747395, 0.67);
                PixelCardArt.bottle(scene, 0.5, 0.6, -0.25, 9462707, 0.67);
                for (int i = 0; i < 3; ++i) {
                    scene.orb(-0.6 + (double)i * 0.6, 2.6, 0.0, 0.13, 0.13, 0.13, 5686717);
                }
                break;
            }
            case 39: {
                scene.orb(0.0, 1.8, -0.25, 0.8, 0.9, 0.55, 5686717);
                scene.orb(-0.27, 1.95, 0.25, 0.12, 0.12, 0.1, 2372422);
                scene.orb(0.27, 1.95, 0.25, 0.12, 0.12, 0.1, 2372422);
                scene.bar(-0.55, 1.4, 0.0, -1.0, 0.8, 0.4, 0.2, 0.2, 5686717);
                scene.bar(0.55, 1.4, 0.0, 1.0, 0.8, 0.4, 0.2, 0.2, 5686717);
                PixelCardArt.plant(scene, 0.0, -0.2, 0.5, false);
                break;
            }
            case 40: {
                scene.orb(0.15, 0.65, 0.0, 0.8, 0.6, 0.65, 8278327);
                scene.orb(0.1, 1.25, 0.0, 0.4, 0.18, 0.3, 14464094);
                for (int i = 0; i < 5; ++i) {
                    PixelCardArt.coin(scene, -0.7 + (double)i * 0.32, 0.17 + (double)(i % 2) * 0.13, 0.65);
                }
                PixelCardArt.scroll(scene, -0.7, 1.5, -0.4, 14464094, 0.0);
                break;
            }
            case 41: {
                PixelCardArt.scroll(scene, -0.65, 0.7, 0.1, 9462707, -0.35);
                PixelCardArt.scroll(scene, 0.55, 1.4, -0.2, 5686717, 0.4);
                PixelCardArt.arc(scene, 0.0, 1.5, 0.0, 1.25, 14464094, 0);
                PixelCardArt.sparks(scene, 0.0, 1.5, 5686717);
                break;
            }
            case 42: {
                scene.orb(0.0, 0.35, 0.0, 0.7, 0.28, 0.65, 14464094);
                scene.orb(0.0, 1.45, 0.0, 0.86, 0.86, 0.86, 9462707);
                scene.orb(-0.23, 1.7, 0.69, 0.37, 0.22, 0.18, 5686717);
                scene.orb(-0.2, 1.72, 0.85, 0.08, 0.18, 0.05, 2372422);
                break;
            }
            case 43: {
                PixelCardArt.shield(scene, 0.0, 1.35, 0.0, 14464094, 2);
                break;
            }
            case 44: {
                scene.bar(-0.65, 0.2, 0.45, 0.65, 2.4, -0.4, 0.09, 0.09, 9590063);
                scene.blade(new V(0.55, 2.22, -0.3), new V(0.95, 2.95, -0.6), 0.25, 0.12, 10270921);
                scene.orb(0.62, 2.37, -0.37, 0.16, 0.13, 0.16, 14464094);
                break;
            }
            case 45: {
                PixelCardArt.armor(scene, 14477534, 3);
                break;
            }
            case 46: {
                PixelCardArt.shoe(scene, 0.0, 0.5, 0.2, true);
                for (int i = -1; i <= 1; i += 2) {
                    for (int j = 0; j < 5; ++j) {
                        scene.blade(new V((double)i * 0.3, 1.0, 0.0), new V((double)i * (0.65 + (double)j * 0.1), 1.5 + (double)j * 0.21, -0.2), 0.18, 0.07, 14477534);
                    }
                }
                break;
            }
            case 47: {
                scene.bar(-0.8, 0.3, 0.0, 0.65, 2.5, -0.1, 0.38, 0.38, 12025687);
                PixelCardArt.shield(scene, -0.1, 1.45, 0.5, 9462707, 3);
                break;
            }
            case 48: {
                PixelCardArt.rock(scene, 0.0, 0.0, 0.0, 1.1);
                PixelCardArt.sword(scene, 0.0, 1.2, 0.1, 0.1, 3.0, -0.1, 14477534, false);
                break;
            }
            case 49: {
                PixelCardArt.scales(scene);
                break;
            }
            case 86: {
                PixelCardArt.sword(scene, -0.8, 0.3, 0.2, 0.85, 2.8, -0.2, 14477534, false);
                PixelCardArt.sword(scene, 0.8, 0.3, 0.4, -0.85, 2.8, -0.4, 10270921, false);
                PixelCardArt.sparks(scene, 0.0, 1.6, 14464094);
                break;
            }
            case 87: {
                PixelCardArt.shield(scene, 0.0, 1.4, 0.0, 5686717, 1);
                PixelCardArt.arc(scene, 0.0, 1.5, 0.0, 1.2, 14477534, 1);
                break;
            }
            case 88: {
                scene.box(-0.65, 0.9, 0.0, 0.35, 0.55, 0.3, 11747395);
                scene.box(0.65, 1.9, 0.0, 0.35, 0.55, 0.3, 5686717);
                PixelCardArt.arc(scene, 0.0, 1.4, 0.0, 1.0, 14464094, 1);
                PixelCardArt.arc(scene, 0.0, 1.4, 0.1, 0.7, 14477534, 0);
                break;
            }
            case 89: {
                PixelCardArt.rock(scene, 0.0, 0.25, 0.0, 0.9);
                scene.orb(0.0, 1.45, 0.0, 0.55, 0.65, 0.55, 8449624);
                for (int i = 0; i < 3; ++i) {
                    double d = (double)i * Math.PI * 2.0 / 3.0;
                    scene.bar(0.0, 1.5, 0.0, Math.cos(d) * 0.95, 1.5 + Math.sin(d) * 0.95, 0.0, 0.22, 0.22, 2372422);
                }
                PixelCardArt.sparks(scene, 0.0, 1.7, 5686717);
                break;
            }
            case 90: {
                scene.box(0.0, 0.45, 0.0, 0.75, 0.25, 0.5, 2372422);
                scene.box(0.0, 1.0, 0.0, 1.0, 0.25, 0.4, 10270921);
                PixelCardArt.sword(scene, -0.7, 1.25, 0.3, 0.8, 2.5, -0.1, 0xFF9944, false);
                PixelCardArt.sparks(scene, 0.25, 1.7, 14464094);
                break;
            }
            case 91: {
                for (int i = -1; i <= 1; i += 2) {
                    scene.box((double)i * 0.48, 0.8, 0.0, 0.32, 0.55, 0.28, 9065268);
                    scene.orb((double)i * 0.48, 1.65, 0.0, 0.36, 0.5, 0.3, 11761994);
                    for (int j = 0; j < 3; ++j) {
                        scene.bar((double)i * 0.48 + (double)(j - 1) * 0.18, 1.5, 0.27, (double)i * 0.48 + (double)(j - 1) * 0.18, 2.15, 0.25, 0.12, 0.12, 14464094);
                    }
                }
                break;
            }
            case 92: {
                for (int i = -1; i <= 1; i += 2) {
                    scene.orb((double)i * 0.6, 1.6, -0.1, 0.58, 0.95, 0.12, 5686717);
                    scene.bar((double)i * 0.1, 0.8, 0.1, (double)i * 0.9, 2.4, -0.15, 0.05, 0.06, 14464094);
                }
                scene.orb(0.0, 1.25, 0.2, 0.24, 0.75, 0.25, 2372422);
                scene.orb(0.0, 2.1, 0.2, 0.35, 0.28, 0.3, 14464094);
                break;
            }
            case 93: {
                int n2;
                for (n2 = 0; n2 < 7; ++n2) {
                    double d = -0.9 + (double)n2 * 0.43;
                    scene.orb(Math.cos(d) * 0.85 - 0.2, 1.4 + Math.sin(d) * 0.85, 0.0, 0.28, 0.32, 0.3, n2 % 2 == 0 ? 5686717 : 4955837);
                }
                for (n2 = 0; n2 < 5; ++n2) {
                    PixelCardArt.arc(scene, (double)(n2 - 2) * 0.12, 0.8 + (double)n2 * 0.25, (double)n2 * 0.1, 0.65 + (double)n2 * 0.1, n2 % 2 == 0 ? 5686717 : 14477534, 1);
                }
                PixelCardArt.sparks(scene, 0.1, 1.9, 14477534);
                break;
            }
            case 94: {
                PixelCardArt.sword(scene, -0.9, 0.3, 0.2, 0.7, 2.7, -0.2, 10270921, false);
                PixelCardArt.sword(scene, 0.9, 0.5, -0.1, -0.65, 2.6, 0.1, 14464094, false);
                PixelCardArt.arc(scene, 0.0, 1.6, 0.3, 1.0, 11747395, 0);
                break;
            }
            case 95: {
                PixelCardArt.sword(scene, -0.5, 0.3, 0.2, 0.55, 2.9, -0.15, 5686717, false);
                for (int i = 0; i < 4; ++i) {
                    scene.blade(new V(-0.3 + (double)i * 0.2, 0.7 + (double)i * 0.4, 0.15), new V(-0.8 + (double)i * 0.2, 1.6 + (double)i * 0.4, 0.0), 0.2, 0.15, 14477534);
                }
                PixelCardArt.sparks(scene, 0.2, 1.8, 5686717);
                break;
            }
            case 96: {
                PixelCardArt.shield(scene, 0.0, 1.3, 0.0, 14464094, 3);
                PixelCardArt.arc(scene, 0.0, 1.6, -0.3, 1.15, 14477534, 1);
                PixelCardArt.sparks(scene, 0.0, 2.4, 14464094);
                break;
            }
            case 97: {
                PixelCardArt.shield(scene, 0.0, 1.3, 0.0, 10270921, 2);
                for (int i = -1; i <= 1; ++i) {
                    scene.blade(new V((double)i * 0.5, 1.4, 0.4), new V((double)i * 0.8, 2.4, 1.0), 0.2, 0.2, 14477534);
                }
                break;
            }
            case 98: {
                for (int i = 0; i < 4; ++i) {
                    scene.box(((double)i - 1.5) * 0.3, 0.65 + (double)i * 0.45, (double)(-i) * 0.12, 0.55, 0.35, 0.08, i % 2 == 0 ? 5686717 : 9462707);
                    scene.orb(((double)i - 1.5) * 0.3, 0.65 + (double)i * 0.45, 0.1 - (double)i * 0.12, 0.14, 0.15, 0.05, 14464094);
                }
                PixelCardArt.arc(scene, 0.0, 1.4, 0.0, 1.2, 14477534, 0);
                break;
            }
            case 99: {
                scene.box(0.0, 1.25, 0.0, 0.8, 0.85, 0.3, 15259299);
                scene.box(0.0, 1.25, 0.33, 0.85, 0.9, 0.08, 9462707);
                scene.bar(0.0, 0.7, 0.45, 0.0, 1.9, 0.45, 0.12, 0.1, 14464094);
                scene.bar(-0.45, 1.3, 0.45, 0.45, 1.3, 0.45, 0.12, 0.1, 14464094);
                PixelCardArt.arc(scene, 0.0, 2.45, 0.0, 0.6, 14464094, 1);
                break;
            }
            case 100: {
                PixelCardArt.cloak(scene, 0.0, 0.0, 0.0, false);
                PixelCardArt.arc(scene, -0.1, 1.2, 0.3, 1.05, 5686717, 1);
                PixelCardArt.arc(scene, 0.1, 2.0, -0.1, 0.9, 14477534, 0);
                break;
            }
            case 101: {
                int n3;
                for (n3 = -1; n3 <= 1; n3 += 2) {
                    scene.box((double)n3 * 0.95, 1.4, 0.0, 0.18, 1.35, 0.35, 2372422);
                }
                scene.box(0.0, 2.7, 0.0, 1.1, 0.18, 0.35, 10270921);
                for (n3 = -2; n3 <= 2; ++n3) {
                    scene.bar((double)n3 * 0.32, 0.15, 0.0, (double)n3 * 0.32, 2.6, 0.0, 0.12, 0.14, 10270921);
                }
                scene.bar(-0.85, 1.25, 0.1, 0.85, 1.25, 0.1, 0.12, 0.16, 14464094);
                scene.orb(0.3, 1.4, 0.25, 0.16, 0.2, 0.1, 14464094);
                break;
            }
            case 82: {
                PixelCardArt.cloak(scene, 0.0, 0.0, 0.0, true);
                break;
            }
            default: {
                PixelCardArt.sword(scene, -0.6, 0.4, 0.2, 0.7, 2.6, -0.2, 10270921, false);
            }
        }
    }

    private static void sword(Scene scene, double d, double d2, double d3, double d4, double d5, double d6, int n, boolean bl) {
        V v = new V(d, d2, d3);
        V v2 = new V(d4, d5, d6);
        V v3 = v2.sub(v).unit();
        V v4 = v3.cross(new V(0.0, 0.0, 1.0)).unit();
        V v5 = v.add(v3.mul(0.48));
        V v6 = v2;
        scene.bar(d, d2, d3, v5.x, v5.y, v5.z, 0.11, 0.12, bl ? 9590063 : 5718583);
        scene.orb(d, d2, d3, 0.16, 0.16, 0.16, 14464094);
        V v7 = v5.add(v4.mul(0.43));
        V v8 = v5.sub(v4.mul(0.43));
        scene.bar(v7.x, v7.y, v7.z, v8.x, v8.y, v8.z, 0.1, 0.13, 14464094);
        scene.blade(v5, v6, 0.21, 0.105, n);
        V v9 = v5.add(new V(0.0, 0.0, 0.09));
        V v10 = v6.add(new V(0.0, 0.0, 0.03));
        scene.bar(v9.x, v9.y, v9.z, v10.x, v10.y, v10.z, 0.055, 0.045, bl ? 12749902 : 14477534);
        for (int i = 0; i < 3; ++i) {
            V v11 = v.add(v3.mul(0.1 + (double)i * 0.1));
            scene.orb(v11.x, v11.y, v11.z, 0.115, 0.05, 0.13, 10451012);
        }
    }

    private static void armor(Scene scene, int n, int n2) {
        scene.orb(0.0, 1.25, 0.0, 0.73, 0.85, 0.48, n);
        scene.orb(-0.73, 1.97, -0.02, 0.42, 0.26, 0.43, n);
        scene.orb(0.73, 1.97, -0.02, 0.42, 0.26, 0.43, n);
        scene.orb(0.0, 2.12, 0.0, 0.3, 0.13, 0.27, 2372422);
        scene.bar(-0.58, 0.65, 0.12, 0.58, 0.65, 0.12, 0.15, 0.42, n2 == 1 ? 9590063 : 10270921);
        if (n2 == 0) {
            scene.box(-0.48, 0.42, 0.08, 0.16, 0.2, 0.3, n);
            scene.box(0.45, 0.5, 0.12, 0.22, 0.12, 0.32, n);
        } else if (n2 == 1) {
            for (int i = 0; i < 3; ++i) {
                scene.orb(-0.22, 1.75 - (double)i * 0.35, 0.46, 0.05, 0.06, 0.05, 14464094);
            }
        } else if (n2 == 2) {
            for (int i = 0; i < 6; ++i) {
                for (int j = 0; j < 6; ++j) {
                    double d = -0.48 + (double)j * 0.19;
                    double d2 = 0.8 + (double)i * 0.19;
                    double d3 = 0.42 - Math.abs(d) * 0.2;
                    scene.orb(d, d2, d3, 0.1, 0.1, 0.07, 14477534);
                    scene.orb(d, d2 + 0.02, d3 + 0.055, 0.042, 0.046, 0.025, 2372422);
                }
            }
        } else {
            scene.box(0.0, 2.5, 0.0, 0.4, 0.38, 0.36, 10270921);
            scene.box(0.0, 2.5, 0.35, 0.32, 0.055, 0.045, 2372422);
            scene.bar(-0.94, 1.75, 0.0, -1.0, 0.85, 0.1, 0.2, 0.23, 10270921);
            scene.bar(0.94, 1.75, 0.0, 1.0, 0.85, 0.1, 0.2, 0.23, 10270921);
        }
    }

    private static void shield(Scene scene, double d, double d2, double d3, int n, int n2) {
        int n3;
        scene.orb(d, d2, d3, 0.86, 1.02, 0.28, 14464094);
        scene.orb(d, d2, d3 + 0.12, 0.72, 0.88, 0.31, n);
        scene.orb(d, d2, d3 + 0.4, 0.24, 0.25, 0.16, n2 == 2 ? 14464094 : 10270921);
        for (n3 = -1; n3 <= 1; n3 += 2) {
            scene.orb(d + (double)n3 * 0.64, d2 + 0.47, d3 + 0.21, 0.065, 0.065, 0.07, 14477534);
            scene.orb(d + (double)n3 * 0.58, d2 - 0.48, d3 + 0.21, 0.065, 0.065, 0.07, 14477534);
        }
        if (n2 >= 2) {
            scene.bar(d - 0.34, d2 + 0.2, d3 + 0.41, d + 0.34, d2 + 0.2, d3 + 0.41, 0.1, 0.09, 14464094);
            for (n3 = 0; n3 < 3; ++n3) {
                scene.bar(d - 0.28 + (double)n3 * 0.28, d2 + 0.2, d3 + 0.43, d - 0.28 + (double)n3 * 0.28, d2 + 0.55, d3 + 0.43, 0.065, 0.06, 14464094);
            }
        }
    }

    private static void rock(Scene scene, double d, double d2, double d3, double d4) {
        scene.solid(d, d2 + d4 * 0.67, d3, d4, d4 * 0.67, d4 * 0.7, 7831690, false, 0.35);
        scene.solid(d - d4 * 0.32, d2 + d4 * 1.05, d3 - d4 * 0.1, d4 * 0.7, d4 * 0.25, d4 * 0.53, 0xA2AAA8, false, -0.25);
        scene.solid(d + d4 * 0.6, d2 + d4 * 0.35, d3 + d4 * 0.15, d4 * 0.45, d4 * 0.35, d4 * 0.52, 0x566776, false, 0.6);
        scene.bar(d - d4 * 0.3, d2 + d4 * 1.3, d3 + d4 * 0.38, d, d2 + d4 * 0.6, d3 + d4 * 0.73, 0.025, 0.025, 2372422);
    }

    private static void bottle(Scene scene, double d, double d2, double d3, int n, double d4) {
        double d5 = d4;
        scene.orb(d, d2 + 0.85 * d5, d3, 0.65 * d5, 0.73 * d5, 0.6 * d5, 11982029);
        scene.orb(d, d2 + 0.7 * d5, d3 + 0.18 * d5, 0.53 * d5, 0.49 * d5, 0.48 * d5, n);
        scene.box(d, d2 + 1.62 * d5, d3, 0.23 * d5, 0.3 * d5, 0.23 * d5, 11982029);
        scene.box(d, d2 + 1.96 * d5, d3, 0.28 * d5, 0.12 * d5, 0.26 * d5, 9590063);
        scene.orb(d - 0.29 * d5, d2 + 1.1 * d5, d3 + 0.44 * d5, 0.09 * d5, 0.29 * d5, 0.06 * d5, 14477534);
        scene.orb(d + 0.15 * d5, d2 + 0.55 * d5, d3 + 0.6 * d5, 0.12 * d5, 0.13 * d5, 0.04 * d5, 13746825);
    }

    private static void plant(Scene scene, double d, double d2, double d3, boolean bl) {
        double d4;
        int n;
        scene.orb(d, d2 + 0.12, d3, 0.45, 0.12, 0.35, 9590063);
        scene.bar(d, d2 + 0.2, d3, d + 0.1, d2 + 1.9, d3, 0.055, 0.055, 6461771);
        for (n = 0; n < 4; ++n) {
            d4 = n % 2 == 0 ? -1.0 : 1.0;
            double d5 = d2 + 0.55 + (double)n * 0.29;
            scene.orb(d + d4 * 0.28, d5, d3 + 0.09, 0.38, 0.15, 0.18, n % 2 == 0 ? 6461771 : 9747040);
        }
        if (bl) {
            for (n = 0; n < 5; ++n) {
                d4 = (double)n * Math.PI * 2.0 / 5.0;
                scene.orb(d + 0.1 + Math.cos(d4) * 0.3, d2 + 2.0 + Math.sin(d4) * 0.3, d3, 0.23, 0.26, 0.16, 9462707);
            }
            scene.orb(d + 0.1, d2 + 2.0, d3 + 0.18, 0.15, 0.15, 0.13, 14464094);
        } else {
            scene.orb(d + 0.1, d2 + 2.0, d3, 0.19, 0.29, 0.2, 14464094);
            scene.orb(d + 0.03, d2 + 2.12, d3 + 0.16, 0.1, 0.16, 0.1, 15261083);
        }
    }

    private static void mushroom(Scene scene, int n) {
        scene.orb(0.0, 0.75, 0.0, 0.25, 0.65, 0.26, 0xDDD0AD);
        scene.orb(0.0, 1.64, 0.0, 1.06, 0.57, 0.86, n);
        scene.orb(0.0, 1.4, 0.03, 0.94, 0.12, 0.72, 10123610);
        scene.orb(-0.45, 2.12, 0.38, 0.17, 0.08, 0.16, 14477534);
        scene.orb(0.4, 2.05, 0.5, 0.2, 0.1, 0.16, 14477534);
        scene.orb(0.1, 2.2, -0.05, 0.13, 0.06, 0.15, 14477534);
        scene.orb(-0.68, 1.98, 0.48, 0.12, 0.09, 0.1, 14477534);
        for (int i = 0; i < 4; ++i) {
            scene.bar(-0.6 + (double)i * 0.4, 1.37, 0.05, -0.6 + (double)i * 0.4, 1.36, 0.62, 0.025, 0.025, 6837059);
        }
    }

    private static void shoe(Scene scene, double d, double d2, double d3, boolean bl) {
        scene.orb(d, d2, d3, 0.43, 0.16, 0.7, 5650466);
        scene.orb(d, d2 + 0.15, d3 + 0.12, 0.4, 0.19, 0.65, bl ? 14464094 : 11967579);
        scene.orb(d, d2 + 0.27, d3 - 0.35, 0.31, 0.3, 0.26, 9590063);
        scene.bar(d - 0.28, d2 + 0.34, d3 + 0.15, d + 0.28, d2 + 0.34, d3 + 0.15, 0.08, 0.08, 14464094);
        scene.bar(d - 0.25, d2 + 0.28, d3 + 0.43, d + 0.25, d2 + 0.28, d3 + 0.43, 0.07, 0.07, 14464094);
    }

    private static void chest(Scene scene) {
        scene.box(0.0, 0.8, 0.0, 0.92, 0.6, 0.62, 9590063);
        scene.orb(0.0, 1.44, 0.0, 0.92, 0.46, 0.62, 12092483);
        for (int i = -1; i <= 1; i += 2) {
            scene.box((double)i * 0.57, 0.85, 0.0, 0.08, 0.64, 0.65, 14464094);
            scene.orb((double)i * 0.57, 1.45, 0.0, 0.09, 0.47, 0.65, 14464094);
        }
        scene.box(0.0, 1.13, 0.64, 0.19, 0.23, 0.09, 14464094);
        scene.box(0.0, 1.13, 0.74, 0.04, 0.08, 0.03, 2372422);
    }

    private static void bow(Scene scene, boolean bl) {
        int n;
        for (n = 0; n < 9; ++n) {
            double d = 0.35 + (double)n * 0.27;
            double d2 = 0.15 + 0.62 * Math.sin((double)n * Math.PI / 8.0);
            scene.orb(d2, d, -0.1, 0.13, 0.19, 0.14, 9590063);
        }
        scene.bar(0.15, 0.35, -0.1, -0.4, 1.43, 0.3, 0.025, 0.025, 14477534);
        scene.bar(-0.4, 1.43, 0.3, 0.15, 2.51, -0.1, 0.025, 0.025, 14477534);
        scene.bar(-0.4, 1.43, 0.3, 0.95, 1.43, 0.1, 0.04, 0.04, 9590063);
        scene.orb(1.0, 1.43, 0.1, 0.19, 0.11, 0.1, 10270921);
        if (bl) {
            scene.bar(-0.45, 0.85, 0.6, 0.7, 1.85, -0.7, 0.19, 0.19, 9590063);
            scene.box(-0.3, 1.0, 0.45, 0.1, 0.28, 0.12, 10270921);
            for (n = 0; n < 3; ++n) {
                scene.bar(-0.3 + (double)n * 0.13, 1.5, 0.2, 0.5 + (double)n * 0.13, 2.05, -0.4, 0.035, 0.035, 10270921);
            }
        }
    }

    private static void scroll(Scene scene, double d, double d2, double d3, int n, double d4) {
        scene.solid(d, d2, d3, 0.42, 0.63, 0.07, 14142896, false, d4);
        for (int i = -1; i <= 1; i += 2) {
            scene.orb(d, d2 + (double)i * 0.6, d3, 0.5, 0.12, 0.14, 14464094);
        }
        scene.orb(d, d2, d3 + 0.1, 0.2, 0.27, 0.04, n);
    }

    private static void nest(Scene scene) {
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 10; ++j) {
                double d = (double)j * Math.PI / 5.0 + (double)i * 0.3;
                double d2 = 0.63 + (double)i * 0.09;
                double d3 = d + 0.7;
                scene.bar(Math.cos(d) * d2, 0.25 + (double)i * 0.17, Math.sin(d) * d2, Math.cos(d3) * d2, 0.3 + (double)i * 0.17, Math.sin(d3) * d2, 0.07, 0.07, j % 2 == 0 ? 9590063 : 14464094);
            }
        }
        scene.orb(-0.28, 0.62, 0.05, 0.24, 0.35, 0.24, 14278587);
        scene.orb(0.27, 0.68, -0.12, 0.25, 0.37, 0.25, 14801080);
        scene.orb(0.1, 0.55, 0.3, 0.22, 0.32, 0.22, 13224353);
    }

    private static void cloak(Scene scene, double d, double d2, double d3, boolean bl) {
        int n;
        int n2 = bl ? 3425367 : 6510969;
        scene.orb(d, d2 + 1.05, d3, 0.72, 1.0, 0.4, n2);
        scene.orb(d, d2 + 2.05, d3, 0.52, 0.62, 0.46, n2);
        scene.orb(d, d2 + 2.08, d3 + 0.3, 0.37, 0.44, 0.22, 1383211);
        for (n = -1; n <= 1; n += 2) {
            scene.orb(d + (double)n * 0.16, d2 + 2.15, d3 + 0.5, 0.07, 0.045, 0.04, 5686717);
            scene.bar(d + (double)n * 0.5, d2 + 1.65, d3, d + (double)n * 0.8, d2 + 0.8, d3 + 0.15, 0.2, 0.22, n2);
        }
        for (n = 0; n < 4; ++n) {
            scene.bar(d - 0.5 + (double)n * 0.32, d2 + 0.2, d3 + 0.25, d - 0.3 + (double)n * 0.19, d2 + 1.15, d3 + 0.35, 0.07, 0.05, 4544626);
        }
    }

    private static void target(Scene scene) {
        scene.orb(0.0, 1.5, 0.0, 1.03, 1.03, 0.25, 9590063);
        scene.orb(0.0, 1.5, 0.2, 0.84, 0.84, 0.12, 14477534);
        scene.orb(0.0, 1.5, 0.3, 0.6, 0.6, 0.08, 11747395);
        scene.orb(0.0, 1.5, 0.37, 0.35, 0.35, 0.06, 14477534);
        scene.orb(0.0, 1.5, 0.43, 0.14, 0.14, 0.05, 11747395);
        scene.bar(-0.45, 0.1, -0.1, 0.0, 1.2, -0.1, 0.1, 0.1, 9590063);
        scene.bar(0.45, 0.1, -0.1, 0.0, 1.2, -0.1, 0.1, 0.1, 9590063);
    }

    private static void fire(Scene scene, double d, double d2, double d3, double d4) {
        for (int i = 0; i < 5; ++i) {
            double d5 = (double)(i - 2) * d4 * 0.2;
            double d6 = d4 * (i == 2 ? 1.0 : 0.7);
            scene.orb(d + d5, d2 + d6 * 0.45, d3, 0.2 * d4, d6 * 0.65, 0.24 * d4, 14112034);
            scene.orb(d + d5 - 0.03, d2 + d6 * 0.38, d3 + 0.17 * d4, 0.12 * d4, d6 * 0.4, 0.12 * d4, 14464094);
        }
    }

    private static void arc(Scene scene, double d, double d2, double d3, double d4, int n, int n2) {
        for (int i = 0; i < 10; ++i) {
            double d5 = (double)i * 0.36 + (double)n2 * 2.2;
            scene.orb(d + Math.cos(d5) * d4, d2 + Math.sin(d5) * d4 * 0.64, d3 + Math.sin(d5) * 0.65, 0.1, 0.06, 0.08, n);
        }
    }

    private static void sparks(Scene scene, double d, double d2, int n) {
        for (int i = 0; i < 5; ++i) {
            scene.orb(d + Math.cos((double)i * 2.3) * 1.1, d2 + Math.sin((double)i * 2.3) * 0.55, 0.3, 0.07, 0.13, 0.07, n);
        }
    }

    private static void coin(Scene scene, double d, double d2, double d3) {
        scene.orb(d, d2, d3, 0.25, 0.07, 0.24, 14464094);
        scene.orb(d, d2 + 0.07, d3, 0.14, 0.025, 0.14, 15914635);
    }

    private static void scales(Scene scene) {
        scene.box(0.0, 0.15, 0.0, 0.65, 0.15, 0.4, 2372422);
        scene.bar(0.0, 0.3, 0.0, 0.0, 2.35, 0.0, 0.09, 0.1, 14464094);
        scene.bar(-1.1, 2.2, 0.0, 1.1, 2.5, 0.0, 0.07, 0.07, 14464094);
        for (int i = -1; i <= 1; i += 2) {
            double d = (double)i * 0.95;
            double d2 = i < 0 ? 2.2 : 2.45;
            scene.bar(d, d2, 0.0, d - 0.28, 1.05, 0.18, 0.025, 0.025, 14464094);
            scene.bar(d, d2, 0.0, d + 0.28, 1.05, 0.18, 0.025, 0.025, 14464094);
            scene.orb(d, 1.0, 0.18, 0.4, 0.1, 0.35, 14464094);
        }
        scene.orb(-0.95, 1.25, 0.18, 0.22, 0.23, 0.19, 11747395);
        scene.bar(0.8, 1.1, 0.2, 1.15, 1.7, 0.1, 0.09, 0.04, 14477534);
        scene.orb(0.0, 2.55, 0.0, 0.25, 0.28, 0.22, 2372422);
        scene.bar(-0.17, 2.65, 0.0, -0.23, 2.95, -0.03, 0.07, 0.07, 2372422);
        scene.bar(0.17, 2.65, 0.0, 0.23, 2.95, -0.03, 0.07, 0.07, 2372422);
        scene.orb(0.0, 2.51, 0.23, 0.12, 0.09, 0.2, 2372422);
        scene.orb(-0.12, 2.6, 0.2, 0.04, 0.035, 0.03, 14464094);
    }

    private static final class Scene {
        final List<Shape> shapes = new ArrayList<Shape>();

        private Scene() {
        }

        Hit hit(V v, V v2, double d) {
            Shape shape = null;
            double d2 = d;
            for (Shape shape2 : this.shapes) {
                double d3 = shape2.intersect(v, v2);
                if (!(d3 < d2)) continue;
                d2 = d3;
                shape = shape2;
            }
            return shape == null ? null : new Hit(shape, d2);
        }

        void blade(V v, V v2, double d, double d2, int n) {
            this.shapes.add(new Blade(v, v2, d, d2, n));
        }

        void solid(double d, double d2, double d3, double d4, double d5, double d6, int n, boolean bl, double d7) {
            double d8 = Math.cos(d7);
            double d9 = Math.sin(d7);
            this.shapes.add(new Shape(new V(d, d2, d3), new V(d8, 0.0, -d9), new V(0.0, 1.0, 0.0), new V(d9, 0.0, d8), d4, d5, d6, n, bl, n == 10270921 || n == 14464094 || n == 14477534 || n == 5686717));
        }

        void box(double d, double d2, double d3, double d4, double d5, double d6, int n) {
            this.solid(d, d2, d3, d4, d5, d6, n, false, -0.42);
        }

        void orb(double d, double d2, double d3, double d4, double d5, double d6, int n) {
            this.solid(d, d2, d3, d4, d5, d6, n, true, 0.0);
        }

        void bar(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n) {
            V v = new V(d, d2, d3);
            V v2 = new V(d4, d5, d6);
            V v3 = v2.sub(v).unit();
            V v4 = v3.cross(Math.abs(v3.z) < 0.85 ? new V(0.0, 0.0, 1.0) : new V(1.0, 0.0, 0.0)).unit();
            V v5 = v4.cross(v3).unit();
            double d9 = Math.sqrt(v2.sub(v).dot(v2.sub(v)));
            this.shapes.add(new Shape(v.add(v2).mul(0.5), v4, v3, v5, d7, d9 / 2.0, d8, n, false, n == 10270921 || n == 14464094 || n == 14477534 || n == 5686717));
        }
    }

    private static final class V {
        final double x;
        final double y;
        final double z;

        V(double d, double d2, double d3) {
            this.x = d;
            this.y = d2;
            this.z = d3;
        }

        V add(V v) {
            return new V(this.x + v.x, this.y + v.y, this.z + v.z);
        }

        V sub(V v) {
            return new V(this.x - v.x, this.y - v.y, this.z - v.z);
        }

        V mul(double d) {
            return new V(this.x * d, this.y * d, this.z * d);
        }

        double dot(V v) {
            return this.x * v.x + this.y * v.y + this.z * v.z;
        }

        V cross(V v) {
            return new V(this.y * v.z - this.z * v.y, this.z * v.x - this.x * v.z, this.x * v.y - this.y * v.x);
        }

        V unit() {
            return this.mul(1.0 / Math.sqrt(this.dot(this)));
        }
    }

    private static final class Hit {
        final Shape shape;
        final double t;

        Hit(Shape shape, double d) {
            this.shape = shape;
            this.t = d;
        }
    }

    private static class Shape {
        V center;
        V u;
        V v;
        V w;
        double a;
        double b;
        double c;
        int color;
        boolean round;
        boolean metal;

        Shape(V v, V v2, V v3, V v4, double d, double d2, double d3, int n, boolean bl, boolean bl2) {
            this.center = v;
            this.u = v2;
            this.v = v3;
            this.w = v4;
            this.a = d;
            this.b = d2;
            this.c = d3;
            this.color = n;
            this.round = bl;
            this.metal = bl2;
        }

        V local(V v) {
            return new V(v.dot(this.u), v.dot(this.v), v.dot(this.w));
        }

        double intersect(V v, V v2) {
            V v3 = this.local(v.sub(this.center));
            V v4 = this.local(v2);
            if (this.round) {
                double d = v3.x * v4.x / (this.a * this.a) + v3.y * v4.y / (this.b * this.b) + v3.z * v4.z / (this.c * this.c);
                double d2 = v4.x * v4.x / (this.a * this.a) + v4.y * v4.y / (this.b * this.b) + v4.z * v4.z / (this.c * this.c);
                double d3 = v3.x * v3.x / (this.a * this.a) + v3.y * v3.y / (this.b * this.b) + v3.z * v3.z / (this.c * this.c) - 1.0;
                double d4 = d * d - d2 * d3;
                if (d4 < 0.0) {
                    return 1000.0;
                }
                double d5 = (-d - Math.sqrt(d4)) / d2;
                return d5 > 0.005 ? d5 : 1000.0;
            }
            double d = 0.005;
            double d6 = 1000.0;
            double[] dArray = new double[]{v3.x, v3.y, v3.z};
            double[] dArray2 = new double[]{v4.x, v4.y, v4.z};
            double[] dArray3 = new double[]{this.a, this.b, this.c};
            for (int i = 0; i < 3; ++i) {
                double d7;
                double d8;
                if (!(Math.abs(dArray2[i]) < 1.0E-6 ? Math.abs(dArray[i]) > dArray3[i] : (d = Math.max(d, Math.min(d8 = (-dArray3[i] - dArray[i]) / dArray2[i], d7 = (dArray3[i] - dArray[i]) / dArray2[i]))) > (d6 = Math.min(d6, Math.max(d8, d7))))) continue;
                return 1000.0;
            }
            return d;
        }

        V normal(V v) {
            V v2 = this.local(v.sub(this.center));
            if (this.round) {
                return this.u.mul(v2.x / (this.a * this.a)).add(this.v.mul(v2.y / (this.b * this.b))).add(this.w.mul(v2.z / (this.c * this.c))).unit();
            }
            double d = Math.abs(v2.x / this.a);
            double d2 = Math.abs(v2.y / this.b);
            double d3 = Math.abs(v2.z / this.c);
            return d > d2 && d > d3 ? this.u.mul(Math.signum(v2.x)) : (d2 > d3 ? this.v.mul(Math.signum(v2.y)) : this.w.mul(Math.signum(v2.z)));
        }
    }

    private static final class Blade
    extends Shape {
        final V[] points;
        final int[][] faces = new int[][]{{0, 2, 3}, {0, 3, 4}, {0, 4, 5}, {0, 5, 2}, {1, 3, 2}, {1, 4, 3}, {1, 5, 4}, {1, 2, 5}};

        Blade(V v, V v2, double d, double d2, int n) {
            super(v, new V(1.0, 0.0, 0.0), new V(0.0, 1.0, 0.0), new V(0.0, 0.0, 1.0), 1.0, 1.0, 1.0, n, false, true);
            V v3 = v2.sub(v).unit();
            V v4 = v3.cross(new V(0.0, 0.0, 1.0)).unit();
            V v5 = v4.cross(v3).unit();
            V v6 = v.add(v2.sub(v).mul(0.16));
            this.points = new V[]{v, v2, v6.add(v4.mul(d)), v6.add(v5.mul(d2)), v6.sub(v4.mul(d)), v6.sub(v5.mul(d2))};
        }

        @Override
        double intersect(V v, V v2) {
            double d = 1000.0;
            for (int[] nArray : this.faces) {
                double d2;
                V v3;
                double d3;
                V v4;
                double d4;
                V v5;
                V v6;
                V v7 = this.points[nArray[0]];
                V v8 = this.points[nArray[1]].sub(v7);
                double d5 = v8.dot(v6 = v2.cross(v5 = this.points[nArray[2]].sub(v7)));
                if (Math.abs(d5) < 1.0E-6 || (d4 = (v4 = v.sub(v7)).dot(v6) / d5) < 0.0 || d4 > 1.0 || (d3 = v2.dot(v3 = v4.cross(v8)) / d5) < 0.0 || d4 + d3 > 1.0 || !((d2 = v5.dot(v3) / d5) > 0.005) || !(d2 < d)) continue;
                d = d2;
            }
            return d;
        }

        @Override
        V normal(V v) {
            double d = 1000.0;
            V v2 = new V(0.0, 1.0, 0.0);
            V v3 = this.points[0].add(this.points[1]).mul(0.5);
            for (int[] nArray : this.faces) {
                V v4 = this.points[nArray[0]];
                V v5 = this.points[nArray[1]].sub(v4).cross(this.points[nArray[2]].sub(v4)).unit();
                double d2 = Math.abs(v.sub(v4).dot(v5));
                if (!(d2 < d)) continue;
                d = d2;
                v2 = v5.dot(v4.sub(v3)) < 0.0 ? v5.mul(-1.0) : v5;
            }
            return v2;
        }
    }
}

