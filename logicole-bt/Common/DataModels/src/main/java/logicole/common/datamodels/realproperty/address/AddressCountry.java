package logicole.common.datamodels.realproperty.address;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressCountry {
    public String code;
    public String name;
}
