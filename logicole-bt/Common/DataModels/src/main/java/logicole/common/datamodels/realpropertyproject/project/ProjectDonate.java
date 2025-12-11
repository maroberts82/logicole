package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectDonate {
    public Boolean isContractByRequester = false;
    public Boolean isDonatedLabor = false;
    public Boolean isDonatedFunds = false ;
    public Boolean isDonatedMateriel = false;
}
