package logicole.servers.spacemanagement.business.conversion.converters;
public interface IConversionMessageCallback {
    void information(String message);
    void warning(String message);
    void error(String message);
}
