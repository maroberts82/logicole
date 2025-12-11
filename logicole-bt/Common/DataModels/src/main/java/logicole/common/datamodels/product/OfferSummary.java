package logicole.common.datamodels.product;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;

public class OfferSummary extends PersistedEntity {
    public String customerIdentifier;
    public String organizationIdentifier;
    public String enterpriseProductIdentifier;
    public String siteItemIdentifier;
    public String manufacturer;
    public String manufacturerCatalogNumber;
    public String sellerName;
    public String packageUnitDescription;
    public MonetaryValue price;
    public String longItemDescription;
    public String hcpcsCode;
    public Integer unspscCode;
    public boolean isEhrCatalogItem;
}
