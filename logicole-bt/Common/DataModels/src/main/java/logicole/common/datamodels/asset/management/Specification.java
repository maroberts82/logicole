package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Specification {
    public String specificationUnit;
    public String specificationValue;
}
