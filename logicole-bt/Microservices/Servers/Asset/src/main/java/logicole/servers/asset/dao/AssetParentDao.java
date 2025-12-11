package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssetParentDao extends BaseAssetDao<Asset> {

    private static final String COLLECTION_NAME = "Asset";

    private static final boolean ALLOW_DELETE = false;
    private static final String LOCATION_PATH = "locationInformation";
    private static final String FACILITY_ID = LOCATION_PATH + ".facilityRef.id";
    private static final String PARENT_ID = "parentAssetRef.id";
    private static final String MAINT_ON_PARENT = "maintenanceInformation.isMaintenancePerformedOnParentAsset";

    public AssetParentDao() {  super(Asset.class, COLLECTION_NAME, AssetRef.class, ALLOW_DELETE); }

    public List<Asset> findParentManagedChildAssets(List<String> parentAssetIds, String facilityId) {
        Query<Asset> query = getQuery();
        query.field(PARENT_ID).in(parentAssetIds);
        query.field(FACILITY_ID).equal(facilityId);
        query.field(MAINT_ON_PARENT).equal(true);

        return query.asList();
    }

}
