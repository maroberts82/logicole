package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingInstallation extends PersistedEntity {
    public String installationCode;
    public String installationName;
    public String siteDodaac;

    public String getSiteDodaac() {
        return siteDodaac;
    }
}
