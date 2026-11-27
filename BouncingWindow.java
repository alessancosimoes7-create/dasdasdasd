package chaos;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Uma janela real do Windows (JFrame) que quica pela tela como o logo do DVD. */
final class BouncingWindow {
    private final JFrame frame;
    private final int monitor;
    private double x, y, vx, vy;

    BouncingWindow(ChaosApp app, int index, int monitor, BufferedImage image,
                   Rectangle area, int slot, int slots) {
        this.monitor = monitor;
        frame = new JFrame("Janela " + (index + 1));
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.setAlwaysOnTop(true);                     // sempre por cima de tudo
        frame.setIconImage(image);                      // o ícone na barra de tarefas é a própria imagem
        frame.setContentPane(new ImagePanel(image));
        frame.pack();                                   // tamanho adequado à imagem
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { app.onWindowClosed(BouncingWindow.this); }
        });
        placeInitial(area, slot, slots);
        initVelocity(index, area);
    }

    int monitor() { return monitor; }

    void show() { frame.setVisible(true); }

    void dispose() { frame.dispose(); }

    /** Distribui as janelas em grade para não começarem sobrepostas. */
    private void placeInitial(Rectangle area, int slot, int slots) {
        int cols = (int) Math.ceil(Math.sqrt(slots));
        int rows = (int) Math.ceil(slots / (double) cols);
        double cw = area.width / (double) cols, ch = area.height / (double) rows;
        int w = frame.getWidth(), h = frame.getHeight();
        x = area.x + (slot % cols) * cw + Math.max(0, (cw - w) / 2);
        y = area.y + (slot / cols) * ch + Math.max(0, (ch - h) / 2);
        x = Math.max(area.x, Math.min(x, area.x + area.width - w));
        y = Math.max(area.y, Math.min(y, area.y + area.height - h));
        frame.setLocation((int) Math.round(x), (int) Math.round(y));
    }

    /** Velocidade e direção próprias; a velocidade escala com a largura do monitor. */
    private void initVelocity(int index, Rectangle area) {
        Random r = new Random(System.nanoTime() + index * 7919L);
        double scale = Math.max(0.6, Math.min(2.0, area.width / 1920.0));
        double spread = (index + r.nextDouble()) / Config.WINDOW_COUNT;   // cada janela numa faixa diferente
        double speed = (Config.MIN_SPEED + (Config.MAX_SPEED - Config.MIN_SPEED) * spread) * scale;
        double angle = Math.toRadians(20 + r.nextDouble() * 50);
        vx = Math.cos(angle) * speed * (r.nextBoolean() ? 1 : -1);
        vy = Math.sin(angle) * speed * (r.nextBoolean() ? 1 : -1);
    }

    /** Avança a animação. dt em segundos. Chamado pela thread da interface. */
    void tick(double dt, Point mouse, boolean leftDown, Rectangle area) {
        if (!frame.isVisible()) return;

        int state = frame.getExtendedState();
        if ((state & (Frame.ICONIFIED | Frame.MAXIMIZED_BOTH)) != 0) return;   // minimizada/maximizada: não mexe

        Rectangle fb = frame.getBounds();
        if (leftDown && mouse != null && fb.contains(mouse)) {   // usuário arrastando: deixa ele mandar
            x = fb.x;
            y = fb.y;
            return;
        }

        x += vx * dt;
        y += vy * dt;

        double minX = area.x, maxX = Math.max(minX, area.x + area.width - fb.width);
        double minY = area.y, maxY = Math.max(minY, area.y + area.height - fb.height);

        if (x <= minX) { x = minX; vx = Math.abs(vx); }
        else if (x >= maxX) { x = maxX; vx = -Math.abs(vx); }
        if (y <= minY) { y = minY; vy = Math.abs(vy); }
        else if (y >= maxY) { y = maxY; vy = -Math.abs(vy); }

        int nx = (int) Math.round(x), ny = (int) Math.round(y);
        if (nx != fb.x || ny != fb.y) frame.setLocation(nx, ny);
    }

    /** Painel que desenha a imagem centralizada, mantendo a proporção. */
    private static final class ImagePanel extends JPanel {
        private final BufferedImage img;

        ImagePanel(BufferedImage img) {
            this.img = img;
            setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));
            setBackground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int pw = getWidth(), ph = getHeight();
            double s = Math.min((double) pw / img.getWidth(), (double) ph / img.getHeight());
            int w = (int) Math.round(img.getWidth() * s), h = (int) Math.round(img.getHeight() * s);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, (pw - w) / 2, (ph - h) / 2, w, h, null);
            g2.dispose();
        }
    }
}
