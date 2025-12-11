package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.lookupdata.facility.PermitTypeRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityPermit extends PersistedEntity {
    public FacilityRef facilityRef = new FacilityRef(); // Reference to Facility record.
    public String permitNumber;  // Permit Number
    public PermitTypeRef permitTypeRef = new PermitTypeRef(); // Permit Type
    @LcJsonFormatDate
    public Date issueDate; // Issue Date
    @LcJsonFormatDate
    public Date expirationDate; // Expired Date
    public String regulatoryRequirement; // Regulatory Requirements
    public String holderOrganization; // Holder Organization
    public String purpose; // Purpose
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();
}