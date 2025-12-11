package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Shipper extends PersistedEntity {
    public String id;
    public String shipperCode;
    public String shipperName;
    public String shipperAccountNumber;
    public String shipperUrl;
    public boolean isActive;
}