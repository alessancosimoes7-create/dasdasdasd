package chaos;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.KeyboardFocusManager;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Orquestra tudo: janelas, música, navegador e encerramento.
 * Um ÚNICO temporizador (~60 Hz) move as janelas.
 */
final class ChaosApp {
    private final List<BouncingWindow> windows = new ArrayList<>();

    private final MusicPlayer music = new MusicPlayer();
    private final AtomicBoolean closing = new AtomicBoolean();
    private final ExecutorService loader = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "carregar-imagens");
        t.setDaemon(true);
        return t;
    });

    private Timer timer;
    private Rectangle[] areas;
    private long lastNs;
    private int tickCount;
    private boolean prevCtrlC;

    /** Deve ser chamado na thread da interface (EDT). */
    void start() {
        // Garante que a música pare mesmo se o processo for morto (ex.: Ctrl+C no terminal).
        Runtime.getRuntime().addShutdownHook(new Thread(music::stop, "parar-musica"));

        areas = Screens.allUsable();
        installFocusedCtrlC();
        music.start();
        BrowserLauncher.openSearch(Config.SEARCH_TEXT);
        loadImagesInBackground();

        lastNs = System.nanoTime();
        timer = new Timer(Config.FRAME_DELAY_MS, e -> tick());
        timer.setCoalesce(true);
        timer.start();
    }

    // ---------------------------------------------------------------- carregamento

    private void loadImagesInBackground() {
        for (int i = 0; i < Config.WINDOW_COUNT; i++) {
            final int idx = i;
            loader.submit(() -> {
                try {
                    BufferedImage raw = ImageLoader.load("janela" + (idx + 1),
                        Config.WINDOW_IMAGE_URLS[idx], "Janela " + (idx + 1), false);
                    BufferedImage img = ImageLoader.scaleToMaxSide(raw, Config.WINDOW_MAX_SIDE);
                    SwingUtilities.invokeLater(() -> addWindow(idx, img));
                } catch (Throwable t) {
                    System.out.println("[Janela " + (idx + 1) + "] erro: " + t);
                }
            });
        }
    }

    private void addWindow(int idx, BufferedImage img) {
        if (closing.get()) return;
        int monitors = Screens.count();
        int monitor = idx % monitors;
        int slots = (Config.WINDOW_COUNT - monitor + monitors - 1) / monitors;   // janelas neste monitor
        int slot = idx / monitors;
        BouncingWindow w = new BouncingWindow(this, idx, monitor, img,
            areas[monitor % areas.length], slot, slots);
        windows.add(w);
        w.show();
    }

    // ---------------------------------------------------------------- loop principal

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastNs) / 1e9);
        lastNs = now;

        if (Config.GLOBAL_CTRL_C) {
            boolean cc = WinNative.ctrlCDown();
            if (cc && !prevCtrlC) { shutdown(); return; }
            prevCtrlC = cc;
        }

        PointerInfo pi = MouseInfo.getPointerInfo();
        Point mouse = pi == null ? null : pi.getLocation();
        boolean left = WinNative.leftMouseDown();

        if (tickCount++ % 120 == 0) areas = Screens.allUsable();   // reage a troca de monitor/resolução

        for (BouncingWindow w : windows) {
            w.tick(dt, mouse, left, areas[w.monitor() % areas.length]);
        }
    }

    // ---------------------------------------------------------------- encerramento

    private void installFocusedCtrlC() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_C && e.isControlDown()) {
                shutdown();
            }
            return false;   // não consome a tecla
        });
    }

    void onWindowClosed(BouncingWindow w) {
        if (Config.X_BUTTON_CLOSES) shutdown();
        // caso contrário o X é ignorado: use Ctrl+C ou o Gerenciador de Tarefas (javaw.exe / java.exe)
    }

    /** Para tudo e encerra o processo Java. Seguro chamar várias vezes. */
    void shutdown() {
        if (!closing.compareAndSet(false, true)) return;
        if (timer != null) timer.stop();
        music.stop();
        loader.shutdownNow();
        for (BouncingWindow w : windows) w.dispose();
        System.exit(0);
    }
}
