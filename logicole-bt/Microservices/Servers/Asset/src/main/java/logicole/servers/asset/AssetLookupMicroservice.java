package logicole.servers.asset;

import logicole.apis.asset.IAssetLookupMicroserviceApi;
import logicole.common.datamodels.asset.lookup.AuthoritativeSpaceEquipmentCriteria;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691Summary;
import logicole.common.datamodels.asset.lookup.SpaceEquipmentCriteria;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AssetLookupMicroservice extends Microservice implements IAssetLookupMicroserviceApi {

    @Inject
    private AssetLookupManager assetLookupManager;

    public AssetLookupMicroservice() {
        super("Asset Lookup");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = assetLookupManager;
    }

    @Override
    public List<AuthoritativeSpaceEquipmentCriteria> getAllAuthoritativeSpaceEquipmentCriteria() {
        return assetLookupManager.getAllAuthoritativeSpaceEquipmentCriteria();
    }

    @Override
    public List<SpaceEquipmentCriteria> getAllSpaceEquipmentCriteria(OrganizationRef currentNodeRef) {
        return assetLookupManager.getAllSpaceEquipmentCriteria(currentNodeRef);
    }

    @Override
    public SpaceEquipmentCriteria getSpaceEquipmentCriteriaById(String id) {
        return assetLookupManager.getSpaceEquipmentCriteriaById(id);
    }

    @Override
    public List<SpaceEquipmentCriteria> getSpaceEquipmentRooms() {
        return assetLookupManager.getSpaceEquipmentRooms();
    }

    @Override
    public SpaceEquipmentCriteria addSpaceEquipmentCriteria(SpaceEquipmentCriteria sec) {
        return assetLookupManager.addSpaceEquipmentCriteria(sec);
    }

    @Override
    public SpaceEquipmentCriteria updateSpaceEquipmentCriteria(SpaceEquipmentCriteria sec) {
        return assetLookupManager.updateSpaceEquipmentCriteria(sec);
    }

    @Override
    public void deleteSpaceEquipmentCriteria(String secId) {
        assetLookupManager.deleteSpaceEquipmentCriteria(secId);
    }

    @Override
    public SpaceEquipmentCriteria getSpaceEquipmentCriteriaByJsnAndRoomCode(String jsn, String roomCode) {
        return assetLookupManager.getSpaceEquipmentCriteriaByJsnAndRoomCode(jsn, roomCode);
    }

    @Override
    public List<MilitaryStandard1691Summary> getAllMilitaryStandard1691() {
        return assetLookupManager.getAllMilitaryStandard1691();
    }

    @Override
    public MilitaryStandard1691 getMilitaryStandard1691ById(@NotNull @QueryParam("id") String id) {
        return assetLookupManager.getMilitaryStandard1691ById(id);
    }

    @Override
    public MilitaryStandard1691 getMilitaryStandard1691ByJsn(@NotNull @QueryParam("jsn") String jsn) {
        return assetLookupManager.getMilitaryStandard1691ByJsn(jsn);
    }
}
