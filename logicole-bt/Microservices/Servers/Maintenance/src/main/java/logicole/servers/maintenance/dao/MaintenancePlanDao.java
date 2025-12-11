package logicole.servers.maintenance.dao;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MaintenancePlanDao extends BaseMaintenanceDao<MaintenancePlan> {

    private static final String COLLECTION_NAME = "MaintenancePlan";
    private static final boolean ALLOW_DELETE = false;
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";
    private static final String ASSET_REF_ID = "assetRef.id";
    private static final String NOMENCLATURE_REF_ID = "nomenclatureRef.id";
    private static final String NOMENCLATURE_REF = "nomenclatureRef";
    private static final String ASSET_REF = "assetRef";
    private static final String ITEM_REF = "itemRef";
    private static final String ITEM_REF_ID = "itemRef.id";
    private static final String CREATED_BY_USER_PROFILE_REF = "createdByUserProfileRef";
    private static final String CREATED_BY_USER_PROFILE_REF_ID = "createdByUserProfileRef.id";
    private static final String REVISED_BY_USER_PROFILE_REF = "revisedByUserProfileRef";
    private static final String REVISED_BY_USER_PROFILE_REF_ID = "revisedByUserProfileRef.id";
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String LOCAL_PROCEDURE_SUMMARIES = "localProcedureSummaries";
    private static final String LOCAL_PROCEDURE_SUMMARIES_ID = LOCAL_PROCEDURE_SUMMARIES + "._id";
    private static final String LOCAL_PROCEDURE_SUMMARIES_IDENTIFIER = LOCAL_PROCEDURE_SUMMARIES + ".procedureIdentifier";
    private static final String LOCAL_PROCEDURE_SUMMARIES_MATCH = LOCAL_PROCEDURE_SUMMARIES + ".$";
    private static final String PROCEDURE_SUMMARY = "procedureSummary";
    private static final String PROCEDURE_SUMMARY_ID = PROCEDURE_SUMMARY + "._id";
    private static final String PROCEDURE_SUMMARY_IDENTIFIER = PROCEDURE_SUMMARY + ".procedureIdentifier";

    public MaintenancePlanDao() {
        super(MaintenancePlan.class, COLLECTION_NAME, MaintenancePlanRef.class, ALLOW_DELETE);
    }

    public boolean isMaintenancePlanDefined(MaintenancePlan maintenancePlan) {
        String currentNodeId = maintenancePlan.managedByNodeRef.id;
        String nomenclatureId = maintenancePlan.nomenclatureRef.id;
        String itemId = maintenancePlan.itemRef != null ? maintenancePlan.itemRef.id : null;
        String assetId = maintenancePlan.assetRef != null ? maintenancePlan.assetRef.getId() : null;

        Query<MaintenancePlan> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(MANAGED_BY_NODE_REF_ID).contains(currentNodeId);
        query.field(NOMENCLATURE_REF_ID).equal(nomenclatureId);

        if (assetId != null) {
            query.field(ASSET_REF_ID).equal(assetId);
        } else {
            query.field(ASSET_REF_ID).doesNotExist();
        }

        if (itemId != null) {
            query.field(ITEM_REF_ID).equal(itemId);
        } else {
            query.field(ITEM_REF_ID).doesNotExist();
        }

        return query.count() > 0;
    }


    public int updateNomenclatureRef(NomenclatureRef nomenclatureRef) {
        Query<MaintenancePlan> query = getQuery();
        query.field(NOMENCLATURE_REF_ID).equal(nomenclatureRef.getId());
        UpdateOperations<MaintenancePlan> op = getDatabaseOperation();
        op.set(NOMENCLATURE_REF, nomenclatureRef);
        return update(query, op);
    }

    public int updateAssetRef(AssetRef assetRef) {
        return updateAssetRef(assetRef, EDataReferenceEventType.UPDATE);
    }

    public int deleteAssetRef(AssetRef assetRef) {
        return updateAssetRef(assetRef, EDataReferenceEventType.DELETE);
    }

    private int updateAssetRef(AssetRef assetRef,
                               EDataReferenceEventType dataReferenceEventType) {
        Query<MaintenancePlan> query = getQuery();
        query.field(ASSET_REF_ID).equal(assetRef.getId());
        UpdateOperations<MaintenancePlan> op = getDatabaseOperation();

        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            op.set(ASSET_REF, null);
        } else {
            op.set(ASSET_REF, assetRef);
        }
        return update(query, op);
    }

    public int updateManagedByOrgRef(OrganizationRef organizationRef) {
        Query<MaintenancePlan> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(organizationRef.getId());
        UpdateOperations<MaintenancePlan> op = getDatabaseOperation();
        op.set(MANAGED_BY_NODE_REF, organizationRef);
        return update(query, op);
    }

    public int updateItemRef(ItemRef itemRef) {
        Query<MaintenancePlan> query = getQuery();
        query.field(ITEM_REF_ID).equal(itemRef.getId());
        UpdateOperations<MaintenancePlan> op = getDatabaseOperation();
        op.set(ITEM_REF, itemRef);
        return update(query, op);
    }

    public int updateCreatedByUserProfileRef(UserProfileRef userProfileRef) {
        Query<MaintenancePlan> query = getQuery();
        query.field(CREATED_BY_USER_PROFILE_REF_ID).equal(userProfileRef.getId());
        UpdateOperations<MaintenancePlan> op = getDatabaseOperation();
        op.set(CREATED_BY_USER_PROFILE_REF, userProfileRef);
        return update(query, op);
    }

    public int updateRevisedByUserProfileRef(UserProfileRef userProfileRef) {
        Query<MaintenancePlan> query = getQuery();
        query.field(REVISED_BY_USER_PROFILE_REF_ID).equal(userProfileRef.getId());
        UpdateOperations<MaintenancePlan> op = getDatabaseOperation();
        op.set(REVISED_BY_USER_PROFILE_REF, userProfileRef);
        return update(query, op);
    }

    public List<MaintenancePlan> getMaintenancePlansForMaintenanceProcedure(String id) {
        Query<MaintenancePlan> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.or(
                query.field(LOCAL_PROCEDURE_SUMMARIES_ID).equal(id),
                query.field(PROCEDURE_SUMMARY_ID).equal(id)
        );
        return query.asList();
    }

    public void updateLocalProcedureVersion(MaintenanceProcedure maintenanceProcedure) {
        updateProcedureWithNewVersion(LOCAL_PROCEDURE_SUMMARIES_IDENTIFIER, LOCAL_PROCEDURE_SUMMARIES_MATCH, maintenanceProcedure);
    }

    private void updateProcedureWithNewVersion(String filter, String field, MaintenanceProcedure maintenanceProcedure) {
        Query<MaintenancePlan> query = getQuery();
        query.field(filter).equal(maintenanceProcedure.procedureIdentifier);
        UpdateOperations<MaintenancePlan> updateOperations = getDatabaseOperation();
        updateOperations.set(field, maintenanceProcedure.getSummary());
        update(query, updateOperations);
    }

    public void updateProcedureVersion(MaintenanceProcedure maintenanceProcedure) {
        updateProcedureWithNewVersion(PROCEDURE_SUMMARY_IDENTIFIER, PROCEDURE_SUMMARY, maintenanceProcedure);
    }
}
