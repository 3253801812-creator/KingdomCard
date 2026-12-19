/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.FancyButton;
import cardgame.Sound;

final class SoundButton {
    private final FancyButton button = new FancyButton(SoundButton.label(), Sound.enabled() ? FancyButton.Kind.GHOST : FancyButton.Kind.DANGER);

    SoundButton() {
        this.button.setClickSound(false);
        this.button.onClick(new Runnable(){

            @Override
            public void run() {
                boolean bl = Sound.toggle();
                if (bl) {
                    Sound.blip();
                }
                SoundButton.this.refresh();
            }
        });
    }

    FancyButton component() {
        return this.button;
    }

    void refresh() {
        boolean bl = Sound.enabled();
        this.button.setLabel(SoundButton.label());
        this.button.setKind(bl ? FancyButton.Kind.GHOST : FancyButton.Kind.DANGER);
        this.button.fitPreferredSize();
    }

    private static String label() {
        return Sound.enabled() ? "\u97f3\u6548\uff1a\u5f00" : "\u97f3\u6548\uff1a\u5173";
    }
}

