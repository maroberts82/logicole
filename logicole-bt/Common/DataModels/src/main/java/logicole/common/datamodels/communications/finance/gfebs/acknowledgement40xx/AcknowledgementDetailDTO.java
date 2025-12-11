package logicole.common.datamodels.communications.finance.gfebs.acknowledgement40xx;

import java.util.Objects;

public class AcknowledgementDetailDTO {
    public String creditCardIdentifier;
    public String merchantName;
    public String errorCode;     //EErrorTypeCodeType
    public String standardReferenceNumber;
    public String errorCondition;
    public String errorDetail;

    public int hashCode;

    public int generateHashCode() {
        return Objects.hash(creditCardIdentifier, merchantName, errorCode, standardReferenceNumber, errorCondition, errorDetail);
    }
}
