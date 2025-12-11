package logicole.common.datamodels.equipment.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceAgency {

    public String code;
    public String name;

}
