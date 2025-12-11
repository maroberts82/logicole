package logicole.gateway.services.maintenance;

import logicole.apis.maintenance.IMaintenancePlanMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.EMaintenanceResponsibility;
import logicole.common.datamodels.maintenance.plan.MaintenanceInterval;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanUpdateWrapper;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.UnauthorizedException;
import logicole.common.general.security.SecurityConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.item.ItemService;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class MaintenancePlanService extends BaseGatewayService<IMaintenancePlanMicroserviceApi> {

    @Inject
    private AssetClassificationService assetClassificationService;
    @Inject
    private AssetService assetService;
    @Inject
    private ItemService itemService;
    @Inject
    private MaintenanceProcedureService maintenanceProcedureService;

    private static final Integer AGENCY_LEVEL = 100;
    private static final String NO_MAINTENANCE_PLAN_FOUND = "No Maintenance Plan found with id of %s";

    public MaintenancePlanService() {
        super("MaintenancePlan");
    }

    public MaintenancePlan findById(String id) {
        MaintenancePlan maintenancePlan = microservice.findById(id);
        if (null == maintenancePlan) {
            throw new ApplicationException(String.format(NO_MAINTENANCE_PLAN_FOUND, id));
        }
        validateMaintenancePlanUserAccess(maintenancePlan);
        return maintenancePlan;
    }

    private void validateMaintenancePlanUserAccess(@NotNull MaintenancePlan maintenancePlan) {
        String ancestry = currentUserBT.getCurrentUser().profile.currentNodeRef.ancestry;
        Integer level = currentUserBT.getCurrentUser().profile.nodeTypeRef.level;
        boolean isNotAllowedAccess;

        if (AGENCY_LEVEL.equals(level)) {
            isNotAllowedAccess = !isMDBUser() && !maintenancePlan.managedByNodeRef.ancestry.contains(currentUserBT.getCurrentNodeId());
        } else {
            isNotAllowedAccess = !isMDBUser() && !ancestry.contains(maintenancePlan.managedByNodeRef.id);
        }

        if (isNotAllowedAccess) {
            throw new UnauthorizedException("Unauthorized access");
        }
    }

    private boolean isMDBUser() {
        return Objects.equals(currentUserBT.getCurrentUser().profile.pkiDn, SecurityConstants.MDB_SPECIAL_USER_PROFILE_KEY);
    }

    public MaintenancePlan createMaintenancePlan(MaintenancePlan maintenancePlan) {
        populateItemRefIfNeeded(maintenancePlan);
        maintenancePlan.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
        Integer level = currentUserBT.getCurrentUser().profile.nodeTypeRef.level;

        if (AGENCY_LEVEL.equals(level)) {
            maintenancePlan.isAgencyLevel = true;
        }

        MaintenancePlan createdPlan = microservice.createMaintenancePlan(maintenancePlan);

        if (createdPlan.localProcedureSummary != null) {
            associateMaintenancePlanToMaintenanceProcedure(createdPlan.localProcedureSummary.id, createdPlan.getRef());
        }

        if (createdPlan.procedureSummary != null) {
            associateMaintenancePlanToMaintenanceProcedure(createdPlan.procedureSummary.id, createdPlan.getRef());
        }

        return createdPlan;
    }

    private void associateMaintenancePlanToMaintenanceProcedure(String maintenanceProcedureId,
                                                                MaintenancePlanRef maintenancePlanRef) {
        maintenanceProcedureService.associateMaintenancePlan(maintenanceProcedureId, maintenancePlanRef);
    }

    private void unassociateMaintenancePlanFromMaintenanceProcedure(String maintenanceProcedureId,
                                                                    MaintenancePlanRef maintenancePlanRef) {
        maintenanceProcedureService.unassociateMaintenancePlan(maintenanceProcedureId, maintenancePlanRef);
    }

    public MaintenancePlan updateMaintenancePlanDetail(MaintenancePlan maintenancePlan) {
        MaintenancePlanUpdateWrapper updateWrapper = microservice.updateMaintenancePlanDetail(maintenancePlan);
        updateProcedurePlanAssociations(maintenancePlan, updateWrapper.isLocalProcedureChanged, maintenancePlan.localProcedureSummary, updateWrapper.oldLocalProcedure);
        updateProcedurePlanAssociations(maintenancePlan, updateWrapper.isProcedureChanged, maintenancePlan.procedureSummary, updateWrapper.oldProcedure);
        return updateWrapper.maintenancePlan;
    }

    public MaintenancePlan updateSiteProcedureForAgencyPlan(MaintenancePlan maintenancePlan) {
        String ancestry = currentUserBT.getCurrentUser().profile.currentNodeRef.ancestry;
        MaintenancePlanUpdateWrapper updateWrapper = microservice.updateSiteProcedureForAgencyPlan(maintenancePlan, ancestry);
        updateProcedurePlanAssociations(maintenancePlan, updateWrapper.isLocalProcedureChanged, maintenancePlan.localProcedureSummary, updateWrapper.oldLocalProcedure);
        return updateWrapper.maintenancePlan;
    }

    private void updateProcedurePlanAssociations(MaintenancePlan maintenancePlan, boolean isChanged,
                                                 MedicalEquipmentMaintenanceProcedureSummary procedureSummary,
                                                 MedicalEquipmentMaintenanceProcedureSummary oldProcedure) {
        if (isChanged && procedureSummary != null && procedureSummary.id != null) {
            associateMaintenancePlanToMaintenanceProcedure(
                    procedureSummary.id,
                    maintenancePlan.getRef());
        }

        if (isChanged && oldProcedure != null && oldProcedure.id != null) {
            unassociateMaintenancePlanFromMaintenanceProcedure(
                    oldProcedure.id,
                    maintenancePlan.getRef());
        }
    }

    public List<MedicalEquipmentMaintenanceProcedureSummary> getMedicalEquipmentMaintenanceProcedureSummaries() {
        return maintenanceProcedureService.getMedicalEquipmentMaintenanceProcedureSummaries();
    }

    public List<MedicalEquipmentMaintenanceProcedureSummary> getAgencyMedicalEquipmentMaintenanceProcedureSummaries() {
        return maintenanceProcedureService.getAgencyMedicalEquipmentMaintenanceProcedureSummaries();
    }

    public MaintenancePlan cloneMaintenancePlan(String id) {
        Integer level = currentUserBT.getCurrentUser().profile.nodeTypeRef.level;
        return microservice.cloneMaintenancePlan(id, level);
    }

    private void populateItemRefIfNeeded(MaintenancePlan maintenancePlan) {
        if (assetRefIsPopulated(maintenancePlan) && !itemRefIsPopulated(maintenancePlan)) {
            Asset asset = assetService.getAssetById(maintenancePlan.assetRef.getId());
            if (asset != null && asset.itemRef != null && !StringUtil.isBlankOrNull(asset.itemRef.getId())) {
                maintenancePlan.itemRef = asset.itemRef;
            }
        }
    }

    private boolean assetRefIsPopulated(MaintenancePlan maintenancePlan) {
        return (maintenancePlan.assetRef != null && !StringUtil.isBlankOrNull(maintenancePlan.assetRef.getId()));
    }

    private boolean itemRefIsPopulated(MaintenancePlan maintenancePlan) {
        return (maintenancePlan.itemRef != null && !StringUtil.isBlankOrNull(maintenancePlan.itemRef.getId()));
    }

    public SearchResult<Nomenclature> getNomenclatures(SearchInput searchInput) {
        return assetClassificationService.getMedicalEquipmentNomenclatures(searchInput);
    }

    public SearchResult<Asset> getMedicalEquipmentAssets(SearchInput searchInput) {
        return assetService.getMedicalEquipmentAssets(searchInput);
    }

    public List<AssetRef> getMedicalAssetRefsByNomenclatureId(String nomenclatureId) {
        return assetService.getMedicalAssetRefsByNomenclatureId(nomenclatureId);
    }

    public SearchResult<MaintenancePlan> getMaintenancePlanSearchResults(SearchInput searchInput) {
        String ancestry = currentUserBT.getCurrentUser().profile.currentNodeRef.ancestry;
        Integer level = currentUserBT.getCurrentUser().profile.nodeTypeRef.level;
        return microservice.getMaintenancePlanSearchResults(searchInput, ancestry, level);
    }

    public List<EMaintenanceResponsibility> getMaintenanceResponsibilities() {
        return Arrays.asList(EMaintenanceResponsibility.values());
    }

    public Nomenclature getNomenclatureById(String nomenclatureId) {
        return assetClassificationService.getNomenclatureById(nomenclatureId);
    }

    public Nomenclature getNomenclatureByCode(String nomenclatureCode) {
        return assetClassificationService.getNomenclatureByCodeTypeAndOrg(nomenclatureCode, EAssetType.MEDICAL_EQUIPMENT.toString(),currentUserBT.getCurrentUser().profile.currentNodeRef);
    }

    public List<EMaintenanceIntervalType> getMaintenanceIntervalTypes() {
        return Arrays.asList(EMaintenanceIntervalType.values());
    }

    public List<MaintenanceInterval> getMaintenanceIntervals() {
        return microservice.getMaintenanceIntervals();
    }

    public MaintenancePlan deleteById(String id) {
        MaintenancePlan maintenancePlan = microservice.deleteById(id);

        if (maintenancePlan.procedureSummary != null && maintenancePlan.procedureSummary.id != null) {
            unassociateMaintenancePlanFromMaintenanceProcedure(
                    maintenancePlan.procedureSummary.id,
                    maintenancePlan.getRef());
        }

        if (maintenancePlan.localProcedureSummaries != null && !maintenancePlan.localProcedureSummaries.isEmpty()) {
            maintenancePlan.localProcedureSummaries
                    .forEach(localProcedureSummary -> unassociateMaintenancePlanFromMaintenanceProcedure(localProcedureSummary.id, maintenancePlan.getRef()));
        }

        return maintenancePlan;
    }

    public SearchResult<ItemRef> getItemRefs(SearchInput searchInput) {
        return itemService.getItemRefs(searchInput);
    }

    public ItemRef getItemRefForAsset(String assetId) {
        Asset asset = assetService.getAssetById(assetId);
        return asset != null ? asset.itemRef : null;
    }

    public List<MaintenancePlan> getMaintenancePlansForMaintenanceProcedure(String id) {
        return microservice.getMaintenancePlansForMaintenanceProcedure(id);
    }

    public void updateMaintenanceProcedureReferences(MaintenanceProcedure maintenanceProcedure) {
        microservice.updateMaintenanceProcedureReferences(maintenanceProcedure);
    }
}
