package cardgame;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
final class PixelBattleArt {
 private static final Map<String,BufferedImage> IMAGES=new HashMap<>();
 private static String heroId(String n){switch(n){case "富商":return "magnate";case "骑士":return "knight";case "乞丐":return "beggar";case "领头羊":return "bellwether";case "大祭司":return "high-priest";default:return "knight";}}
 static BufferedImage portrait(String name,boolean hero){String key="portraits/"+(hero?heroId(name):BattlePortraitArt.enemyAsset(name));if(!IMAGES.containsKey(key))IMAGES.put(key,ArtAssets.load(key+".png"));return IMAGES.get(key);}
 static void paint(Object panel,Graphics2D g){ /* Combat uses the existing shoulder-up HUD portraits. */ }
}
