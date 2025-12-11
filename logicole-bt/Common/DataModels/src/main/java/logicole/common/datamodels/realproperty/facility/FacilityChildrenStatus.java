package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityChildrenStatus {
    public String childType;
    public String statusType;
    public String statusValue;
    public long count = 0;
}
