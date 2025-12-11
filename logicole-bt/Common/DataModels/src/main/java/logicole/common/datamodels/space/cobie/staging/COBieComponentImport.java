package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieComponentImport extends COBieImportBase {
    public String rpieIndexNumber;
    public String cobieComponentTypeName;
    public String localRoomNumber;
    public String componentDescription;
    public String manufacturerSerialNumber;
    @LcJsonFormatDate
    public Date installationDate;
    @LcJsonFormatDate
    public Date warrantyStartDate;
    public String catalogNumber;
    public String barCodeNumber;
    public String purchaseOrderNumber;
    public Double acquisitionCost;
    public String fmSystemName;
    public String facilitySystemCode;
    public String facilitySystemDescription;
    public String facilitySubsystemCode;
    public String facilitySubsystemDescription;
    public String assemblyCategoryCode;
    public String assemblyCategoryDescription;
    public String nomenclatureCode;
    public String nomenclatureText;
}
