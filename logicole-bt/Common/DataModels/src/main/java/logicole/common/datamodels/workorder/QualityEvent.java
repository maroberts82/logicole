package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.businesscontact.Personnel;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class QualityEvent {
    public String id;
    public BusinessContactRef businessContactRef;
    public Personnel personnel;
    public Date evaluationDate;
    public Float evaluationHours;
    public String stepName;
    public String stepAction;
    public int stepIndex;
}
