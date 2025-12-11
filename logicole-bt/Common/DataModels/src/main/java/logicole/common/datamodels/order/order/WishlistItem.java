package logicole.common.datamodels.order.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WishlistItem {
    @LcJsonFormatDate
    public Date addedDate;
    public String customerItemSourcingId;
    public String enterpriseProductIdentifier;
    public String packageUnitDescription;
    public MonetaryValue price;
    public String productDescription;
    public Integer quantity;
    public String sellerName;
}
