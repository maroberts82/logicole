package logicole.common.datamodels.communications.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseCommunicationsResponse extends PersistedEntity {
    public ERequestType responseType;
    public ERequestSubtype responseSubtype;
    public String requestUuid;
    @LcJsonFormatDate
    public Date submitDate;
    public String transformationStatus;
    public String transformationStatusDetails;
    public String transmissionStatus;
    public String transmissionStatusDetails;
    public String imageDataId;
    public OrganizationRef owningOrgRef = new OrganizationRef();
    public String transmitFilename;
    public String httpResponse;
    public String httpResponseHeaders;
    public String userId;
}