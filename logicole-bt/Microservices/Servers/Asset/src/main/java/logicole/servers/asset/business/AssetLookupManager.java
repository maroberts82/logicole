package logicole.servers.asset.business;

import logicole.common.datamodels.asset.lookup.AuthoritativeSpaceEquipmentCriteria;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691Summary;
import logicole.common.datamodels.asset.lookup.SpaceEquipmentCriteria;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.servers.asset.dao.AuthoritativeSpaceEquipmentCriteriaDao;
import logicole.servers.asset.dao.MilitaryStandard1691Dao;
import logicole.servers.asset.dao.SpaceEquipmentCriteriaDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AssetLookupManager extends BaseAssetManager {

    @Inject
    private SpaceEquipmentCriteriaDao spaceEquipmentCriteriaDao;
    @Inject
    private MilitaryStandard1691Dao militaryStandard1691Dao;
    @Inject
    private AuthoritativeSpaceEquipmentCriteriaDao authoritativeSpaceEquipmentCriteriaDao;

    public List<AuthoritativeSpaceEquipmentCriteria> getAllAuthoritativeSpaceEquipmentCriteria() {
        return authoritativeSpaceEquipmentCriteriaDao.findAll();
    }

    public List<SpaceEquipmentCriteria> getAllSpaceEquipmentCriteria(OrganizationRef currentNodeRef) {
        return spaceEquipmentCriteriaDao.getAllSpaceEquipmentCriteriaInScope(currentNodeRef);
    }

    public SpaceEquipmentCriteria getSpaceEquipmentCriteriaById(String id) {
        return spaceEquipmentCriteriaDao.findById(id);
    }

    public List<SpaceEquipmentCriteria> getSpaceEquipmentRooms() {
        return spaceEquipmentCriteriaDao.findUniqueRooms();
    }

    public SpaceEquipmentCriteria addSpaceEquipmentCriteria(SpaceEquipmentCriteria sec) {
        return spaceEquipmentCriteriaDao.insert(sec);
    }

    public SpaceEquipmentCriteria updateSpaceEquipmentCriteria(SpaceEquipmentCriteria sec) {
        return spaceEquipmentCriteriaDao.update(sec);
    }

    public void deleteSpaceEquipmentCriteria(String secId) {
        SpaceEquipmentCriteria persistedSec = spaceEquipmentCriteriaDao.findById(secId);
        if (persistedSec != null) {
            spaceEquipmentCriteriaDao.delete(persistedSec);
        }
    }

    public SpaceEquipmentCriteria getSpaceEquipmentCriteriaByJsnAndRoomCode(String jsn, String roomCode) {
        return spaceEquipmentCriteriaDao.getSpaceEquipmentCriteriaByJsnAndRoomCode(jsn, roomCode);
    }

    public List<MilitaryStandard1691Summary> getAllMilitaryStandard1691() {
        return militaryStandard1691Dao.getAllMilitaryStandard1691();
    }

    public MilitaryStandard1691 getMilitaryStandard1691ById(String id) {
        return militaryStandard1691Dao.findById(id);
    }

    public MilitaryStandard1691 getMilitaryStandard1691ByJsn(String jsn) {
        return militaryStandard1691Dao.findByJsn(jsn);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = militaryStandard1691Dao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} MilitaryStandard1691(s)", refObjectName, id, count);

                count = spaceEquipmentCriteriaDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} SpaceEquipmentCriteria(s)", refObjectName, id, count);

                count = authoritativeSpaceEquipmentCriteriaDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} AuthoritativeSpaceEquipmentCriteria(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update data reference", refObjectName);
                break;
        }
    }
}
