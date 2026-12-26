package android.view.accessibility;
public class AccessibilityEvent {
    public String pkg, cls; public int type;
    public AccessibilityEvent(String pkg, int type, String cls) { this.pkg = pkg; this.type = type; this.cls = cls; }
    public java.util.List<CharSequence> text = new java.util.ArrayList<>();
    public java.util.List<CharSequence> getText() { return text; }
    public CharSequence desc; public AccessibilityNodeInfo source;
    public CharSequence getContentDescription() { return desc; }
    public AccessibilityNodeInfo getSource() { return source; }
    public CharSequence getPackageName() { return pkg; }
    public int getEventType() { return type; }
    public CharSequence getClassName() { return cls; }
}
