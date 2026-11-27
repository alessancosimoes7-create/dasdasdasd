package chaos;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Abre o navegador PADRÃO do Windows na pesquisa do Google (sem navegador próprio). */
final class BrowserLauncher {
    private BrowserLauncher() {}

    static void openSearch(String text) {
        Thread t = new Thread(() -> {
            String url = "https://www.google.com/search?q=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(URI.create(url));
                    return;
                }
            } catch (Exception e) {
                System.out.println("[Navegador] Desktop.browse falhou: " + e);
            }
            try {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } catch (IOException e) {
                System.out.println("[Navegador] Não foi possível abrir o navegador: " + e);
            }
        }, "abrir-navegador");
        t.setDaemon(true);
        t.start();
    }
}
