package logicole.common.datamodels.realproperty.address;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressState {
    public String code;
    public String name;
}
