package cd.cc.effirt.auroralib.log;

public interface LogInterface {
    Logger getLogger(String handle);
    Logger getLogger(Class<?> clazz);
    void setLogFormat(String s);
    void setLogFormatInfo(String s);
    void setLogFormatWarn(String s);
    void setLogFormatError(String s);
    void setLogFormatDebug(String s);
    void setLogColor(boolean b);
    void setLogInfo(boolean b);
    void setLogWarn(boolean b);
    void setLogError(boolean b);
    void setLogDebug(boolean b);
}
