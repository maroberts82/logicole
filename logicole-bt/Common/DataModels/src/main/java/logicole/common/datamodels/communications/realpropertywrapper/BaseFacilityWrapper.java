package logicole.common.datamodels.communications.realpropertywrapper;

public abstract class BaseFacilityWrapper {
    public final String dodaac;
    public final String requestId;
    public final ERealPropertyType type;
    public final ERealPropertyAction action;

    BaseFacilityWrapper(String requestId, String dodaac, ERealPropertyType realPropertyType, ERealPropertyAction realPropertyAction){
        this.requestId = requestId;
        this.dodaac = dodaac;
        this.type = realPropertyType;
        this.action = realPropertyAction;
    }
}
