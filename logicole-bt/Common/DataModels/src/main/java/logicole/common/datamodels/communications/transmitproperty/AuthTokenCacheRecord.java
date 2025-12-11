package logicole.common.datamodels.communications.transmitproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.DmlssHost;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthTokenCacheRecord extends PersistedEntity {
    public DmlssAuthToken authToken;
    public DmlssHost dmlssHost;
    public String serverPkiDn;
    public Date expires;
}