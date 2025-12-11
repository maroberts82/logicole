package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpirInstallation extends PersistedEntity {
    public String installationCode;
    public String installationName;
    public String installationVirtualInd;
    public String installationCreationDate;
    public String installationCloseDate;
    public String installationStatusCode;
    public String installationReportingComponentCode;
}
