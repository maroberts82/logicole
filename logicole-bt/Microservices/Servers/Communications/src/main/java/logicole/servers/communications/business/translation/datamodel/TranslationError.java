package logicole.servers.communications.business.translation.datamodel;

public class TranslationError {
    public String errorMessage;
    public String location;
    public String valueInError;
    public String originalData;

    public String toString() {
        return  String.format("Error: %s Location: %s Value: %s", this.errorMessage, this.location, this.valueInError);
    }
}
