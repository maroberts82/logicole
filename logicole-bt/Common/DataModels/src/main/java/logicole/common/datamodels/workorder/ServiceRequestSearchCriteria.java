package logicole.common.datamodels.workorder;

public class ServiceRequestSearchCriteria {
    public Boolean closed;
    public Boolean isSurveyCompleted;
    public EServiceRequestSearchScope searchScope;

    // BT use only
    public String node;
    public String userId;
}
