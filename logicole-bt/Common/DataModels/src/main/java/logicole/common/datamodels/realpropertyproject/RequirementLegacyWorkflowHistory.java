package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

import org.apache.commons.lang3.builder.CompareToBuilder;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RequirementLegacyWorkflowHistory implements   Comparable<RequirementLegacyWorkflowHistory>{

    public String historyId;
    public String status;
    public String comments;
    public String statusChangedByUser;
    public String statusDate;
    @LcJsonFormatDate
    public Date statusDateUTC;
    public Integer statusHistorySerial;
    public boolean isCurrentStatus = false;  // Default
    
	@Override
	public int compareTo(RequirementLegacyWorkflowHistory o) {
		return new CompareToBuilder()
                .append(this.isCurrentStatus, o.isCurrentStatus)
                .append(this.statusDateUTC, o.statusDateUTC)
                .append(this.statusHistorySerial, o.statusHistorySerial).toComparison();
	
	}

}
