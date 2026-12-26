package android.content.pm;
import java.util.*;
public class PackageInstaller {
    public List<SessionInfo> sessions = new ArrayList<>();
    public List<SessionInfo> getAllSessions() { return sessions; }
    public static class SessionInfo {
        public String installer, app;
        public SessionInfo(String installer, String app) { this.installer = installer; this.app = app; }
        public String getInstallerPackageName() { return installer; }
        public String getAppPackageName() { return app; }
    }
}
