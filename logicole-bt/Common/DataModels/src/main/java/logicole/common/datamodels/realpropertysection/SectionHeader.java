package logicole.common.datamodels.realpropertysection;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.FloorRef;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class SectionHeader {
    public String sectionId;
    public String sectionName;
    public FacilityRef facilityRef;
    public FloorRef floorRef;
    public Boolean isRecordActive;
    
    public OrganizationRef managedByNodeRef;
}
