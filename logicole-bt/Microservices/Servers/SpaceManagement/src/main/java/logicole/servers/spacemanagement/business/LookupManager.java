package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.lookupdata.AttributeType;
import logicole.common.datamodels.space.lookupdata.CleaningRequirement;
import logicole.common.datamodels.space.lookupdata.HazardType;
import logicole.common.datamodels.space.lookupdata.SpaceType;
import logicole.common.datamodels.space.lookupdata.ZoneType;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.dao.lookupdata.AttributeTypeDao;
import logicole.servers.spacemanagement.dao.lookupdata.CleaningRequirementDao;
import logicole.servers.spacemanagement.dao.lookupdata.HazardTypeDao;
import logicole.servers.spacemanagement.dao.lookupdata.SpaceTypeDao;
import logicole.servers.spacemanagement.dao.lookupdata.ZoneTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class LookupManager extends BaseManager {

    @Inject
    private AttributeTypeDao attributeTypeDao;
    @Inject
    private CleaningRequirementDao cleaningRequirementDao;
    @Inject
    private HazardTypeDao hazardTypeDao;
    @Inject
    private SpaceTypeDao spaceTypeDao;
    @Inject
    private ZoneTypeDao zoneTypeDao;

    public AttributeType getAttributeTypeById(String id) {
        return attributeTypeDao.findById(id);
    }

    public List<String> getAttributeTypeList() {
        List<? extends String> attributeTypeList = attributeTypeDao.getAttributeTypeList();
        return (List<String>) attributeTypeList;
    }

    public List<AttributeType> getAttributeTypeByType(String type) {
        List<? extends AttributeType> attributeTypes = attributeTypeDao.findByType(StringUtil.safeToUppercase(type));
        return (List<AttributeType>) attributeTypes;
    }

    public List<AttributeType> getAllAttributeType() {
        return attributeTypeDao.findAll();
    }

    public AttributeType createNewAttributeType(AttributeType attributeType) { return attributeTypeDao.insert(attributeType); }

    public AttributeType saveAttributeType(AttributeType attributeType) { return attributeTypeDao.update(attributeType); }

    public boolean deleteAttributeType(String id) {
        attributeTypeDao.deleteById(id);
        return true;
    }

    public CleaningRequirement getCleaningRequirementById(String id) {
        return cleaningRequirementDao.findById(id);
    }

    public CleaningRequirement createNewCleaningRequirement(CleaningRequirement cleaningRequirement) {
        return cleaningRequirementDao.insert(cleaningRequirement);
    }

    public CleaningRequirement saveCleaningRequirement(CleaningRequirement cleaningRequirement) {
        return cleaningRequirementDao.update(cleaningRequirement);
    }

    public boolean deleteCleaningRequirement(String id) {
        cleaningRequirementDao.deleteById(id);
        return true;
    }

    public List<CleaningRequirement> getAllCleaningRequirement() {
        return cleaningRequirementDao.findAll();
    }


    public HazardType getHazardTypeById(String id) {
        if (StringUtil.isEmptyOrNull(id))
            return null;
        return hazardTypeDao.findById(id);
    }

    public List<HazardType> getAllHazardType() {
        return hazardTypeDao.findAll();
    }

    public HazardType createNewHazardType(HazardType hazardType) {
        return hazardTypeDao.insert(hazardType);
    }

    public HazardType getHazardTypeByName(String name) {
        if (StringUtil.isEmptyOrNull(name))
            return null;
        return hazardTypeDao.findByName(name);
    }

    public HazardType saveHazardType(HazardType hazardType) {
        return hazardTypeDao.update(hazardType);
    }

    public boolean deleteHazardType(String id) {
        hazardTypeDao.deleteById(id);
        return true;
    }

    public List<SpaceType> getAllRoomType() {
        return spaceTypeDao.findAll();
    }

    public SpaceType getRoomTypeById(String id) {
        if (StringUtil.isEmptyOrNull(id))
            return null;
        return spaceTypeDao.findById(id);
    }

    public SpaceType getRoomTypeByName(String name) {
        if (StringUtil.isEmptyOrNull(name))
            return null;
        return spaceTypeDao.findByUniqueField("name", name);
    }

    public SpaceType createNewRoomType(SpaceType roomType) {
        return spaceTypeDao.insert(roomType);
    }

    public SpaceType saveRoomType(SpaceType roomType) {
        return spaceTypeDao.update(roomType);
    }

    public boolean deleteRoomType(String id) {
        spaceTypeDao.deleteById(id);
        return true;
    }

    public SpaceType getRoomTypeBySubtypeCode(String subtypeCode) {
        if (StringUtil.isEmptyOrNull(subtypeCode))
            return null;
        return spaceTypeDao.findByUniqueField("subtypes.code", subtypeCode);
    }

    public CleaningRequirement getCleaningRequirementByCode(String code) {
        if (StringUtil.isEmptyOrNull(code))
            return null;
        return cleaningRequirementDao.findByUniqueField("code", code);
    }

    public List<ZoneType> getAllZoneType() {
        return zoneTypeDao.findAll();
    }

    public ZoneType getZoneTypeByName(String name) {
        if (StringUtil.isEmptyOrNull(name))
            return null;
        return zoneTypeDao.findByName(name);
    }

    public ZoneType getZoneTypeById(String id) {
        if (StringUtil.isEmptyOrNull(id))
            return null;
        return zoneTypeDao.findById(id);
    }

    public ZoneType createNewZoneType(ZoneType zoneType) {
        return zoneTypeDao.insert(zoneType);
    }

    public ZoneType saveZoneType(ZoneType zoneType) {
        return zoneTypeDao.update(zoneType);
    }

    public boolean deleteZoneType(String id) {
        zoneTypeDao.deleteById(id);
        return true;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = cleaningRequirementDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} CleaningRequirement(s)", refObjectName, id, count);

                count = hazardTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} HazardType(s)", refObjectName, id, count);

                count = spaceTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} SpaceType(s)", refObjectName, id, count);

                count = zoneTypeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} ZoneType(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update SpaceManager data references", refObjectName);
                break;
        }
    }
}
