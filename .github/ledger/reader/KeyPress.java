import android.app.UiAutomation;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;

/**
 * One remote key, down as long as a hand holds it: KeyPress <Android key code> <milliseconds>. "input keyevent" sends
 * down and up in the same instant, also with --longpress, so the app sees the release before it has drawn the press.
 * A held key repeats as Android repeats one: first after 400 ms, then every 50 ms, the first repeat marked as a long press.
 * The TV emulator refuses writes to its own keyboard (sendevent), so the events go in through UiAutomation.
 */
public class KeyPress {
    public static void main(String[] args) throws Exception {
        int key = Integer.parseInt(args[0]);
        long hold = Long.parseLong(args[1]);
        Class<?> c = Class.forName("com.android.uiautomator.core.UiAutomationShellWrapper");
        Object w = c.getDeclaredConstructor().newInstance();
        c.getMethod("connect").invoke(w);
        int repeats = 0;
        boolean ok;
        try {
            UiAutomation ui = (UiAutomation) c.getMethod("getUiAutomation").invoke(w);
            long t0 = SystemClock.uptimeMillis();
            ok = send(ui, t0, KeyEvent.ACTION_DOWN, key, 0);
            for (long at = 400; at < hold; at += 50) {
                SystemClock.sleep(Math.max(0, t0 + at - SystemClock.uptimeMillis()));
                ok &= send(ui, t0, KeyEvent.ACTION_DOWN, key, ++repeats);
            }
            SystemClock.sleep(Math.max(0, t0 + hold - SystemClock.uptimeMillis()));
            ok &= send(ui, t0, KeyEvent.ACTION_UP, key, 0);
            SystemClock.sleep(200);
        } finally {
            c.getMethod("disconnect").invoke(w);
        }
        System.out.println(ok ? "sent, " + repeats + " repeats" : "refused");
        System.exit(ok ? 0 : 1);
    }

    private static boolean send(UiAutomation ui, long down, int action, int key, int repeat) {
        return ui.injectInputEvent(new KeyEvent(down, SystemClock.uptimeMillis(), action, key, repeat, 0, -1, 0,
            repeat == 1 ? KeyEvent.FLAG_LONG_PRESS : 0, InputDevice.SOURCE_KEYBOARD), false);
    }
}
