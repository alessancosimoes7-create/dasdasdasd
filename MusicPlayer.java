package chaos;

import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/** Toca o MP3 em loop infinito numa thread própria (JLayer). */
final class MusicPlayer {
    private volatile boolean running;
    private volatile Player current;

    void start() {
        File file = locate();
        if (file == null) {
            System.out.println("[Música] Arquivo \"" + Config.MUSIC_FILE_NAME + "\" não encontrado em "
                + Config.baseDir() + ". O programa continua sem música.");
            return;
        }
        running = true;
        Thread t = new Thread(() -> loop(file), "musica");
        t.setDaemon(true);
        t.start();
    }

    private File locate() {
        File[] candidates = {
            new File(Config.baseDir(), Config.MUSIC_FILE_NAME),
            new File(System.getProperty("user.dir"), Config.MUSIC_FILE_NAME)
        };
        for (File f : candidates) if (f.isFile()) return f;
        return null;
    }

    private void loop(File file) {
        int failures = 0;
        while (running) {
            try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
                Player p = new Player(in);
                current = p;
                if (!running) { p.close(); break; }
                p.play();      // bloqueia até o fim da faixa (ou até close())
                p.close();
                failures = 0;
            } catch (Throwable t) {
                if (!running) break;
                System.out.println("[Música] Erro ao tocar: " + t);
                if (++failures >= 3) {
                    System.out.println("[Música] Desistindo após 3 falhas seguidas.");
                    break;
                }
                try { Thread.sleep(1000); } catch (InterruptedException e) { break; }
            }
        }
    }

    /** Para imediatamente. Pode ser chamado de qualquer thread, várias vezes. */
    void stop() {
        running = false;
        Player p = current;
        if (p != null) {
            try { p.close(); } catch (Throwable ignored) { /* já fechado */ }
        }
    }
}
