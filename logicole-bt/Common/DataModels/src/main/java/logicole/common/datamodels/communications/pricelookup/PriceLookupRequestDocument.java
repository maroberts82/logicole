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
        "OrderItems"
})
@XmlRootElement(name = "request")
public class PriceLookupRequestDocument {
    @XmlElement(name = "d4p1:OrderItem")
    public List<PriceLookupRequestDocument.OrderItem> OrderItems;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "activeItemPriceDate",
            "callingApplicationName",
            "contractLineItemNumber",
            "contractNumber",
            "customerDodaac",
            "deliveryOrderNumber",
            "itemPriceAmount",
            "orderingCustomerId",
            "orderingCustomerQualifier",
            "orderId",
            "packCode",
            "pricingAgreementNumber",
            "productNumber",
            "productNumberTypeCode",
            "primeVendorCreditIndicator"
    })
    public static class OrderItem {
        @XmlElement(name = "d4p1:ACTIVE_ITEM_PRICE_DT")
        public String activeItemPriceDate;
        @XmlElement(name = "d4p1:CALLING_APPLICATION_NM")
        public String callingApplicationName = "LOGICOLE";
        @XmlElement(name = "d4p1:CLIN")
        public Integer contractLineItemNumber;
        @XmlElement(name = "d4p1:CONTRACT_NUM")
        public String contractNumber;
        @XmlElement(name = "d4p1:CUST_DODAAC")
        public String customerDodaac;
        @XmlElement(name = "d4p1:DELIVERY_ORDER_NUM")
        public String deliveryOrderNumber;
        @XmlElement(name = "d4p1:ITEM_PRICE_AMT")
        public BigDecimal itemPriceAmount;
        @XmlElement(name = "d4p1:ORDERING_CUST_ID")
        public String orderingCustomerId;
        @XmlElement(name = "d4p1:ORDERING_CUST_QUALIFIER")
        public String orderingCustomerQualifier = "10";
        @XmlElement(name = "d4p1:ORDER_ID")
        public String orderId;
        @XmlElement(name = "d4p1:PACK_CD")
        public String packCode;
        @XmlElement(name = "d4p1:PRICING_AGREEMENT_NUM")
        public String pricingAgreementNumber;
        @XmlElement(name = "d4p1:PRODUCT_NUM")
        public String productNumber;
        @XmlElement(name = "d4p1:PRODUCT_NUMBER_TYPE_CD")
        public String productNumberTypeCode;
        @XmlElement(name = "d4p1:PV_CREDIT_IND")
        public String primeVendorCreditIndicator;
    }
}
