package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.Site;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteWrapper {
    public String dodaac;
    public String requestId;
    public ERealPropertyType type = ERealPropertyType.SITE;
    public ERealPropertyAction action;
    public String installationCode;
    public String installationName;
    public Site site;
}