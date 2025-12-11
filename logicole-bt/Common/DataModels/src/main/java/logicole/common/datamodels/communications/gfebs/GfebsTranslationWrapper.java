package logicole.common.datamodels.communications.gfebs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.gfebs.acknowledgement.AcknowledgementDocument;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationDocumentType;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceDocument;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GfebsTranslationWrapper {
    public HttpIncomingWrapper httpIncomingWrapper;
    public CurrentUserBtRef currentUserBtRef;
    public FundingSourceDocument fundingSourceDocument;
    public ObligationDocumentType obligationDocument;
    public AcknowledgementDocument acknowledgementDocument;
    public ERequestType requestType;
    public ERequestSubtype requestSubtype;
    public OrganizationRef owningOrgRef;
    public String messageId;
    public ImageData imageData;
    public ResponseAudit responseAudit;

    public GfebsTranslationWrapper() {
        imageData = new ImageData();
        responseAudit = new ResponseAudit();
    }
}
