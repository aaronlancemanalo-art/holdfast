package android.os;
public class ServiceManager {
    static class B implements IBinder { }
    public static IBinder getService(String n) { return "package".equals(n) ? new B() : null; }
}
