package dev.effirt.auroralib.log;

public interface LogInterface {
    Logger getLogger(String handle);
    Logger getLogger(Class<?> clazz);
    void setColor(boolean b);
    void setInfo(boolean b);
    void setWarn(boolean b);
    void setError(boolean b);
    void setDebug(boolean b);
    boolean isEnableColor();
    boolean isEnableInfo();
    boolean isEnableWarn();
    boolean isEnableError();
    boolean isEnableDebug();
}
