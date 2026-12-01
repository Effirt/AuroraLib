package cd.cc.effirt.auroralib.log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

public class Log {
    private static final String LOG_FORMAT_INFO = System.getProperty("Log.format.info", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset}  ${colorRgb:100,149,237}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");
    private static final String LOG_FORMAT_WARN = System.getProperty("Log.format.warn", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset}  ${color:yellow}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");
    private static final String LOG_FORMAT_ERROR = System.getProperty("Log.format.error", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset} ${color:red}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");
    private static final String LOG_FORMAT_DEBUG = System.getProperty("Log.format.debug", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset} ${colorRgb:181,181,239}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");

    private static final boolean LOG_COLOR = Boolean.parseBoolean(System.getProperty("Log.color", "true"));
    private static final boolean LOG_INFO = Boolean.parseBoolean(System.getProperty("Log.info", "true"));
    private static final boolean LOG_WARN = Boolean.parseBoolean(System.getProperty("Log.warn", "true"));
    private static final boolean LOG_ERROR = Boolean.parseBoolean(System.getProperty("Log.error", "true"));
    private static final boolean LOG_DEBUG = Boolean.parseBoolean(System.getProperty("Log.debug", "false"));

    private static void log(LogLevelEnum level, String handle, String message, Throwable t) {
        String throwableStack = renderThrowable(t);
        String format = switch (level) {
            case INFO -> LOG_FORMAT_INFO;
            case WARN -> LOG_FORMAT_WARN;
            case ERROR -> LOG_FORMAT_ERROR;
            case DEBUG -> LOG_FORMAT_DEBUG;
        };

        Map<String, String> vars = TemplateParse.buildVars(level.name(), handle, message);
        String logLine = TemplateParse.render(format, vars, LOG_COLOR);

        String finalLine = throwableStack.isEmpty()
                ? logLine
                : logLine + System.lineSeparator() + throwableStack;

        IO.println(finalLine);
    }


    private static void logArgs(LogLevelEnum level, String handle, String format, Object... args) {
        int argCount = (args == null) ? 0 : args.length;
        Throwable throwable = null;
        if (argCount > 0 && args[argCount - 1] instanceof Throwable) {
            throwable = (Throwable) args[--argCount];
        }
        log(level, handle, Fmt.fmt(format, args, argCount), throwable);
    }

    private static String renderThrowable(Throwable throwable) {
        if (throwable == null) return "";

        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    public static Logger getLogger(String handle) {
        String finalHandle = (handle.isBlank()) ? "" : handle;
        return new Logger() {
            @Override
            public void info(String message) {
                if (LOG_INFO) log(LogLevelEnum.INFO, finalHandle, message, null);
            }

            @Override
            public void info(String format, Object... args) {
                if (LOG_INFO) logArgs(LogLevelEnum.INFO, finalHandle, format, args);
            }

            @Override
            public void warn(String message) {
                if (LOG_WARN) log(LogLevelEnum.WARN, finalHandle, message, null);
            }

            @Override
            public void warn(String format, Object... args) {
                if (LOG_WARN) logArgs(LogLevelEnum.WARN, finalHandle, format, args);
            }

            @Override
            public void error(String message) {
                if (LOG_ERROR) log(LogLevelEnum.ERROR, finalHandle, message, null);
            }

            @Override
            public void error(String format, Object... args) {
                if (LOG_ERROR) logArgs(LogLevelEnum.ERROR, finalHandle, format, args);
            }

            @Override
            public void debug(String message) {
                if (LOG_DEBUG) log(LogLevelEnum.DEBUG, finalHandle, message, null);
            }

            @Override
            public void debug(String format, Object... args) {
                if (LOG_DEBUG) logArgs(LogLevelEnum.DEBUG, finalHandle, format, args);
            }
        };
    }

    public static Logger getLogger(Class<?> clazz) {
        return getLogger(clazz.getName());
    }
}
