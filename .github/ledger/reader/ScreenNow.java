import android.app.UiAutomation;
import android.graphics.Rect;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Prints what is on the screen now, in the form of "uiautomator dump". That command first waits until nothing
 * moves, and by then the player's controls and messages are gone, or it gives up on a countdown.
 * Runs with app_process as the shell user, on the emulator's own uiautomator.jar.
 */
public class ScreenNow {
    public static void main(String[] args) throws Exception {
        Class<?> c = Class.forName("com.android.uiautomator.core.UiAutomationShellWrapper");
        Object w = c.getDeclaredConstructor().newInstance();
        c.getMethod("connect").invoke(w);
        int code = 1;
        try {
            c.getMethod("setCompressedLayoutHierarchy", boolean.class).invoke(w, false);
            UiAutomation ui = (UiAutomation) c.getMethod("getUiAutomation").invoke(w);
            AccessibilityNodeInfo root = null;
            for (int i = 0; i < 20 && root == null; i++) {
                root = ui.getRootInActiveWindow();
                if (root == null) Thread.sleep(100);
            }
            StringBuilder out = new StringBuilder();
            if (root != null) { walk(root, out); code = 0; }
            System.out.println(out);
        } finally {
            c.getMethod("disconnect").invoke(w);
        }
        System.exit(code);
    }

    private static void walk(AccessibilityNodeInfo n, StringBuilder out) {
        if (!n.isVisibleToUser()) return;
        Rect b = new Rect();
        n.getBoundsInScreen(b);
        out.append("<node text=\"").append(esc(n.getText())).append("\" class=\"").append(esc(n.getClassName()))
            .append("\" content-desc=\"").append(esc(n.getContentDescription())).append("\" focused=\"").append(n.isFocused())
            .append("\" bounds=\"").append(b.toShortString()).append("\" />");
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo child = n.getChild(i);
            if (child != null) walk(child, out);
        }
    }

    private static String esc(CharSequence s) {
        if (s == null) return "";
        return s.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("\n", "&#10;");
    }
}
