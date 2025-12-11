package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicalEquipmentSearchResults {
    public AcquisitionInformation acquisitionInformation;
    public Boolean isActive;
    public ItemRef itemRef;
    public LocationInformation locationInformation;
    public MedicalEquipmentAsset medicalEquipmentAsset;
    public NomenclatureRef nomenclatureRef;
    public OrganizationRef managedByNodeRef;
    public String id;
    public String identifier;
}
