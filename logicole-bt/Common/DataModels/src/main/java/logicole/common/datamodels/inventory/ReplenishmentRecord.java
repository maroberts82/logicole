package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.delivery.DueOutRef;
import logicole.common.datamodels.order.cart.PriorityCodeRef;
import logicole.common.datamodels.sale.seller.SellerRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReplenishmentRecord {
    public String inventoryRecordId;
    public InventorySystemRef inventorySystemRef;
    public String enterpriseProductIdentifier;
    public CatalogRef catalogRef;
    public ReplenishmentLocation replenishmentLocation;
    public SellerRef sellerRef;
    public List<DueOutRef> dueOutRefs;
}
