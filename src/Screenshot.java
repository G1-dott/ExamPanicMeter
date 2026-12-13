import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import javax.imageio.ImageIO;

/** Saves a picture of the main screen (used for the report). Run: java Screenshot */
public class Screenshot {
    static void layoutAll(Component c) {
        if (c instanceof Container) {
            c.doLayout();
            for (Component k : ((Container) c).getComponents()) layoutAll(k);
        }
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                PanicMeterPanel p = new PanicMeterPanel(LocalDate.now());
                p.loadSampleData();
                p.setSize(900, 620);
                layoutAll(p); layoutAll(p);
                BufferedImage img = new BufferedImage(900, 620, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = img.createGraphics();
                g.setColor(Color.WHITE); g.fillRect(0, 0, 900, 620);
                p.paint(g); g.dispose();
                ImageIO.write(img, "png", new File("screenshot_main.png"));
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }
}
