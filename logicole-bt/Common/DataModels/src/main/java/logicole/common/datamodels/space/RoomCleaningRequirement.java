package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.space.lookupdata.CleaningRequirementRef;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RoomCleaningRequirement {
	public CleaningRequirementRef cleaningReqmtRef;
	public CleaningRequirementContact cleaningReqmtContact;
    public Double areaCleaned;
    public EMeasurementUnit areaCleanedUom;
    public String scheduledTime;
}
