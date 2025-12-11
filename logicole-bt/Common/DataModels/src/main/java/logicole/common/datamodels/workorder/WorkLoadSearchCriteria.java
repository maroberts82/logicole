package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkLoadSearchCriteria {
    public Date fromDate;
    public Date toDate;
    public String organization;
    public String installationId;
    public String siteId;
    public List<String> siteIds;
    public String facilityId;
    public String businessContactId;
    public String frequencyId;
    public String node;
    public String scheduleIdentifier;
    public String procedureIdentifier;
}
