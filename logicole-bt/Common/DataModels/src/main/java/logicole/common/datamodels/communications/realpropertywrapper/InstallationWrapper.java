package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.Installation;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstallationWrapper {
    public String dodaac;
    public String requestId;
    public ERealPropertyType type = ERealPropertyType.INSTALLATION;
    public ERealPropertyAction action;
    public Installation installation;
}
