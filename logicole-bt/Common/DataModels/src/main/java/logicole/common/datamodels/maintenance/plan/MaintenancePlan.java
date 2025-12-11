package logicole.common.datamodels.maintenance.plan;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.user.UserProfileRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenancePlan extends PersistedEntity implements IReferencedData {

    public NomenclatureRef nomenclatureRef;
    public AssetRef assetRef;
    public EMaintenanceResponsibility maintenanceResponsibility;
    public OrganizationRef managedByNodeRef;
    public ItemRef itemRef;
    public UserProfileRef createdByUserProfileRef;
    public List<MaintenanceInterval> maintenanceIntervals = new ArrayList<>();
    public UserProfileRef revisedByUserProfileRef;
    public boolean isAgencyLevel;
    public MedicalEquipmentMaintenanceProcedureSummary procedureSummary;
    // localProcedureSummary is only used to pass in the Local Procedure to be added and is not persisted
    @BsonIgnore
    public MedicalEquipmentMaintenanceProcedureSummary localProcedureSummary;
    public List<MedicalEquipmentMaintenanceProcedureSummary> localProcedureSummaries = new ArrayList<>();

    // TODO Update any queries where maintenanceProcedureRef is being used!!!
    public String dmlssMpId;
    public String dmlssMeId;

    @Override
    @BsonIgnore
    @JsonIgnore
    public MaintenancePlanRef getRef() {
        MaintenancePlanRef ref = new MaintenancePlanRef();
        ref.id = getId();
        ref.nomenclatureRef = this.nomenclatureRef;
        ref.assetRef = this.assetRef;
        ref.itemRef = this.itemRef;
        return ref;
    }

}
