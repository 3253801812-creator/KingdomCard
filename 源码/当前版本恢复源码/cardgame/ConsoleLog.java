/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import cardgame.Log;
import java.io.PrintStream;

final class ConsoleLog
implements Log {
    private final PrintStream out;

    ConsoleLog(PrintStream printStream) {
        this.out = printStream;
    }

    @Override
    public void info(String string) {
        this.out.println(string);
    }
}

