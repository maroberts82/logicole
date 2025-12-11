package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.Product;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Excess extends PersistedEntity {
    public String  reportingService;
    public String  itemId;
    public String  itemDescription;
    public String  enterpriseProductIdentifier;
    public PackageUnit unitOfSale;
    public MonetaryValue unitOfSalePrice;
    public Product product;
    public String  inventoryRecordId;
    public OrganizationRef reportingOrgRef;
    public InventorySystemRef inventorySystemRef;
    public Integer reportedQty;
    @LcJsonFormatDate
    public Date    reportedDate;
    @LcJsonFormatDate
    public Date    allServicesDate;
    @LcJsonFormatDate
    public Date    dispositionDate;
    public Contact reportingOrgContact;
    public Integer availableQty;
    public Integer cancelQty;
    public Integer totalDays;
    public Boolean isActive = true;
    public Boolean sendToDRMO = false;
    public List<ExcessReport> excessReports = new ArrayList();
    public List<ExcessRequest> excessRequests = new ArrayList();
    public UpdateRef createdByRef;
    @LcJsonFormatDate
    public Date    createdDate;
    public UpdateRef updatedByRef;
    @LcJsonFormatDate
    public Date    updatedDate;
}
