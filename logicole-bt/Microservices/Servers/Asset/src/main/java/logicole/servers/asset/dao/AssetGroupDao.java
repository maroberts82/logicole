package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssetGroupDao extends BaseAssetDao<AssetGroup> {

    private static final String COLLECTION_NAME = "AssetGroup";
    private static final boolean ALLOW_DELETE = true;

    private static final String ASSET_TYPE = "assetType";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_ID_FIELD = FACILITY_REF + ".id";
    private static final String NOMENCLATURE_REF = "nomenclatureRef";
    private static final String NOMENCLATURE_ID_FIELD = NOMENCLATURE_REF + ".id";
    private static final String ORGANIZATION_REF = "siteRef";
    private static final String ORGANIZATION_ID_FIELD = ORGANIZATION_REF + ".id";
    private static final String ID_FIELD = "_id";
    private static final String MANAGED_BY_REF = "managedByNodeRef";
    private static final String MANAGED_BY_REF_ID = MANAGED_BY_REF + ".id";
    private static final String INSTALLATION_REF = "installationRef";
    private static final String INSTALLATION_REF_ID = INSTALLATION_REF + ".id";
    private static final String INSTALLATION_SITE_REF = "installationSiteRef";
    private static final String INSTALLATION_SITE_REF_ID = INSTALLATION_SITE_REF + ".id";

    
    public AssetGroupDao() {  super(AssetGroup.class, COLLECTION_NAME, AssetGroupRef.class, ALLOW_DELETE); }

    public AssetGroupRef getAssetGroupRefById(String id) {
        Query<AssetGroup> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));
        return query.get().getRef();
    }

    public List<AssetGroup> getMedicalEquipmentAssetGroups() {
        Query<AssetGroup> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT);
        return query.asList();
    }

    public List<AssetGroup> getRealPropertyEquipmentAssetGroups(String nomenclatureId, String facilityId) {
        Query<AssetGroup> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.RPE.toString());
        query.field(NOMENCLATURE_ID_FIELD).equal(nomenclatureId);
        query.field(FACILITY_ID_FIELD).equal(facilityId);
        return query.asList();
    }

    public AssetGroup getAssetGroupById(String id) {
        Query<AssetGroup> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));
        return query.get();
    }

    public long getAssetGroupCountByUniqueIndex(AssetGroup assetGroup) {
        Query<AssetGroup> query = getQuery();
        query.field("assetGroupName").equalIgnoreCase(assetGroup.assetGroupName);
        query.field("facilityRef.id").equal(assetGroup.facilityRef.id);
        if (!StringUtil.isEmptyOrNull(assetGroup.getId()) ) {
            query.field(ID_FIELD).notEqual(assetGroup._id);
        }
        return query.count();
    }

    public List<AssetGroup> getAssetGroupsByFacilityId(String facilityId) {
        Query<AssetGroup> query = getQuery();
        query.field(FACILITY_ID_FIELD).equal(facilityId);
        return query.asList();
    }

    public List<AssetGroup> getAssetGroupsByInstallationId(String installationId) {
        Query<AssetGroup> query = getQuery();
        query.field("installationRef.id").equal(installationId);
        return query.asList();
    }

    public List<AssetGroup> getAssetGroupsByInstallationSiteId(String installationSiteId) {
        Query<AssetGroup> query = getQuery();
        query.field("installationSiteRef.id").equal(installationSiteId);
        return query.asList();
    }

    public List<AssetGroup> getAssetGroupsByNomenclatureId(String nomenclatureId) {
        Query<AssetGroup> query = getQuery();
        query.field(NOMENCLATURE_ID_FIELD).equal(nomenclatureId);
        return query.asList();
    }

    public List<AssetGroup> getAssetGroupsByOrganizationId(String organizationId) {
        Query<AssetGroup> query = getQuery();
        query.field(ORGANIZATION_ID_FIELD).equal(organizationId);
        return query.asList();
    }

    public Integer updateFacilityRef(FacilityRef facilityRef) {
        Query<AssetGroup> query = getQuery();
        query.field(FACILITY_ID_FIELD).equal(facilityRef.getId());
        UpdateOperations<AssetGroup> op = getDatabaseOperation();
        op.set(FACILITY_REF, facilityRef);
        return this.update(query, op);
    }

    public Integer updateInstallationRef(InstallationRef installationRef) {
        Query<AssetGroup> query = getQuery();
        query.field(INSTALLATION_REF_ID).equal(installationRef.getId());
        UpdateOperations<AssetGroup> op = getDatabaseOperation();
        op.set(INSTALLATION_REF, installationRef);
        return this.update(query, op);
    }

    public Integer updateInstallationSiteRef(SiteRef installationSiteRef) {
        Query<AssetGroup> query = getQuery();
        query.field(INSTALLATION_SITE_REF_ID).equal(installationSiteRef.getId());
        UpdateOperations<AssetGroup> op = getDatabaseOperation();
        op.set(INSTALLATION_SITE_REF, installationSiteRef);
        return this.update(query, op);
    }

    public Integer updateNomenclatureRef(NomenclatureRef nomenclatureRef) {
        Query<AssetGroup> query = getQuery();
        query.field(NOMENCLATURE_ID_FIELD).equal(nomenclatureRef.getId());
        UpdateOperations<AssetGroup> op = getDatabaseOperation();
        op.set(NOMENCLATURE_REF, nomenclatureRef);
        return this.update(query, op);
    }

    public Integer updateOrganizationRef(OrganizationRef organizationRef) {
        Query<AssetGroup> query = getQuery();
        query.field(MANAGED_BY_REF_ID).equal(organizationRef.getId());
        UpdateOperations<AssetGroup> op = getDatabaseOperation();
        op.set(MANAGED_BY_REF, organizationRef);
        return this.update(query, op);
    }

    public List<AssetGroup> getAssetGroupsByFacilityIdAndNomenclatureId(String facilityId, String nomenclatureId) {
        Query<AssetGroup> query = getQuery();
        query.field(FACILITY_ID_FIELD).equal(facilityId);
        query.field(NOMENCLATURE_ID_FIELD).equal(nomenclatureId);
        return query.asList();
    }
    
    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef managedBy) {
   	 	Query<AssetGroup> query = getQuery();
        query.field(FACILITY_ID_FIELD).equal(facilityId);
        UpdateOperations<AssetGroup> organizationRefOps = getDatabaseOperation();
        organizationRefOps.set(MANAGED_BY_REF, managedBy);
        return update(query, organizationRefOps);
   }
}
