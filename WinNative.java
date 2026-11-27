package chaos;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;

import java.awt.Window;

/** Pequenas chamadas nativas do Windows via JNA. Se algo falhar, o programa segue sem elas. */
final class WinNative {
    private WinNative() {}

    private static final boolean WINDOWS =
        System.getProperty("os.name", "").toLowerCase().contains("win");
    private static boolean keysOk = true;

    private static final int GWL_EXSTYLE = -20;
    private static final int WS_EX_TRANSPARENT = 0x00000020;
    private static final int WS_EX_TOOLWINDOW = 0x00000080;
    private static final int WS_EX_LAYERED = 0x00080000;
    private static final int WS_EX_NOACTIVATE = 0x08000000;

    private static final int VK_LBUTTON = 0x01;
    private static final int VK_CONTROL = 0x11;
    private static final int VK_C = 0x43;

    /** Torna a janela "transparente" para cliques (o mouse passa por ela) e fora da barra de tarefas. */
    static boolean makeClickThrough(Window w) {
        if (!WINDOWS) return false;
        try {
            HWND hwnd = new HWND(Native.getComponentPointer(w));
            User32 u = User32.INSTANCE;
            int ex = u.GetWindowLong(hwnd, GWL_EXSTYLE);
            u.SetWindowLong(hwnd, GWL_EXSTYLE,
                ex | WS_EX_LAYERED | WS_EX_TRANSPARENT | WS_EX_TOOLWINDOW | WS_EX_NOACTIVATE);
            return (u.GetWindowLong(hwnd, GWL_EXSTYLE) & WS_EX_TRANSPARENT) != 0;
        } catch (Throwable t) {
            System.out.println("[Nativo] Não foi possível criar a camada click-through: " + t);
            return false;
        }
    }

    private static boolean keyDown(int vk) {
        if (!WINDOWS || !keysOk) return false;
        try {
            return (User32.INSTANCE.GetAsyncKeyState(vk) & 0x8000) != 0;
        } catch (Throwable t) {
            keysOk = false;
            System.out.println("[Nativo] Leitura global de teclas indisponível: " + t);
            return false;
        }
    }

    static boolean leftMouseDown() { return keyDown(VK_LBUTTON); }

    /** Só LÊ o estado das teclas; não bloqueia nem consome o Ctrl+C dos outros programas. */
    static boolean ctrlCDown() { return keyDown(VK_CONTROL) && keyDown(VK_C); }
}
