package android.content.pm;
public class InstallSourceInfo {
    public String installer; public int source;
    public String getInstallingPackageName() { return installer; }
    public int getPackageSource() { return source; }
}
