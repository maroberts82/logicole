package logicole.common.datamodels.space.staging;

import org.bson.codecs.pojo.annotations.BsonIgnore;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class StagingFloor extends PersistedEntity{
	public String siteDodaac;
	public String installationName;
	public String rpsuid;
	public String siteName;
	public String dmlssFacilitySerial;
	public String facilityNumber;
	public String facilityName;
	public String facilityRpuid;
	public String floorNumber;
	
	@BsonIgnore
	private FacilityRef facilityRef;
	
	public FacilityRef getFacilityRef() {
		return facilityRef;
	}
	public void setFacilityRef(FacilityRef facilityRef) {
		this.facilityRef = facilityRef;
	}

}
