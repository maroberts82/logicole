package logicole.common.datamodels.realproperty.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.ConditionCodeRef;

public class FacilityCondition {
    public String facilityId;

    public ConditionCodeRef conditionCodeRef;
    public Integer bciIndexValue;
    public Integer bfiIndexValue;
    public Integer bpiIndexValue;
    public Integer fciIndexValue;
    public Boolean isLinkedToSMS;
    public Boolean isRequiredInSMS;
     
}
