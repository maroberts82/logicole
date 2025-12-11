package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.sale.seller.SellerRef;


@JsonIgnoreProperties(ignoreUnknown = true)

@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class EnterpriseSourceSummary {
    public String id;
    public String enterpriseProductIdentifier;
    public ItemRef itemRef;
    public SellerRef sellerRef;
    public String packageUnit;
    public Integer packageQuantity;
    public String packageUnitDescription;
    public String sellerProductIdentifier;
    public MonetaryValue price;
}

