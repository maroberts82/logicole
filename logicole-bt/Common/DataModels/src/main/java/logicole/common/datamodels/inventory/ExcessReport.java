package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExcessReport {
    public String id;
    public String itemLocationId;   //  In the InventoryRecord object
    public String itemStorageId;    //  In the InventoryRecord object
    public StorageLocationRef inventoryLocationRef;
    public Integer reportedQty;
    public Integer availableQty;
    public Integer cancelQty;
    public PackageUnit unitOfSale;
    public MonetaryValue unitOfSalePrice;
    public String lotNumber;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date revisedExpirationDate;  //  Do we need this here?
    @LcJsonFormatDate
    public Date manufacturedDate;
//    public List<ExcessRequest> excessRequests = new ArrayList();
}
