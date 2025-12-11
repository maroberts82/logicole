package logicole.common.datamodels.communications.pricelookup;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.math.BigDecimal;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "OrderItemResults"
})
@XmlRootElement(name = "OrderItemResults")
public class PriceLookupResponseDocument {
    @XmlElement(name = "OrderItemResult")
    public List<PriceLookupResponseDocument.OrderItemResult> OrderItemResults;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "contractLineItemNumber",
            "orderId",
            "packCode",
            "pricingAgreementNumber",
            "productNumber",
            "pverResponse",
            "pverStatus",
            "validatedPackPrice",
            "validatedPriceEffectiveDate",
            "validatedPriceExpirationDate"
    })
    public static class OrderItemResult {
        @XmlElement(name = "CLIN")
        public Integer contractLineItemNumber;
        @XmlElement(name = "ORDER_ID")
        public String orderId;
        @XmlElement(name = "PACK_CD")
        public String packCode;
        @XmlElement(name = "PRICING_AGREEMENT_NUM")
        public String pricingAgreementNumber;
        @XmlElement(name = "PRODUCT_NUM")
        public String productNumber;
        @XmlElement(name = "PVER_RESPONSE")
        public String pverResponse;
        @XmlElement(name = "PVER_STATUS")
        public String pverStatus;
        @XmlElement(name = "VALIDATED_PACK_PRICE_AMT")
        public BigDecimal validatedPackPrice;
        @XmlElement(name = "VALIDATED_PRICE_EFF_DT")
        public String validatedPriceEffectiveDate;
        @XmlElement(name = "VALIDATED_PRICE_EXP_DT")
        public String validatedPriceExpirationDate;
    }

}