package logicole.common.datamodels.abi;

public class ExceptionInformation {
    public String message;
    public String exceptionText;

    public ExceptionInformation() { }

    public ExceptionInformation(String message, String exceptionText) {
        this.message = message;
        this.exceptionText = exceptionText;
    }
}
