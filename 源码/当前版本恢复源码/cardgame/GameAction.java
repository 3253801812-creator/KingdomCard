/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

final class GameAction {
    final Type type;
    final int index;

    private GameAction(Type type, int n) {
        this.type = type;
        this.index = n;
    }

    static GameAction playCard(int n) {
        return new GameAction(Type.PLAY_CARD, n);
    }

    static GameAction endTurn() {
        return new GameAction(Type.END_TURN, -1);
    }

    static GameAction useSkill() {
        return new GameAction(Type.USE_SKILL, -1);
    }

    static GameAction usePotion(int n) {
        return new GameAction(Type.USE_POTION, n);
    }

    static enum Type {
        PLAY_CARD,
        END_TURN,
        USE_SKILL,
        USE_POTION;

    }
}

