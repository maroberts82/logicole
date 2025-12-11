package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class ProjectHeader {
    public String id;
    public String projectNumber;
    public String dmlssProjectNumber;
    public String title;
    public List<FacilityRef> facilityRefList;
    public SiteRef siteRef;
    
    /* These three fields are for internal use to remove dependent data when a facility is removed from the project */
	public List<String> allowedZoneIds;
    public List<String> allowedOccupantIds;
    public List<String> allowedSpaceIds;
    
    public OrganizationRef managedByNodeRef;
}
