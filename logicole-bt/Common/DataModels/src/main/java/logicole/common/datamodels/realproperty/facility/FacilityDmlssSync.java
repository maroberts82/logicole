package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityDmlssSync {
	public String id;
    public String name;
    public String facilityNumber;
	public String siteName;
	public String installationName;
    public String siteDodaac;
    public String facilityType;
    public String commandClaimantCode;
    public Boolean isFacilityActive;
    public RealPropertyDataSyncResponse lastDataSyncResponse;
}

