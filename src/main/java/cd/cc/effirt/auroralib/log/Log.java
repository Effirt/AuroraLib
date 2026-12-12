package cd.cc.effirt.auroralib.log;

import java.util.Map;
import java.util.Set;

public class Log implements LogInterface {
    private static final String LOG_FORMAT_INFO = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${colorRgb:100,149,237}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_WARN = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${color:yellow}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_ERROR = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${color:red}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_DEBUG = "${color256:240}[${time:HH:mm:ss}] [${color:reset}${handle}${color256:240}|${color:reset}${thread}${color256:240}] [${color:reset}${colorRgb:181,181,239}${level}${color:reset}${color256:240}]${color:reset} ${message}";
    private static final String LOG_FORMAT_THROWABLE_INFO = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${colorRgb:100,149,237}${level}${color:reset}${color256:240}]${color:reset} ${colorRgb:100,149,237}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_WARN = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${color:yellow}${level}${color:reset}${color256:240}]${color:reset} ${color:yellow}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_ERROR = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${color:red}${level}${color:reset}${color256:240}]${color:reset} ${color:red}${message}${color:reset}";
    private static final String LOG_FORMAT_THROWABLE_DEBUG = "${color256:240}[${time:HH:mm:ss}] [${handle}|${thread}] [${color:reset}${colorRgb:181,181,239}${level}${color:reset}${color256:240}]${color:reset} ${colorRgb:181,181,239}${message}${color:reset}";

    private static volatile boolean LOG_COLOR = Boolean.parseBoolean(System.getProperty("Log.color", "true"));
    private static volatile boolean LOG_INFO = Boolean.parseBoolean(System.getProperty("Log.info", "true"));
    private static volatile boolean LOG_WARN = Boolean.parseBoolean(System.getProperty("Log.warn", "true"));
    private static volatile boolean LOG_ERROR = Boolean.parseBoolean(System.getProperty("Log.error", "true"));
    private static volatile boolean LOG_DEBUG = Boolean.parseBoolean(System.getProperty("Log.debug", "false"));

    private static void log(LogLevelEnum level, String handle, String message, Throwable t) {
        String format;
        format = switch (level) {
            case INFO -> LOG_FORMAT_INFO;
            case WARN -> LOG_FORMAT_WARN;
            case ERROR -> LOG_FORMAT_ERROR;
            case DEBUG -> LOG_FORMAT_DEBUG;
        };

        Map<String, String> vars = TemplateParse.buildVars(level.name(), handle, message);
        String logLine = TemplateParse.render(format, vars, LOG_COLOR);

        String throwableStack = renderThrowable(t, level, handle);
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

    private static String renderThrowable(Throwable throwable, LogLevelEnum level, String handle) {
        if (throwable == null) return "";

        String throwableFormat = switch (level) {
            case INFO -> LOG_FORMAT_THROWABLE_INFO;
            case WARN -> LOG_FORMAT_THROWABLE_WARN;
            case ERROR -> LOG_FORMAT_THROWABLE_ERROR;
            case DEBUG -> LOG_FORMAT_THROWABLE_DEBUG;
        };

        StringBuilder sb = new StringBuilder();
        Set<Throwable> visited = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

        Throwable current = throwable;
        boolean first = true;
        int i = 4;
        while (current != null && !visited.contains(current)) {
            visited.add(current);

            String msg;
            if (first) {
                msg = current.toString();
            } else {
                msg = " ".repeat(i) + "Caused by: " + current;
                i += 4;
            }

            if (!first) {
                Map<String, String> vars1 = TemplateParse.buildVars(level.name(), handle, "");
                sb.append(TemplateParse.render(throwableFormat, vars1, LOG_COLOR)).append(System.lineSeparator());
            }

            Map<String, String> vars = TemplateParse.buildVars(level.name(), handle, msg);
            sb.append(TemplateParse.render(throwableFormat, vars, LOG_COLOR)).append(System.lineSeparator());

            for (StackTraceElement ste : current.getStackTrace()) {
                Map<String, String> stackVar = TemplateParse.buildVars(level.name(), handle, (first) ? "    at " + ste : " ".repeat(i) + "at " + ste);
                sb.append(TemplateParse.render(throwableFormat, stackVar, LOG_COLOR)).append(System.lineSeparator());
            }

            first = false;
            current = current.getCause();
        }

        return sb.toString();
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

    @Override
    public boolean isLogColor() {
        return LOG_COLOR;
    }

    @Override
    public boolean isLogInfo() {
        return LOG_INFO;
    }

    @Override
    public boolean isLogWarn() {
        return LOG_WARN;
    }

    @Override
    public boolean isLogError() {
        return LOG_ERROR;
    }

    @Override
    public boolean isLogDebug() {
        return LOG_DEBUG;
    }
}
