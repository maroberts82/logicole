package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.ERiskLevel;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Nomenclature extends PersistedEntity implements IReferencedData {
    public EAssetType assetType;
    public Integer fsiNomenSerial;
    public OrganizationRef managedByNodeRef;
    public String nomenclatureCode;
    public String nomenclatureText;
    public String accountabilityCode;
    public String accountabilityDescription;
    public Boolean isMaintenanceRequired;
    public Integer lifeExpectancyYearsQty;
    public ERiskLevel riskLevel;
    public Boolean isActive;
    public String deviceDefinition;
    public NomenclatureClassNameRef nomenclatureClassNameRef;
    public FacilitySystemRef facilitySystemRef;
    public FacilitySubsystemRef facilitySubsystemRef;
    public AssemblyCategoryRef assemblyCategoryRef;
    @LcJsonFormatDate
    public Date updatedDateTime;
    public String updatedBy;
    public List<SpecialtyRef> specialtyRefs;
    public ModalityRef modalityRef = new ModalityRef();

    @Override
    @JsonIgnore
    @BsonIgnore
    public NomenclatureRef getRef() {
        return new NomenclatureRef(getId(), nomenclatureCode, nomenclatureText, managedByNodeRef);
    }

}
