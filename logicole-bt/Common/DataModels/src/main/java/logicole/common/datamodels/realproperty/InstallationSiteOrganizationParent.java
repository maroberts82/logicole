package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstallationSiteOrganizationParent {
    public String id;
    public String name;
    public String label;
}
