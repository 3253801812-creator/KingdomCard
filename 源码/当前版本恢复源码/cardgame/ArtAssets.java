/*
 * Decompiled with CFR 0.152.
 */
package cardgame;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

final class ArtAssets {
    private ArtAssets() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static BufferedImage load(String string) {
        Object object;
        try {
            object = ArtAssets.class.getResourceAsStream("/cardgame/art/" + string);
            try {
                if (object != null) {
                    BufferedImage bufferedImage = ImageIO.read((InputStream)object);
                    return bufferedImage;
                }
            }
            finally {
                if (object != null) {
                    ((InputStream)object).close();
                }
            }
        }
        catch (IOException iOException) {
            System.err.println("Unable to read bundled art: " + string);
        }
        object = new File("src/main/resources/cardgame/art/" + string);
        if (!((File)object).isFile()) return null;
        try {
            return ImageIO.read((File)object);
        }
        catch (IOException iOException) {
            System.err.println("Unable to read source art: " + string);
        }
        return null;
    }
}

