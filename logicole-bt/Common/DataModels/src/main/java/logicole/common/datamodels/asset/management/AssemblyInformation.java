package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.realpropertysection.SectionRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssemblyInformation {
    public AssemblyCategoryRef assemblyCategoryRef;
    public AssetGroupRef assetGroupRef;
    public AssetRef parentAssetRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public FacilitySystemRef facilitySystemRef;
    public Identification identification;
    public MaintenanceInformation maintenanceInformation;
    public NomenclatureRef nomenclatureRef;
    public RealPropertyAsset realPropertyAsset;
    public SectionRef sectionRef;
    public ERiskFactor equipmentGroupRiskFactor;
    public String realPropertyEquipmentSpare;



}
