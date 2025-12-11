package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Capacity {
	// TODO: just a guess
    public String capacityUnit;
    public String capacityValue;
}
