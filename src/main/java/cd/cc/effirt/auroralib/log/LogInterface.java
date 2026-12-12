package cd.cc.effirt.auroralib.log;

public interface LogInterface {
    Logger getLogger(String handle);
    Logger getLogger(Class<?> clazz);
    void setLogColor(boolean b);
    void setLogInfo(boolean b);
    void setLogWarn(boolean b);
    void setLogError(boolean b);
    void setLogDebug(boolean b);
    boolean isLogColor();
    boolean isLogInfo();
    boolean isLogWarn();
    boolean isLogError();
    boolean isLogDebug();
}
