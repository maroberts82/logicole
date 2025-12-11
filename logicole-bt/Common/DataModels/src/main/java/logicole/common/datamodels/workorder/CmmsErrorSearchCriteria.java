package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CmmsErrorSearchCriteria {
    public Date fromDate;
    public Date toDate;
    public String facilityId;
    public String siteId;
    public List<String> siteIds;
    public String installationId;
}
