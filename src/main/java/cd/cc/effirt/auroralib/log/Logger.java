package cd.cc.effirt.auroralib.log;

public interface Logger {
    void info(String s);

    void info(String s, Object... o);

    void warn(String s);

    void warn(String s, Object... o);

    void error(String s);

    void error(String s, Object... o);

    void debug(String s);

    void debug(String s, Object... o);
}
