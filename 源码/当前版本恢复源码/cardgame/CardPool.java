/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Card;
import cardgame.WeightedCard;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

final class CardPool {
    private final List<WeightedCard> entries;
    private final int bucketSize;
    private final int maxRun;
    private final Random rnd;
    private final Deque<Card> bucket = new ArrayDeque<Card>();
    private int refillCount = 0;
    private Card tailCard = null;
    private int tailRun = 0;

    CardPool(List<WeightedCard> list, int n, int n2, Random random) {
        this.entries = new ArrayList<WeightedCard>(list);
        this.bucketSize = n;
        this.maxRun = n2;
        this.rnd = random;
        this.refill();
    }

    Card draw() {
        if (this.bucket.isEmpty()) {
            this.refill();
        }
        return this.bucket.pollFirst();
    }

    int refillCount() {
        return this.refillCount;
    }

    private void refill() {
        int n;
        int n2;
        int n3;
        int n4;
        int n5 = this.entries.size();
        int n6 = 0;
        for (int i = 0; i < n5; ++i) {
            n6 += this.entries.get((int)i).weight;
        }
        double d = (double)this.bucketSize / (double)n6;
        int[] nArray = new int[n5];
        double[] dArray = new double[n5];
        int n7 = 0;
        for (n4 = 0; n4 < n5; ++n4) {
            double d2 = (double)this.entries.get((int)n4).weight * d;
            nArray[n4] = (int)Math.floor(d2);
            dArray[n4] = d2 - (double)nArray[n4];
            n7 += nArray[n4];
        }
        while (n7 < this.bucketSize) {
            n4 = 0;
            for (int i = 1; i < n5; ++i) {
                if (!(dArray[i] > dArray[n4])) continue;
                n4 = i;
            }
            int n8 = n4;
            nArray[n8] = nArray[n8] + 1;
            int n9 = n4;
            dArray[n9] = dArray[n9] - 1.0;
            ++n7;
        }
        ArrayList<Card> arrayList = new ArrayList<Card>(this.bucketSize);
        Card card = this.tailCard;
        int n10 = this.tailRun;
        for (n3 = 0; n3 < this.bucketSize; ++n3) {
            int n11;
            n2 = -1;
            n = -1;
            for (n11 = 0; n11 < n5; ++n11) {
                boolean bl;
                if (nArray[n11] <= 0) continue;
                boolean bl2 = bl = card != null && this.entries.get((int)n11).card.name.equals(card.name);
                if (bl && n10 >= this.maxRun || nArray[n11] <= n) continue;
                n = nArray[n11];
                n2 = n11;
            }
            if (n2 < 0) {
                n = -1;
                for (n11 = 0; n11 < n5; ++n11) {
                    if (nArray[n11] <= n) continue;
                    n = nArray[n11];
                    n2 = n11;
                }
            }
            Card card2 = this.entries.get((int)n2).card;
            int n12 = n2;
            nArray[n12] = nArray[n12] - 1;
            n10 = card != null && card2.name.equals(card.name) ? ++n10 : 1;
            card = card2;
            arrayList.add(card2);
        }
        this.bucket.clear();
        for (n3 = 0; n3 < arrayList.size(); ++n3) {
            this.bucket.addLast((Card)arrayList.get(n3));
        }
        Card card3 = (Card)arrayList.get(arrayList.size() - 1);
        n2 = 1;
        for (n = arrayList.size() - 2; n >= 0 && ((Card)arrayList.get((int)n)).name.equals(card3.name); --n) {
            ++n2;
        }
        this.tailCard = card3;
        this.tailRun = n2;
        ++this.refillCount;
    }
}

