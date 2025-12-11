package logicole.common.datamodels.dmlss;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.product.SiteCatalogRecordRef;

import java.util.Date;

public class DmlssInventoryRecord extends PersistedEntity {
    public Integer itemSerial;
    public SiteCatalogRecordRef siteCatalogRecordRef;
    public String productSequenceId;
    public String packCode;
    public Integer packQuantity;
    public Integer assemblyInstanceCount;
    public Integer operationalLevel;
    public Integer dueInQty;
    public Integer dueOutQty;
    public Integer serviceableQty;
    public Integer unserviceableQty;
    public Integer suspendedQty;
    public Integer fdaQty;
    public Integer reparableQty;
    public Integer specialProjectsDueInQty;
    public Integer specialProjectsOnHandQty;
    public Date dmlssCreateDate;
    public Date siteDate;
    public String burdenedPrice;
    public String inventoryBalanceType;
    public String assemblageIdentifier;
    public Integer useQuantity;
}
