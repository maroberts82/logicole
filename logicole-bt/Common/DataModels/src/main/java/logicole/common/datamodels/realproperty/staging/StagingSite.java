package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingSite extends PersistedEntity {
    public String installationName;
    public String installationCode;
    public String siteCode;
    public String siteDodaac;
    public String siteName;
    public String rpsuid;

    public String getSiteDodaac() {
        return this.siteDodaac;
    }
}
