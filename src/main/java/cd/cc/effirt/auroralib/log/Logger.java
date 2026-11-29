package cd.cc.effirt.auroralib.log;

public interface Logger {
    void info(String message);

    void info(String format, Object... args);

    void warn(String message);

    void warn(String format, Object... args);

    void error(String message);

    void error(String format, Object... args);

    void debug(String message);

    void debug(String format, Object... args);
}
