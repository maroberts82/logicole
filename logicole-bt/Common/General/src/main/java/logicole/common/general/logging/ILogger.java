package logicole.common.general.logging;

public interface ILogger {

    public void info(String message);

    public void info(String message, Object... objects);

    public void debug(String message);

    public void debug(String message, Object... objects);


    public void warn(String message);

    public void warn(String message, Object... objects);


    public void error(String message);

    public void error(String message, Object... objects);

    public default void error(Exception e){
        error(e.getMessage(), e);
    }
}
