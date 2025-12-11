package logicole.common.datamodels.communications.x12;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class X12TranslationWrapper {
    public HttpIncomingWrapper httpIncomingWrapper;
    public X12Document x12Document;
    public SeparatorStatusResponse separatorStatusResponse;
    public OrganizationRef owningOrgRef;
    public ImageData imageData;
    public ResponseAudit responseAudit;
    public String messageId;
    public CurrentUserBtRef currentUserBtRef;
    public String senderGLN;
    public String receiverGLN;
}
