package logicole.common.datamodels.communications.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseDisplayRecord {
    public String beforeImage;
    public String afterImage;
    public Date processDate;
    public String type;
    public String subtype;
    public String httpResponse;
    public String httpResponseHeaders;
    public String owningNodeName;
    public String owningNodeIdentifier;
    public String transformationStatus;
    public String transformationStatusDetails;
    public String transmissionStatus;
    public String transmissionStatusDetails;
    public String transmitFilename;

    public String responseUuid;
    public Boolean resubmitIndicator;
    public Boolean dismissibleErrorIndicator;
    public Boolean dismissErrorIndicator;
    public String dismissErrorUserId;
    @LcJsonFormatDate
    public Date dismissErrorDate;
    public String responseAuditId;

    @LcJsonFormatDate
    public Date auditDate;
    public String direction;
    public String callNumber;
    public String contractNumber;
    public String shipmentId;
    public String statusCode;       // not sure about this...TODO verify
    public String processCodeId;
    public String sourceOfSupplyCode;
    public Boolean currentIndicator;
    public String userId;

}
