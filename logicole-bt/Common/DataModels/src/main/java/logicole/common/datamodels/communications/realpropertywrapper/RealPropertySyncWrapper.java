package logicole.common.datamodels.communications.realpropertywrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.DmlssHost;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RealPropertySyncWrapper {
    public RealPropertyWrapper realPropertyWrapper;
    public DmlssHost dmlssHost;
}
