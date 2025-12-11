package logicole.common.datamodels.receipt;

import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.datamodels.inventory.StorageLocationRef;
import logicole.common.datamodels.inventory.Stratification;

import java.util.Date;

public class ManifestDetail {

    @LcJsonFormatDate
    public Date manufacturerDate;
    @LcJsonFormatDate
    public Date expirationDate;
    public String lotNumber;
    public StorageLocationRef inventoryLocationRef;
    public Integer quantity;
    public Stratification stratification;
}
