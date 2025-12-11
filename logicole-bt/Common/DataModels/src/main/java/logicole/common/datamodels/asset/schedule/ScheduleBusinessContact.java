package logicole.common.datamodels.asset.schedule;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.businesscontact.Personnel;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.businesscontact.Services;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleBusinessContact {
    public BusinessContactRef businessContactRef;
    public String contactName;
    public Services service;
    public Personnel personnel;
}
