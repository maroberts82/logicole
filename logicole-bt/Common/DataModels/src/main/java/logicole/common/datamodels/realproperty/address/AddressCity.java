package logicole.common.datamodels.realproperty.address;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressCity {
    public String code;
    public String name;
}
