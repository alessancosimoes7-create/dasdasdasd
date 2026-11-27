package chaos;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;

/** Carrega imagens (use SEMPRE fora da thread da interface). Nunca retorna null. */
final class ImageLoader {
    private ImageLoader() {}

    private static final String UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36";

    /**
     * Ordem: arquivo local em "imagens/{localName}.(png|jpg|jpeg|gif)" ao lado do JAR,
     * depois download da URL, depois imagem substituta.
     */
    static BufferedImage load(String localName, String url, String label, boolean transparentPlaceholder) {
        BufferedImage img = loadLocal(localName);
        if (img == null) img = download(url);
        if (img == null) img = placeholder(label, transparentPlaceholder);
        return toArgb(img);
    }

    private static BufferedImage loadLocal(String name) {
        File dir = new File(Config.baseDir(), "imagens");
        for (String ext : new String[] {"png", "jpg", "jpeg", "gif"}) {
            File f = new File(dir, name + "." + ext);
            if (f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) return img;
                } catch (Exception e) {
                    System.out.println("[Imagens] Erro lendo " + f + ": " + e);
                }
            }
        }
        return null;
    }

    private static BufferedImage download(String url) {
        try {
            HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(12000);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept", "image/png,image/jpeg,image/*;q=0.8");
            try (InputStream in = c.getInputStream()) {
                BufferedImage img = ImageIO.read(in);
                if (img == null) System.out.println("[Imagens] Formato não suportado: " + url);
                return img;
            }
        } catch (Exception e) {
            System.out.println("[Imagens] Falha ao baixar " + url + " -> " + e);
            return null;
        }
    }

    private static BufferedImage placeholder(String text, boolean transparent) {
        int size = 240;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (!transparent) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x5B2A86), size, size, new Color(0xF2A900)));
            g.fillRoundRect(0, 0, size, size, 40, 40);
        }
        g.setFont(new Font("SansSerif", Font.BOLD, transparent ? 150 : 40));
        g.setColor(transparent ? new Color(0xF2B705) : Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (size - fm.stringWidth(text)) / 2, (size + fm.getAscent() - fm.getDescent()) / 2);
        g.dispose();
        return img;
    }

    /** Reduz/ajusta para que o maior lado seja ~targetMax (amplia no máximo 2x). */
    static BufferedImage scaleToMaxSide(BufferedImage src, int targetMax) {
        int w = src.getWidth(), h = src.getHeight();
        double f = Math.min((double) targetMax / Math.max(w, h), 2.0);
        return resize(src, Math.max(1, (int) Math.round(w * f)), Math.max(1, (int) Math.round(h * f)));
    }

    private static BufferedImage resize(BufferedImage src, int tw, int th) {
        BufferedImage cur = toArgb(src);
        int w = cur.getWidth(), h = cur.getHeight();
        while (w / 2 >= tw && h / 2 >= th) {   // reduz pela metade: melhor qualidade
            w /= 2;
            h /= 2;
            cur = draw(cur, w, h);
        }
        if (w != tw || h != th) cur = draw(cur, tw, th);
        return cur;
    }

    private static BufferedImage toArgb(BufferedImage src) {
        return src.getType() == BufferedImage.TYPE_INT_ARGB ? src : draw(src, src.getWidth(), src.getHeight());
    }

    private static BufferedImage draw(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
