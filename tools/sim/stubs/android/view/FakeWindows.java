package android.view;
import java.util.*;
/** Records what is laid over the screen. */
public class FakeWindows implements WindowManager {
    public List<View> up = new ArrayList<>();
    public void addView(View v, ViewGroup.LayoutParams p) { up.add(v); }
    public void removeViewImmediate(View v) { up.remove(v); }
}
