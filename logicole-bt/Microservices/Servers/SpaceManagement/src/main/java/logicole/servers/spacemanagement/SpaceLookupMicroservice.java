package logicole.servers.spacemanagement;

import logicole.apis.space.ILookupMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.space.lookupdata.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.LookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class SpaceLookupMicroservice extends Microservice implements ILookupMicroserviceApi {

    public SpaceLookupMicroservice() {
        super("Space Management Space Lookup");
    }

    @Inject
    private LookupManager lookupManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = lookupManager;
    }

    @Override
    public AttributeType getAttributeTypeById(String id) {
        return lookupManager.getAttributeTypeById(id);
    }

    @Override
    public List<String> getAttributeTypeList() { return lookupManager.getAttributeTypeList(); }

    @Override
    public List<AttributeType> getAttributeTypeByType(String type) {
        return lookupManager.getAttributeTypeByType(type);
    }

    @Override
    public List<AttributeType> getAllAttributeType() {
        return lookupManager.getAllAttributeType();
    }

    @Override
    public AttributeType createNewAttributeType(AttributeType attributeType) { return lookupManager.createNewAttributeType(attributeType); }

    @Override
    public AttributeType saveAttributeType(AttributeType attributeType) { return lookupManager.saveAttributeType(attributeType); }

    @Override
    public boolean deleteAttributeType(String id) { return lookupManager.deleteAttributeType(id); }

    @Override
    public CleaningRequirement getCleaningRequirementById(String id) {
        return lookupManager.getCleaningRequirementById(id);
    }

    @Override
    public List<CleaningRequirement> getAllCleaningRequirement() {
        return lookupManager.getAllCleaningRequirement();
    }

    @Override
    public CleaningRequirement createNewCleaningRequirement(CleaningRequirement cleaningRequirement) {
        return lookupManager.createNewCleaningRequirement(cleaningRequirement);
    }

    @Override
    public CleaningRequirement getCleaningRequirementByCode(String code) {
        return lookupManager.getCleaningRequirementByCode(code);
    }

    @Override
    public CleaningRequirement saveCleaningRequirement(CleaningRequirement cleaningRequirement) {
        return lookupManager.saveCleaningRequirement(cleaningRequirement);
    }

    @Override
    public boolean deleteCleaningRequirement(String id) {
        return lookupManager.deleteCleaningRequirement(id);
    }

    @Override
    public HazardType getHazardTypeById(String id) {
        return lookupManager.getHazardTypeById(id);
    }

    @Override
    public HazardType getHazardTypeByName( String name) {
        return lookupManager.getHazardTypeByName(name);
    }

    @Override
    public List<HazardType> getAllHazardType() {
        return lookupManager.getAllHazardType();
    }

    @Override
    public HazardType createNewHazardType(HazardType hazardType) {
        return lookupManager.createNewHazardType(hazardType);    }

    @Override
    public HazardType saveHazardType(HazardType hazardType) {
        return lookupManager.saveHazardType(hazardType);    }

    @Override
    public boolean deleteHazardType(String id)  {
        return lookupManager.deleteHazardType(id);
    }

    @Override
    public SpaceType getRoomTypeByName(String name) {
        return lookupManager.getRoomTypeByName(name);
    }

    @Override
    public SpaceType getRoomTypeById(String id) {
        return lookupManager.getRoomTypeById(id);
    }

    @Override
    public SpaceType getRoomTypeBySubtypeCode(String subtypeCode) {
        return lookupManager.getRoomTypeBySubtypeCode(subtypeCode);
    }

    @Override
    public List<SpaceType> getAllRoomType() {
        return lookupManager.getAllRoomType();
    }

    @Override
    public SpaceType createNewRoomType(SpaceType saveType) {
        return lookupManager.createNewRoomType(saveType);    }

    @Override
    public SpaceType saveRoomType(SpaceType spaceType) {
        return lookupManager.saveRoomType(spaceType);    }

    @Override
    public boolean deleteRoomType(String id) {
        return lookupManager.deleteRoomType(id);    }

    @Override
    public List<ZoneType> getAllZoneType() {
        return lookupManager.getAllZoneType();
    }

    @Override
    public ZoneType getZoneTypeById(String id) {
        return lookupManager.getZoneTypeById(id);
    }

    @Override
    public ZoneType createNewZoneType(ZoneType zoneType) {
        return lookupManager.createNewZoneType(zoneType);    }

    @Override
    public ZoneType getZoneTypeByName(String name) {
        return lookupManager.getZoneTypeByName(name);
    }

    @Override
    public ZoneType saveZoneType(ZoneType zoneType) {
        return lookupManager.saveZoneType(zoneType);    }

    @Override
    public boolean deleteZoneType(String id){
        return lookupManager.deleteZoneType(id);    }
}
