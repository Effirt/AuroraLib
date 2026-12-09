package cd.cc.effirt.auroralib.log;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

public class Log implements LogInterface{
    private static volatile String LOG_FORMAT = System.getProperty("Log.format");
    private static volatile String LOG_FORMAT_INFO = System.getProperty("Log.format.info", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset}  ${colorRgb:100,149,237}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");
    private static volatile String LOG_FORMAT_WARN = System.getProperty("Log.format.warn", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset}  ${color:yellow}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");
    private static volatile String LOG_FORMAT_ERROR = System.getProperty("Log.format.error", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset} ${color:red}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");
    private static volatile String LOG_FORMAT_DEBUG = System.getProperty("Log.format.debug", "${colorRgb:128,128,128}${time:HH:mm:ss.SSS}${color:reset} ${colorRgb:181,181,239}${level}${color:reset} ${colorRgb:128,128,128}|${color:reset} ${colorRgb:128,128,128}[${color:reset}${handle}${colorRgb:128,128,128}]${color:reset} ${message}");

    private static volatile boolean LOG_COLOR = Boolean.parseBoolean(System.getProperty("Log.color", "true"));
    private static volatile boolean LOG_INFO = Boolean.parseBoolean(System.getProperty("Log.info", "true"));
    private static volatile boolean LOG_WARN = Boolean.parseBoolean(System.getProperty("Log.warn", "true"));
    private static volatile boolean LOG_ERROR = Boolean.parseBoolean(System.getProperty("Log.error", "true"));
    private static volatile boolean LOG_DEBUG = Boolean.parseBoolean(System.getProperty("Log.debug", "false"));

    private static void log(LogLevelEnum level, String handle, String message, Throwable t) {
        String throwableStack = renderThrowable(t);
        String format;
        if (LOG_FORMAT == null) {
            format = switch (level) {
                case INFO -> LOG_FORMAT_INFO;
                case WARN -> LOG_FORMAT_WARN;
                case ERROR -> LOG_FORMAT_ERROR;
                case DEBUG -> LOG_FORMAT_DEBUG;
            };
        } else {
            format = LOG_FORMAT;
        }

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

    @Override
    public Logger getLogger(String handle) {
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
    @Override
    public Logger getLogger(Class<?> clazz) {
        return getLogger(clazz.getName());
    }

    @Override
    public void setLogFormat(String s) {
        LOG_FORMAT = s;
    }

    @Override
    public void setLogFormatInfo(String s) {
        LOG_FORMAT_INFO = s;
    }

    @Override
    public void setLogFormatWarn(String s) {
        LOG_FORMAT_WARN = s;
    }

    @Override
    public void setLogFormatError(String s) {
        LOG_FORMAT_ERROR = s;
    }

    @Override
    public void setLogFormatDebug(String s) {
        LOG_FORMAT_DEBUG = s;
    }

    @Override
    public void setLogColor(boolean b) {
        LOG_COLOR = b;
    }

    @Override
    public void setLogInfo(boolean b) {
        LOG_INFO = b;
    }

    @Override
    public void setLogWarn(boolean b) {
        LOG_WARN = b;
    }

    @Override
    public void setLogError(boolean b) {
        LOG_ERROR = b;
    }

    @Override
    public void setLogDebug(boolean b) {
        LOG_DEBUG = b;
    }
}
