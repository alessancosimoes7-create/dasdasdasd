package chaos;

import java.io.File;

/** Constantes e utilitários globais. Ajuste aqui o comportamento do programa. */
final class Config {
    private Config() {}

    static final int WINDOW_COUNT = 6;

    static final String[] WINDOW_IMAGE_URLS = {
        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRePZwznOs6wE1oUYJ2WFjMdgbmGYWO5WTKlqZp4AJcsVz-ceLXFmMJJg2W&s=10",
        "https://i.pinimg.com/236x/9f/f8/d4/9ff8d492b22b11ebe2751257f1e3f7cb.jpg",
        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQylviA73Ck2-geFMAmT5__eEwS-l6ayvu5g5gFusdX-g&s=10",
        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTk08kHAZnEOIr_sXmQ5Gchv8DCDhZcOS1nz1hoExUobw&s=10",
        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ8WiAu5_-8B_XvCEbmlGLLRMYFKMRMoh1t9qmq45x-omRfMFZCw2qLOwoA&s=10",
        "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTNUJ5Y9Fssz_4TokmuG10VFbjmQIHHmSFhC-GBwe3gS9soy-L6gvvOKsU&s=10"
    };

    static final String SEARCH_TEXT = "Eu amo mundo do torajo";
    static final String MUSIC_FILE_NAME = "Musiquinha de fundo.mp3";

    /** Intervalo do temporizador único (16 ms ≈ 60 quadros/s). */
    static final int FRAME_DELAY_MS = 16;

    /** Maior lado (px) das imagens das janelas. */
    static final int WINDOW_MAX_SIDE = 320;
    /** Velocidades (px/s numa tela de 1920 px de largura; escala automática em outras resoluções). */
    static final double MIN_SPEED = 110, MAX_SPEED = 280;

    /** false: o botão X não faz nada (só Ctrl+C ou Gerenciador de Tarefas encerram). true: o X encerra tudo. */
    static final boolean X_BUTTON_CLOSES = false;
    /** true: Ctrl+C encerra o programa mesmo com outro aplicativo em foco (sem bloquear o Ctrl+C dos outros apps). */
    static final boolean GLOBAL_CTRL_C = true;

    /** Pasta onde está o JAR (ou a pasta de classes, se rodar pela IDE). */
    static File baseDir() {
        try {
            File f = new File(Config.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File dir = f.isFile() ? f.getParentFile() : f;
            if (dir != null) return dir;
        } catch (Exception ignored) {
            // cai no fallback abaixo
        }
        return new File(System.getProperty("user.dir"));
    }
}
