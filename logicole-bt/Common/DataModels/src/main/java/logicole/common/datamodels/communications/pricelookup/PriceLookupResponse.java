package logicole.common.datamodels.communications.pricelookup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PriceLookupResponse {
    public String contractLineItemNumber;
    public String orderId;
    public String packCode;
    public String pricingAgreementNumber;
    public String productNumber;
    public String plwsResponse;
    public String plwsStatus;
    public MonetaryValue validatedPackPrice;
    public Date validatedPriceEffectiveDate;
    public Date validatedPriceExpirationDate;
}
