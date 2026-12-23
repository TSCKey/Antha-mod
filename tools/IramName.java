import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * Draws the name of Iram in Arabic and Latin letters. Run it from the project folder with the names or files of two fonts:
 *   java tools/IramName.java Amiri-Regular.ttf Cinzel-Regular.ttf
 * The word is the 256 pixels to the left, and every letter of IRAM has 64 pixels beside it. See PlaceName for where they go.
 */
public class IramName {
    private static final Color VIOLET = new Color(0xE2DAF6);
    private static final Color GOLD = new Color(0xFCE2AE);

    public static void main(String[] args) throws Exception {
        BufferedImage image = new BufferedImage(512, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Shape word = outline("\u0625\u0631\u0645", font(args[0]));
        Rectangle2D size = word.getBounds2D();
        double scale = Math.min(230 / size.getWidth(), 232 / size.getHeight());
        draw(g, word, scale, 128 - size.getCenterX() * scale, 128 - size.getCenterY() * scale, 12, 244);

        Font latin = font(args[1]);
        double tall = outline("I", latin).getBounds2D().getHeight();
        for (int i = 0; i < 4; i++) {
            Shape letter = outline("IRAM".substring(i, i + 1), latin);
            Rectangle2D box = letter.getBounds2D();
            double middle = 256 + i * 64 + 32;
            draw(g, letter, 42 / tall, middle - box.getCenterX() * 42 / tall, 53, 256, 512);
        }
        ImageIO.write(image, "png", new File("common/src/main/resources/assets/antha/textures/gui/iram.png"));
    }

    private static Font font(String nameOrFile) throws Exception {
        return Files.exists(Path.of(nameOrFile)) ? Font.createFont(Font.TRUETYPE_FONT, new File(nameOrFile)).deriveFont(500F) : new Font(nameOrFile, Font.PLAIN, 500);
    }

    /** One shape, without the lines where strokes cross. */
    private static Shape outline(String text, Font font) {
        Path2D path = new Path2D.Double(Path2D.WIND_NON_ZERO);
        path.append(new TextLayout(text, font, new FontRenderContext(null, true, true)).getOutline(null), false);
        return new Area(path);
    }

    private static void draw(Graphics2D g, Shape shape, double scale, double x, double y, float from, float to) {
        AffineTransform place = new AffineTransform();
        place.translate(x, y);
        place.scale(scale, scale);
        Shape placed = place.createTransformedShape(shape);
        g.setColor(new Color(10, 6, 20, 90));
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(placed);
        g.setPaint(new GradientPaint(from, 0, VIOLET, to, 0, GOLD));
        g.fill(placed);
    }
}
