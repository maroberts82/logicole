package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.Standards;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Asset extends PersistedEntity implements IReferencedData {

    // LC - Details Tab
    public String identifier;
    public EAssetType assetType;  // Real Property Equipment or Medical Equipment
    public Boolean isActive;
    public NomenclatureRef nomenclatureRef;
    public AssetGroupRef assetGroupRef;
    public OrganizationRef managedByNodeRef;
    public AssetRef parentAssetRef;
    public List<TagRef> tagRefList = new ArrayList<>();
    public AdditionalInformation additionalInformation;
    public AuditInformation auditInformation;
    public RealPropertyAsset realPropertyAsset;   // Nested object, ref or own collection with a ref back?
    public MedicalEquipmentAsset medicalEquipmentAsset;

    // DMLSS - Classification Tab
    public Identification identification;
    public LocationInformation locationInformation = new LocationInformation();

    // DMLSS - Features - Editable from Product Management?
    // List of specifications specific to that instance of an asset, see product for common specifications
    public Features features = new Features();

    // DMLSS - Condition Tab
    // LC - Condition Tab
    public ConditionInformation conditionInformation = new ConditionInformation();

    // DMLSS - Manufacture
    // See LC - Product Tab or Maintenance Tab

    // DMLSS - Warranty & Cost
    // LC - Acquisition Tab
    public AcquisitionInformation acquisitionInformation = new AcquisitionInformation();

    // DMLSS - Assembly
    // LC - Product Tab
    public AssetProduct assetProduct;
    public ItemRef itemRef;

    // DMLSS - History
    // LC - Maintenance Tab
    public MaintenanceInformation maintenanceInformation;

    public List<CustomFieldValue> customFieldValues = new ArrayList<>();

    public List<Note> notes = new ArrayList<>();
    public List<Attachment> attachments = new ArrayList<>();
    public List<Standards> standards = new ArrayList<>();
    public MaintenanceContractInformation maintenanceContractInformation;
    public SectionRef sectionRef = new SectionRef();
    public String realPropertyEquipmentSpare;
    public List<ReferenceDocument> referenceDocuments = new ArrayList<>();
    public List<SpaceRef> spaceRefList  = new ArrayList<>();
    public List<ZoneRef> zoneRefList  = new ArrayList<>();

    // LC - Parts Tab?
    // TBD

    // LC - Future thought: propertyBookRecordRef

    public FacilitySystemRef facilitySystemRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public AssemblyCategoryRef assemblyCategoryRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public AssetRef getRef() {
        AssetRef ref = new AssetRef();
        ref.id = this.getId();
        ref.identifier = this.identifier;
        ref.facilityRef = this.locationInformation.facilityRef;
        ref.nomenclatureRef = this.nomenclatureRef;
        ref.riskFactor = this.additionalInformation != null ? this.additionalInformation.riskFactor : null;
        return ref;
    }
}
