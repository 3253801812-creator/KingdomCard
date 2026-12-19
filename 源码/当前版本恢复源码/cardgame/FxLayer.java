/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.CardView;
import cardgame.FlyCardFx;
import cardgame.Fx;
import cardgame.PassivePulseFx;
import cardgame.PileTransferFx;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

final class FxLayer {
    private final List<Fx> list = new ArrayList<Fx>();
    private final List<Fx> newborn = new ArrayList<Fx>();

    FxLayer() {
    }

    void add(Fx fx) {
        this.newborn.add(fx);
    }

    void addPassive(PassivePulseFx passivePulseFx) {
        this.list.removeIf(fx -> fx instanceof PassivePulseFx && ((PassivePulseFx)fx).skill.equals(passivePulseFx.skill));
        this.newborn.removeIf(fx -> fx instanceof PassivePulseFx && ((PassivePulseFx)fx).skill.equals(passivePulseFx.skill));
        this.add(passivePulseFx);
    }

    boolean hasBlockingFx() {
        for (Fx fx : this.list) {
            if (fx instanceof PassivePulseFx) continue;
            return true;
        }
        for (Fx fx : this.newborn) {
            if (fx instanceof PassivePulseFx) continue;
            return true;
        }
        return false;
    }

    void clear() {
        for (Fx fx : this.list) {
            if (!(fx instanceof PileTransferFx)) continue;
            ((PileTransferFx)fx).finish();
        }
        for (Fx fx : this.newborn) {
            if (!(fx instanceof PileTransferFx)) continue;
            ((PileTransferFx)fx).finish();
        }
        this.list.clear();
        this.newborn.clear();
    }

    void cancelTransfer(CardView cardView) {
        for (List list : Arrays.asList(this.list, this.newborn)) {
            Iterator iterator = list.iterator();
            while (iterator.hasNext()) {
                Fx fx = (Fx)iterator.next();
                if (!(fx instanceof PileTransferFx) || ((PileTransferFx)fx).view != cardView) continue;
                ((PileTransferFx)fx).finish();
                iterator.remove();
            }
        }
    }

    boolean isEmpty() {
        return this.list.isEmpty() && this.newborn.isEmpty();
    }

    int size() {
        return this.list.size() + this.newborn.size();
    }

    boolean tick(double d) {
        if (!this.newborn.isEmpty()) {
            this.list.addAll(this.newborn);
            this.newborn.clear();
        }
        boolean bl = false;
        for (int i = this.list.size() - 1; i >= 0; --i) {
            if (this.list.get(i).tick(d)) {
                bl = true;
                continue;
            }
            this.list.remove(i);
        }
        return bl;
    }

    void paint(Graphics2D graphics2D) {
        for (int i = 0; i < this.list.size(); ++i) {
            this.list.get(i).paint(graphics2D);
        }
    }

    String kinds() {
        int n;
        StringBuilder stringBuilder = new StringBuilder();
        for (n = 0; n < this.list.size(); ++n) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(',');
            }
            stringBuilder.append(this.list.get(n).getClass().getSimpleName());
        }
        for (n = 0; n < this.newborn.size(); ++n) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(',');
            }
            stringBuilder.append(this.newborn.get(n).getClass().getSimpleName());
        }
        return stringBuilder.toString();
    }

    int[] firstFlyCenter() {
        if (!this.newborn.isEmpty()) {
            this.list.addAll(this.newborn);
            this.newborn.clear();
        }
        for (int i = 0; i < this.list.size(); ++i) {
            if (!(this.list.get(i) instanceof FlyCardFx)) continue;
            return ((FlyCardFx)this.list.get(i)).centerForTest();
        }
        return null;
    }
}

