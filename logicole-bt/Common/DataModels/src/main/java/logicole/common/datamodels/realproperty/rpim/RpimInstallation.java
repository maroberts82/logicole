package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimInstallation extends PersistedEntity {
    public String installationCode;
    public String installationName;
    public String installationVirtualIndicator;
    public String installationCreationDate;
    public String installationCloseDate;
    public String installationOperationalStatusCode;
    public String installationReportingComponentCode;
}
