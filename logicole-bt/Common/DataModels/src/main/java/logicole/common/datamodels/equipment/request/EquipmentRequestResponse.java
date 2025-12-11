package logicole.common.datamodels.equipment.request;

public class EquipmentRequestResponse {
    public static final String ACCEPTED = "ACCEPTED";
    public static final String REJECTED = "REJECTED";
    public static final String FAILURE = "FAILURE";

    public String dodaac;
    public String nerId;
    public String message;
    public String receivedDate;
    public String responseStatus;
    public String jmsType;
}
