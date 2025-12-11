package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemStorage {
    public String itemStorageIdentifier;
    public StratificationRef stratificationRef;
    public Integer onHandQty;
    public Integer inPickQty;
    public String lotNumber;
    public boolean incompleteFlag;
    public String manufacturerName;
    public String authorityForExtension;
    public String emergencyUseAuthorization;
    public String maintenanceActivity;
    public String equipmentControlNumber;
    public String modelNumber;
    public String serialNumber;
    @LcJsonFormatDate
    public Date acquisitionDate;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date revisedExpirationDate;
    @LcJsonFormatDate
    public String updatedBy;
    @LcJsonFormatDate
    public Date updatedDate;
    public Boolean countInProgress;
    @LcJsonFormatDate
    public Date lastAuditDate = null;
    @LcJsonFormatDate
    public Date manufacturerDate;
}
