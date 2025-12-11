package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MarketInfo {
    public String marketSize;
    public Boolean isPatientCare;
    public String meprsCode;
    public String supportFacility;
}
