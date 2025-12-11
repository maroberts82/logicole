package logicole.common.datamodels.communications.gfebs.acknowledgement;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "creditCardIdentifier",
        "merchantName",
        "errorTypeCode",
        "standardReferenceNumber",
        "errorCondition",
        "errorDetail"
})
@XmlRootElement(name = "AcknowledgementDetail")
public class AcknowledgementDetail {

    @XmlElement(name = "CreditCardIdentifier")
    public String creditCardIdentifier;
    @XmlElement(name = "MerchantName")
    public String merchantName;
    @XmlElement(name = "ErrorTypeCode", required = true)
    @XmlSchemaType(name = "token")
    public EErrorTypeCodeType errorTypeCode;
    @XmlElement(name = "StandardReferenceNumber")
    public String standardReferenceNumber;
    @XmlElement(name = "ErrorCondition")
    public String errorCondition;
    @XmlElement(name = "ErrorDetail", required = true)
    public String errorDetail;
}
