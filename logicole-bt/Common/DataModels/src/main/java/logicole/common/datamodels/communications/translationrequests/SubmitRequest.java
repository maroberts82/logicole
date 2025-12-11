package logicole.common.datamodels.communications.translationrequests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.organization.Organization;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SubmitRequest {
    public ERequestSubtype orderDocumentType;
    public String dataElementSeparator;
    public String componentElementSeparator;
    public String segmentTerminator;
    public Organization organization;
    public CommunicationResponse communicationResponse;
    public ImageData imageData;
    public ResponseAudit responseAudit;
}
