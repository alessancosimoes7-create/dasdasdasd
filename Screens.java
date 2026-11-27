package chaos;

import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;

/** Informações sobre os monitores (resoluções diferentes são suportadas). */
final class Screens {
    private Screens() {}

    static GraphicsDevice[] devices() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
    }

    static int count() {
        return Math.max(1, devices().length);
    }

    /** Área útil do monitor (sem a barra de tarefas). */
    static Rectangle usable(int index) {
        GraphicsDevice[] ds = devices();
        GraphicsConfiguration gc = ds[Math.floorMod(index, ds.length)].getDefaultConfiguration();
        Rectangle b = gc.getBounds();
        Insets in = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        return new Rectangle(b.x + in.left, b.y + in.top,
                b.width - in.left - in.right, b.height - in.top - in.bottom);
    }

    static Rectangle[] allUsable() {
        int n = count();
        Rectangle[] r = new Rectangle[n];
        for (int i = 0; i < n; i++) r[i] = usable(i);
        return r;
    }
}
