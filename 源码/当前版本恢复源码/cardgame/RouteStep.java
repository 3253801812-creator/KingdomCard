/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.RunMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class RouteStep {
    final int number;
    final List<RunMap.NodeType> options;
    final int selected;

    RouteStep(int n, List<RunMap.NodeType> list, int n2) {
        if (n < 1 || n > 12 || list.isEmpty() || list.size() > 2 || n2 < 0 || n2 >= list.size()) {
            throw new IllegalArgumentException("Invalid route step");
        }
        this.number = n;
        this.options = Collections.unmodifiableList(new ArrayList<RunMap.NodeType>(list));
        this.selected = n2;
    }

    String encode() {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (RunMap.NodeType nodeType : this.options) {
            arrayList.add(nodeType.name());
        }
        return this.number + ";" + this.selected + ";" + String.join((CharSequence)",", arrayList);
    }

    static RouteStep decode(String string) {
        try {
            String[] stringArray = string.split(";", -1);
            if (stringArray.length != 3) {
                return null;
            }
            ArrayList<RunMap.NodeType> arrayList = new ArrayList<RunMap.NodeType>();
            for (String string2 : stringArray[2].split(",", -1)) {
                arrayList.add(RunMap.NodeType.valueOf(string2));
            }
            return new RouteStep(Integer.parseInt(stringArray[0]), arrayList, Integer.parseInt(stringArray[1]));
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }
}

