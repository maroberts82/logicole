package logicole.common.datamodels.communications.audit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseAudit extends PersistedEntity {
    @LcJsonFormatDate
    public Date auditDate;
    public EDirectionType directionType;
    public String callNumber;
    public String contractNumber;
    public String shipmentId;
    public String processCodeId;
    public String sourceOfSupplyCode;
    public Boolean currentIndicator;
    public String targetFilename;
    public String userId;
    public Boolean resubmitIndicator;
    public Boolean dismissibleErrorInd;
    public Boolean dismissErrorIndicator;
    public String dismissErrorUserId;
    @LcJsonFormatDate
    public Date dismissErrorDate;
    public ERequestType responseType;
    public ERequestSubtype responseSubtype;
    public String requestUuid;
    public String transformationStatus;
    public String transformationStatusDetails;
    public String transmissionStatus;
    public String transmissionStatusDetails;
    public String imageDataId;
    public OrganizationRef owningOrgRef = new OrganizationRef();
}
