package android.content.pm;
import java.util.*;
/** Shaped like the real one: the object behind it is of a private class. */
public interface IPackageManager {
    Set<String> kept = new HashSet<>();
    boolean setBlockUninstallForUser(String pkg, boolean block, int user);
    boolean getBlockUninstallForUser(String pkg, int user);
    abstract class Stub implements IPackageManager {
        private static class Proxy implements IPackageManager {
            public boolean setBlockUninstallForUser(String p, boolean b, int u) { if (b) kept.add(p + u); else kept.remove(p + u); return true; }
            public boolean getBlockUninstallForUser(String p, int u) { return kept.contains(p + u); }
        }
        public static IPackageManager asInterface(android.os.IBinder b) { return b == null ? null : new Proxy(); }
    }
}
