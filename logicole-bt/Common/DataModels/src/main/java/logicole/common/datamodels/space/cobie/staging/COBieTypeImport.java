package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieTypeImport extends COBieImportBase {
    public String rpieIndexNumber;
    public String cobieCategoryNumber;
    public String rpieDescription;
    public String assetTypeCode;
    public String manufacturerName;
    public String modelNumber;
    public String partsWarrantyVendorName;
    public Double partsWarrantyDuration;
    public String laborWarrantyVendorName;
    public Double laborWarrantyDuration;
    public String warrantyDurationUnit;
    public Double rpieReplacementCost;
    public Double rpieLifeExpectancy;
    public String durationUnitCode;
    public String warrantyDescription;
}
