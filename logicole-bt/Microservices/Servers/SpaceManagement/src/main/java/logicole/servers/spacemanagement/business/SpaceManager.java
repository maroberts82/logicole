package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.AuditSearch;
import logicole.common.datamodels.space.BulkDataFieldUpdate;
import logicole.common.datamodels.space.BulkFieldUpdateValue;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanDiscrepancy;
import logicole.common.datamodels.space.FloorPlanLegendEntry;
import logicole.common.datamodels.space.FloorRef;
import logicole.common.datamodels.space.Occupant;
import logicole.common.datamodels.space.OccupantRef;
import logicole.common.datamodels.space.OccupantSummary;
import logicole.common.datamodels.space.RoomAdditional;
import logicole.common.datamodels.space.RoomAttribute;
import logicole.common.datamodels.space.RoomAttributeBulkUpdates;
import logicole.common.datamodels.space.RoomAttributeUpdate;
import logicole.common.datamodels.space.RoomAudit;
import logicole.common.datamodels.space.RoomAuditDataBulkUpdate;
import logicole.common.datamodels.space.RoomBulkMultiUpdate;
import logicole.common.datamodels.space.RoomClassification;
import logicole.common.datamodels.space.RoomCleaningRequirement;
import logicole.common.datamodels.space.RoomCommunication;
import logicole.common.datamodels.space.RoomDataDrop;
import logicole.common.datamodels.space.RoomHazard;
import logicole.common.datamodels.space.RoomHazardBulkUpdates;
import logicole.common.datamodels.space.RoomHazardUpdate;
import logicole.common.datamodels.space.RoomHeader;
import logicole.common.datamodels.space.RoomMeasurement;
import logicole.common.datamodels.space.RoomOccupancy;
import logicole.common.datamodels.space.RoomOccupancyBulkUpdates;
import logicole.common.datamodels.space.RoomOccupancyUpdate;
import logicole.common.datamodels.space.RoomPhone;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.RoomTypeAndCodeBulkUpdate;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.SpaceDashboardInfo;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileImport;
import logicole.common.datamodels.space.cobie.staging.COBieFloorImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieSpaceImportSummary;
import logicole.common.datamodels.space.cobie.staging.COBieZoneImportSummary;
import logicole.common.datamodels.space.lookupdata.AttributeType;
import logicole.common.datamodels.space.lookupdata.AttributeTypeRef;
import logicole.common.datamodels.space.lookupdata.CleaningRequirement;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;
import logicole.common.datamodels.space.lookupdata.HazardType;
import logicole.common.datamodels.space.lookupdata.HazardTypeRef;
import logicole.common.datamodels.space.lookupdata.SpaceCode;
import logicole.common.datamodels.space.lookupdata.SpaceType;
import logicole.common.datamodels.space.lookupdata.SpaceTypeRef;
import logicole.common.datamodels.space.lookupdata.ZoneType;
import logicole.common.datamodels.space.lookupdata.ZoneTypeRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.CustomFieldUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.spacemanagement.dao.ConfigurationDao;
import logicole.servers.spacemanagement.dao.CustomFieldDao;
import logicole.servers.spacemanagement.dao.FloorDao;
import logicole.servers.spacemanagement.dao.FloorPlanDiscrepancyDao;
import logicole.servers.spacemanagement.dao.OccupantDao;
import logicole.servers.spacemanagement.dao.RoomDao;
import logicole.servers.spacemanagement.dao.ZoneDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import logicole.servers.spacemanagement.dao.lookupdata.AttributeTypeDao;
import logicole.servers.spacemanagement.dao.lookupdata.HazardTypeDao;
import logicole.servers.spacemanagement.dao.lookupdata.SpaceTypeDao;
import logicole.servers.spacemanagement.dao.lookupdata.ZoneTypeDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.EmptyStackException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@ApplicationScoped
public class SpaceManager extends BaseManager {

    private static final String SPACE_CUSTOMIZABLE_TYPE_ID = "5fc6a79b3935a09a13d4c64d";
    private static final String STR_ERR_FLOOR_NOT_EXISTS = "The floor doesn't exist.";
    private static final String STR_ERR_ROOM_NOT_EXISTS = "The room doesn't exist.";
    private static final  String STR_ERR_ZONE_NOT_EXISTS = "The zone doesn't exist.";
    private static final  String STR_ERR_ROOM_TYPE_NOT_EXISTS = "The room type doesn't exist.";
    private static final  String STR_ERR_CLEAN_REQIREMENT_NOT_EXISTS = "The room cleaning requirement doesn't exist.";
    private static final  String STR_ERR_DMIS_NOT_EXISTS = "The DMIS code doesn't exist.";
    private static final  String STR_ERR_CURRENT_ROOM_TYPE_NOT_EXISTS = "The current room type or code doesn't exist.";
    private static final  String STR_ERR_DESIGN_ROOM_TYPE_NOT_EXISTS = "The design room type or code doesn't exist.";
    private static final  String STR_ERR_ZONE_TYPE_ALREADY_EXISTS = "A zone with this name and type already exists.";
    private static final  String SEARCH_RESULT_LIMIT = "searchResultLimit";

    @Inject
    private FloorDao floorDao;
    @Inject
    private RoomDao roomDao;
    @Inject
    private OccupantDao occupantDao;
    @Inject
    private SpaceTypeDao spaceTypeDao;
    @Inject
    private FloorPlanDiscrepancyDao floorPlanDiscrepancyDao;
    @Inject
    private CustomFieldDao customFieldDao;
    @Inject
    private CustomFieldUtil customFieldUtil;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private AttributeTypeDao attributeTypeDao;
    @Inject
    private HazardTypeDao hazardTypeDao;

    @Inject
    private LookupManager lookUpManager;

    @Inject
    private ConfigurationDao configurationDao;

    @Inject
    private ZoneDao zoneDao;
    @Inject
    private ZoneTypeDao zoneTypeDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;

    @Inject
    private SearchHelper searchHelper;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = floorDao;
    }

    public Floor getFloorById(String id) {
        return floorDao.findById(id);
    }

    public List<Floor> getFloorsByFacilityId(String facilityId) {
        return floorDao.findFloorsByFacilityId(facilityId);
    }

    public Floor deleteFloorById(String floorId) {
        Floor floor = getFloorById(floorId);
        floorDao.delete(floor);
        return floor;
    }

    public Floor addFloor(Floor floorToAdd) {
         return floorDao.insert(floorToAdd);
    }

    public Occupant getOccupantById(String id) {
        return occupantDao.findById(id);
    }

    public Space getRoomById(String id) {
        return roomDao.findById(id);
    }

    public List<Space> getRoomsById(List<SpaceRef> list){
        List<String> idList = new ArrayList<>();
        List<Space> result = new ArrayList<>();
        if(list.size() > 0) {
            list.forEach((record) -> {
                idList.add(record.id);
             });
            result = roomDao.findByIds(idList);
        }
        return result;

    }

    public List<Zone> getZonesByIds(List<String> zoneIds) {
        return zoneDao.getZonesByIds(zoneIds);
    }

    public List<Space> getRoomsByFacilityIds(List<String> facilityIds) {
        return roomDao.findRoomsByFacilityIds(facilityIds);
    }

    public long getRoomStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return roomDao.getRoomStatusCountByFacilityId(facilityId, isActive);
    }

    public List<Zone> getZonesByFacilityIds(List<String> facilityIds) {
        return zoneDao.findZonesByFacilityIds(facilityIds);
    }

    public Space getRoomByRoomNumber(String facilityId, String roomNumber) {
        List<Space> spaces = roomDao.findRoomsByFacilityId(facilityId);
        if (spaces != null && !ListUtil.isEmpty(spaces)) {
            for (Space space : spaces) {
            	if (space.identifier != null && space.identifier.equalsIgnoreCase(roomNumber)) {
            		return space;
            	}
            }
        }

        throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
    }

    public Occupant getOccupantByCustomerIdAndManagedByNode(String customerId, String managedByNodeId) {
        return occupantDao.findByCustomerIdAndManagedByNode(customerId, managedByNodeId);
    }

    public List<Occupant> getOccupantsByDepartmentIdAndSite(String departmentId, String siteId) {
        return occupantDao.findByDepartmentIdAndSite(departmentId, siteId);
    }

    public SearchResult<Occupant> aggregateSearchOccupant(SearchInput searchInput) {
        SearchResult<Occupant> searchResult = new SearchResult<>();
        if ( StringUtil.isEmptyOrNull( searchInput.searchText) )
            return searchResult;

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("occupantTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("occupantTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("occupantTextSearchFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(SEARCH_RESULT_LIMIT));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("occupantTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("occupantTextSearchSortFields"));

        List<Document> rtnDocs = occupantDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Occupant.class, searchResult);

        return searchResult;
    }

	public ESearchEngine getOccupantSearchEngine() {
		return searchHelper.getSearchEngine(getConfigValue("occupantSearchEngine"));
	}

    public List<Space> getRoomsByOccupantId(String occupantId) {
        return roomDao.findRoomsByOccupantId(occupantId);
    }

    public List<Space> getRoomsByOccupantIds(List <String> occupantIds) {
        return roomDao.findRoomsByOccupantIds(occupantIds);
    }

    public List<Space> getRoomsByFacilityId(String facilityId) {
        return roomDao.findRoomsByFacilityId(facilityId);
    }

    public List<Space> getRoomsByFloorId(String floorId) {
        return roomDao.findRoomsByFloorId(floorId);
    }

    public List<OccupantSummary> getOccupantsByRoomId(String roomId) {
        List<OccupantSummary> occupantSummaries = new ArrayList<>();
        Space space = roomDao.findById(roomId);

        if (space != null && !ListUtil.isEmpty(space.occupants)) {
            List<String> occupantIds = space.occupants.stream().map(occupancy -> occupancy.occupantRef.id).collect(Collectors.toList());
            List<Occupant> occupants = occupantDao.findByIds(occupantIds);

            if (!ListUtil.isEmpty(occupants)) {
                for (Occupant occupant : occupants) {
                    OccupantSummary occupantSummary = buildOccupantSummary(occupant, space);
                    occupantSummaries.add(occupantSummary);
                }
            }
        }
        return occupantSummaries;
    }

    public List<OccupantSummary> getOccupantsByRoomIds(List<String> roomIdList) {
        List<OccupantSummary> occupantSummaries = new ArrayList<>();
        List<Space> spaces = getRoomsByIds(roomIdList);

        if (spaces != null && !ListUtil.isEmpty(spaces)) {
            for (Space space : spaces) {
                if (!ListUtil.isEmpty(space.occupants)) {

                    List<String> occupantIds = new ArrayList<>();
                    for (RoomOccupancy occupancy : space.occupants) {
                        String id = occupancy.occupantRef.id;
                        if (occupancy.isPrimary) {
                            occupantIds.add(id);
                        }
                    }

                    List<Occupant> occupants = occupantDao.findByIds(occupantIds);

                    if (!ListUtil.isEmpty(occupants)) {
                        for (Occupant occupant : occupants) {
                            OccupantSummary occupantSummary = buildOccupantSummary(occupant, space);

                            boolean needsAdded = true;
                            for (OccupantSummary occupantSummary1 : occupantSummaries) {
                                if (occupantSummary1.occupantId.equals(occupantSummary.occupantId)) {
                                    needsAdded = false;
                                    break;
                                }
                            }

                            if (needsAdded) {
                                occupantSummaries.add(occupantSummary);
                            }
                        }
                    }
                }
            }
        }

        return occupantSummaries;
    }

    public Space createRoom(Space space) {
        // If new room is created, discrepancies need to be rerun
        if (space.floorRef != null){
            markDiscrepanciesNotCurrent(space.floorRef.id);
        }

    	return roomDao.insert(space);
    }

    public Occupant createOccupant(Occupant occupant) {
        return occupantDao.insert(occupant);
    }

    public Occupant deleteOccupantById(String occupantId) {
        Occupant occupant = getOccupantById(occupantId);
        occupantDao.delete(occupant);
        return occupant;
    }

	public Floor updateFloor(Floor floorToUpdate) {
        return this.floorDao.save(floorToUpdate);
    }

    public Occupant updateOccupant(Occupant occupant) {
        return occupantDao.update(occupant);
    }

    public Space updateRoom(Space space) {
        return roomDao.update(space);
    }

    public Space updateRoomAdditional(RoomAdditional roomAdditional) {
        Space space = getRoomById(roomAdditional.roomId);

        space.isVacant = roomAdditional.isVacant;
        space.signageName = roomAdditional.signageName;
        space.tagRefList = roomAdditional.tagRefList;

        updateRoom(space);
        return space;
    }

    public Space updateRoomAttributes(String roomId, List<RoomAttribute> roomAttribute) {
        Space space = getRoomById(roomId);
        if (space == null) {
            logger.error(STR_ERR_ROOM_NOT_EXISTS);
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
        }

        if (!ListUtil.isEmpty(roomAttribute)) {
            space.attributes = roomAttribute;
        } else {
            space.attributes = null;
        }
        space = updateRoom(space);
        return space;
    }

    public Space updateRoomAudit(RoomAudit roomAudit) {
        Space space = getRoomById(roomAudit.roomId);

        space.lastAuditDate = roomAudit.lastAuditDate;
        space.lastAuditBy = roomAudit.lastAuditBy;

        updateRoom(space);
        return space;
    }

    public Space updateRoomClassification(RoomClassification roomClassification) {
        Space space = getRoomById(roomClassification.roomId);

        space.currentSpaceTypeRef = roomClassification.currentSpaceTypeRef;
        space.currentCode = roomClassification.currentCode;
        space.designSpaceTypeRef = roomClassification.designSpaceTypeRef;
        space.designCode = roomClassification.designCode;
        space.dmisIdRef = roomClassification.dmisIdRef;
        space.categoryCodeRef = roomClassification.categoryCodeRef;

        updateRoom(space);
        return space;
    }

    public Space updateRoomCleaningRequirement(String roomId, RoomCleaningRequirement roomCleaningRequirement) {
        Space space = getRoomById(roomId);
        space.cleaningReq = roomCleaningRequirement;
        updateRoom(space);
        return space;
    }

    public Space updateRoomHeader(RoomHeader roomHeader) {
        Space space = getRoomById(roomHeader.roomId);

        // If room number is updated, discrepancies need to be rerun
        if (!space.identifier.equals(roomHeader.identifier) && space.floorRef != null) {
            markDiscrepanciesNotCurrent(space.floorRef.id);
        }

        space.localName = roomHeader.localName;
        space.identifier = roomHeader.identifier;
        space.localNumber = roomHeader.localNumber;
        space.floorRef = roomHeader.floorRef;
        space.facilityRef = roomHeader.facilityRef;
        space.zoneRefs = roomHeader.zoneRefs;
        space.isRecordActive = roomHeader.isRecordActive;

        updateRoom(space);
        return space;
    }

    public Space updateRoomOccupancy(String roomId, List<OccupantSummary> occupants) {
        List<RoomOccupancy> roomOccupancy = new ArrayList<>();
        Space space = roomDao.findById(roomId);
        if (!ListUtil.isEmpty(occupants)) {
            for (OccupantSummary ros : occupants) {
                // Calculate sharedRoomSize
                ros.sharedRoomSize = (space.measurement.size * (ros.sharedSpace / 100));

                RoomOccupancy ro = new RoomOccupancy();

                // Get the occupantRef from Occupant
                Occupant oc = occupantDao.findById(ros.occupantId);
                ro.occupantRef = (OccupantRef) oc.getRef();
                ro.sharedSpace = ros.sharedSpace;
                ro.isPrimary = ros.isPrimary;
                roomOccupancy.add(ro);
            }
            space.occupants = roomOccupancy;
        } else {
            space.occupants = null;
        }
        updateRoom(space);
        return space;
    }

    public Space updateRoomMeasurement(String roomId, RoomMeasurement roomMeasurement) {
        Space space = getRoomById(roomId);

        // If room area or perimeter is updated, discrepancies need to be rerun
        if ((!space.measurement.size.equals(roomMeasurement.size) ||
                !space.measurement.sizeUnit.equals(roomMeasurement.sizeUnit) ||
                !space.measurement.perimeter.equals(roomMeasurement.perimeter) ||
                !space.measurement.perimeterUnit.equals(roomMeasurement.perimeterUnit)) &&
                space.floorRef != null) {
            markDiscrepanciesNotCurrent(space.floorRef.id);
        }

        space.measurement = roomMeasurement;
        updateRoom(space);
        return space;
    }

    private RoomOccupancy findRoomOccupancy(String occupantId, List<RoomOccupancy> occupants) {
        RoomOccupancy roomOccupancy = null;
        if (!ListUtil.isEmpty(occupants)) {
            Predicate<RoomOccupancy> idFilter = ro -> ro.occupantRef.id.equals(occupantId);
            Optional<RoomOccupancy> roomOccupancyInfo = occupants.stream().filter(idFilter).findAny();

            if (roomOccupancyInfo.isPresent()) {
                roomOccupancy = roomOccupancyInfo.get();
            }
        }
        return roomOccupancy;
    }

    public Space updateRoomHazards(String roomId, List<RoomHazard> roomHazards) {
        Space space = getRoomById(roomId);
		if (space == null) {
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
		}

		if ( !ListUtil.isEmpty (roomHazards) ) {
			List<RoomHazard> newHazards = new ArrayList<>();
	        List<HazardType> hazardTypes = lookUpManager.getAllHazardType();

	        HazardTypeRef foundHazardRef;
			for (RoomHazard hazard : roomHazards ) {
				foundHazardRef = findHazardTypeRef(hazardTypes, hazard.hazardTypeRef.id, hazard.hazardTypeRef.name);
				if ( foundHazardRef != null ) {
					hazard.hazardTypeRef = foundHazardRef;
					newHazards.add(hazard);
				}
			}
			space.hazards = newHazards;
        } else {
			space.hazards = null;
		}
        space = updateRoom(space);
        return space;
    }

    private HazardTypeRef findHazardTypeRef(List<HazardType> hazardTypes, String hazardId, String hazardName) {
        for (HazardType hazardType : hazardTypes) {
            if (hazardType.getId().equals(hazardId) || hazardType.name.equalsIgnoreCase(hazardName))
                return (HazardTypeRef) hazardType.getRef();
        }

        return null;
    }

    public Space updateRoomCommunication(RoomCommunication roomCommunication) {
        Space space = getRoomById(roomCommunication.roomId);
		if (space == null) {
			logger.error(STR_ERR_ROOM_NOT_EXISTS);
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
		}

		if ( !ListUtil.isEmpty (roomCommunication.phones) ) {
			for (RoomPhone phone : roomCommunication.phones ) {
			    if (phone == null || StringUtil.isEmptyOrNull(phone.phoneExtension)  && StringUtil.isEmptyOrNull(phone.jackId)){
			        throw new ApplicationException("At least one field is required on each communication record.");
                }
             }
			 space.phones = roomCommunication.phones;
        } else {
			space.phones = null;
		}
		
        return roomDao.update(space);
    }

	public Space updateRoomDataDrops(String roomId, List<RoomDataDrop> roomDataDrops) {
        Space space = getRoomById(roomId);
        if (space == null) {
            logger.error(STR_ERR_ROOM_NOT_EXISTS);
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
        }

        space.dataDrops = roomDataDrops;
        return roomDao.update(space);
    }

    public Boolean updateRoomActive(String roomId, Boolean isActive) {
        Space space = getRoomById(roomId);
        if (space == null) {
            logger.error(STR_ERR_ROOM_NOT_EXISTS);
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
        }

        if ( space.isRecordActive != isActive ) {
            // If room is set active or inactive, discrepancies need to be rerun
            if (space.floorRef != null) {
                markDiscrepanciesNotCurrent(space.floorRef.id);
            }

            space.isRecordActive = isActive;
            space = roomDao.update(space);
        }

        return space.isRecordActive;
    }

	public Space saveRoomNote(String roomId, Note note) {
		Space space = getRoomById(roomId);
		if (space == null) {
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
		}

		if (!StringUtil.isBlankOrNull(note.noteText)) {
			addOrUpdateNote(space.notes, note);
			space = updateRoom(space);
		}

        return space;
    }

    public Space deleteRoomNote(String roomId, String noteId) {
        Space space = getRoomById(roomId);
        if (space == null) {
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
        }

        removeNote(space.notes, noteId);
        space = updateRoom(space);

        return space;
    }

    public List<Space> findRoomsByFacilityIdAndZoneId(String facilityId, String zoneId) {
        return roomDao.findRoomsByFacilityIdAndZoneId(facilityId, zoneId);
    }

    private void addOrUpdateNote(List<Note> notes, Note note) {
        boolean noteExists = false;

        if (null != note.noteId) {
            for (Note rNote : notes) {
                if (note.noteId.equals(rNote.noteId)) {
                    rNote.noteText = note.noteText;
                    rNote.section = note.section;
                    rNote.firstName = note.firstName;
                    rNote.lastName = note.lastName;
                    rNote.userId = note.userId;
                    rNote.dateModified = new Date();
                    noteExists = true;
                    break;
                }
            }
        }

        if (!noteExists) {
            note.noteId = stringUtil.getUUID();
            note.dateCreated = new Date();
            notes.add(note);
        }
    }

    private void removeNote(List<Note> notes, String noteId) {
        for (Note note : notes) {
            if (noteId.equals(note.noteId) || note.noteText.equalsIgnoreCase(noteId)) {
                notes.remove(note);
                break;
            }
        }
    }

    public Attachment saveRoomAttachment(String roomId, Attachment attachmentToSave) {
        Space space = getRoomById(roomId);
        if (space == null) {
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
        }
        boolean attachmentFound = false;
        for (int i = 0; i < space.attachments.size(); i++) {
            if (attachmentToSave.fileRef.fileId.equals(space.attachments.get(i).fileRef.fileId)) {
                space.attachments.set(i, attachmentToSave);
                attachmentFound = true;
                break;
            }
        }
        if (!attachmentFound) {
            space.attachments.add(attachmentToSave);
        }
        updateRoom(space);

        return attachmentToSave;
    }

    public boolean removeRoomAttachment(String roomId, String fileId) {
        Space space = getRoomById(roomId);
        if (space == null) {
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
        }

        boolean attachmentFound = false;
        for (int i = 0; i < space.attachments.size(); i++) {
            if (fileId.equals(space.attachments.get(i).fileRef.fileId)) {
                space.attachments.remove(i);
                attachmentFound = true;
                break;
            }
        }
        updateRoom(space);

        return attachmentFound;
    }

    public Integer getMaxSpaceAttachmentSize() {
        Configuration config = configurationDao.getMaxSpaceAttachmentSize();
        return Integer.valueOf(config.value);
    }

    public Integer getMaxUploadSize() {
        Configuration config = configurationDao.getMaxUploadSize();
        return Integer.valueOf(config.value);
    }

    public List<Space> searchRooms(String searchInput) {
        List<String> searchFields = getRoomTextSearchFields();
        int limitResult = searchHelper.getSearchResultLimit(getConfigValue(SEARCH_RESULT_LIMIT));
        return roomDao.searchRooms(searchInput, searchFields, limitResult);
    }

    private List<String>  getRoomTextSearchFields() {
        return searchHelper.getSearchConfigValue(getConfigValue("roomTextSearchFields"));
    }

    private List<String>  getFloorTextSearchFields() {
        return searchHelper.getSearchConfigValue(getConfigValue("floorTextSearchFields"));
    }

    private String getConfigValue(String name) {
    	Configuration config = configurationDao.getConfigProperty(name);
    	if ( config != null )
    		return 	config.value;
    	else
    		return null;
    }

    public SearchResult<Space> aggregateSearchRoom(SearchInput searchInput) {
        SearchResult<Space> searchResult = new SearchResult<>();

        AtomicBoolean includesAuditSearch = new AtomicBoolean(false);

        if (searchInput.searchCriteria.size() > 0) {
            for (SearchCriterion criteria : searchInput.searchCriteria) {
                if (criteria.propName.equals("lastAuditDate")) {
                    includesAuditSearch.set(true);
                    break;
                }
            }
        }

        if ( StringUtil.isEmptyOrNull( searchInput.searchText) && !includesAuditSearch.get())
            return searchResult;

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("roomTextSearchCriteriaFields"));
        customizedCriteriaMap(criteriaMap);
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("roomTextSearchFacetCategories"));
        customizedFacetCategoryMap(facetCategoryMap);

        List<String> textSearchFields = getRoomTextSearchFields();
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(SEARCH_RESULT_LIMIT));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("roomTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("roomTextSearchSortFields"));

        List<Document> rtnDocs = roomDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Space.class, searchResult);

        return searchResult;
    }

    private void customizedCriteriaMap(Map<String, SearchCategory> criteriaMap) {
    	SearchCategory primaryOrgName = criteriaMap.get("primaryOrgName");
    	primaryOrgName.customizedBson = "\"occupants\": {$elemMatch:{\"isPrimary\": true, \"occupantRef.customerName\":{$in:[%s]}}}";

    	SearchCategory primaryMeprsCode = criteriaMap.get("primaryMeprsCode");
    	primaryMeprsCode.customizedBson = "\"occupants\": {$elemMatch:{\"isPrimary\": true, \"occupantRef.meprsCode\":{$in:[%s]}}}";
    }

    private void customizedFacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
    	SearchCategory primaryOrgName = facetCategoryMap.get("primaryOrgName");
    	primaryOrgName.customizedBson = "{$unwind:\"$occupants\"},{$match:{\"occupants.isPrimary\":true}}, {$sortByCount:\"$occupants.occupantRef.customerName\"}";

    	SearchCategory primaryMeprsCode = facetCategoryMap.get("primaryMeprsCode");
    	primaryMeprsCode.customizedBson = "{$unwind:\"$occupants\"},{$match:{\"occupants.isPrimary\":true}}, {$sortByCount:\"$occupants.occupantRef.meprsCode\"}";
    	
    	SearchCategory attributeType = facetCategoryMap.get("attributeType");
    	attributeType.customizedBson = "{$unwind: { path: \"$attributes\", preserveNullAndEmptyArrays: true }}, {$sortByCount:\"$attributes.attributeTypeRef.type\"}";
    	
    	SearchCategory attribute = facetCategoryMap.get("attribute");
    	attribute.customizedBson = "{$unwind: { path: \"$attributes\", preserveNullAndEmptyArrays: true }}, {$sortByCount:\"$attributes.attributeTypeRef.name\"}";
    }

    public SearchResult<Floor> aggregateSearchFloor(SearchInput searchInput) {
        SearchResult<Floor> searchResult = new SearchResult<>();
        if (StringUtil.isEmptyOrNull( searchInput.searchText)) {
            return searchResult;
        }

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("floorTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("floorTextSearchFacetCategories"));

        List<String> textSearchFields = getFloorTextSearchFields();
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(SEARCH_RESULT_LIMIT));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("floorTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("floorTextSearchSortFields"));

        List<Document> rtnDocs = floorDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Floor.class, searchResult);

        return searchResult;
    }

	public ESearchEngine getRoomSearchEngine() {
		return searchHelper.getSearchEngine(getConfigValue("roomSearchEngine"));
	}

    public ESearchEngine getFloorSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue("floorSearchEngine"));
    }

    public List<RoomSummary> getSpacesByAuditDateRange(AuditSearch auditSearch) {
        return roomDao.getSpacesByAuditDateRange(auditSearch.startDate, auditSearch.endDate, auditSearch.facilityIds);
    }

    public Zone getZoneById(String zoneId) {
        return zoneDao.findById(zoneId);
    }

    public List<Zone> getZonesByFacilityId(String facilityId) {
        return zoneDao.findZonesByFacilityId(facilityId);
    }

    public Zone deleteZoneById(String zoneId) {
        Zone zone = getZoneById(zoneId);
        if (zone == null) {
            throw new ApplicationException(STR_ERR_ZONE_NOT_EXISTS);
        }
        zoneDao.delete(zone);
        return zone;
    }

    public Zone addZone(Zone zone) {
        if (zone == null) {
            throw new ApplicationException(STR_ERR_ZONE_NOT_EXISTS);
        }
        if (zoneExists(zone)) {
            throw new ApplicationException(STR_ERR_ZONE_TYPE_ALREADY_EXISTS);
        }
        return zoneDao.insert(zone);
    }

    public Zone updateZone(Zone zone) {
        if (zone == null) {
            throw new ApplicationException(STR_ERR_ZONE_NOT_EXISTS);
        }
        return zoneDao.save(zone);
    }

    public List<CustomField> getAllCustomFields(@NotNull String customizableTypeId) {
        return customFieldDao.getAllCustomFields(customizableTypeId);
    }

    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        List<CustomField> availableCustomFields = customFieldDao.getAllCustomFields(SPACE_CUSTOMIZABLE_TYPE_ID);

        Space space = StringUtil.isEmptyOrNull(id) ? null : roomDao.findById(id);
        List<CustomFieldValue> savedCustomFieldValues = space == null ? new ArrayList<>() : space.customFieldValues;

        return customFieldUtil.buildAvailableCustomFieldValues(availableCustomFields, savedCustomFieldValues);
    }

    public CustomField addCustomField(Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        Integer customFieldRecordCount = customFieldDao.getCustomFieldRecordCount(customField.customizableTypeId);

        if (customFieldRecordCount >= maxCustomFieldRecords) {
            throw new ApplicationException("Custom Field limit has been reached. Only " + maxCustomFieldRecords.toString() + " Custom Fields are allowed");
        }

        CustomField newCustomField = customFieldDao.insert(customField);

        CustomFieldValue newCustomFieldValue = new CustomFieldValue();
        newCustomFieldValue.customFieldRef = new CustomFieldRef();
        newCustomFieldValue.customFieldRef.id = newCustomField.getId();
        newCustomFieldValue.customFieldRef.label = newCustomField.label;
        newCustomFieldValue.customFieldRef.fieldType = newCustomField.fieldType;

        return newCustomField;
    }

    public CustomField updateCustomField(@NotNull CustomField customField) {
        CustomField persistedCustomField = customFieldDao.findById(customField.getId());
        CustomFieldRef customFieldRef = persistedCustomField.getRef();

        if (!persistedCustomField.fieldType.equals(customField.fieldType)) {
            removeCustomFieldRefFromSpaceRecords(customFieldRef);
        }

        return customFieldDao.update(customField);
    }

    public void deleteCustomField(@NotNull CustomField customField) {
        customFieldDao.delete(customField);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        return roomDao.checkIfCustomFieldValuesExist(customFieldId);
    }

    public boolean checkDuplicateLabel(String customizableTypeId,
                                       @NotNull String label) {
        List<CustomField> labels = customFieldDao.findByLabel(customizableTypeId, label);

        return !(labels == null || labels.isEmpty());
    }

    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        customFieldUtil.stripNullAndEmptyCustomFieldValues(customFieldValues);
        Space space = roomDao.saveCustomFieldValues(id, customFieldValues);
        return space.customFieldValues;
    }

    public void removeCustomFieldRefFromSpaceRecords(CustomFieldRef customFieldRef) {
        List<Space> spaceList = roomDao.getSpaceRecordsByCustomFieldId(customFieldRef.id);
        for (Space space : spaceList) {
            logger.info("Removing {} {} from Space {}.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id, space.getId());
            for (CustomFieldValue customFieldValue : space.customFieldValues) {
                if (customFieldValue.customFieldRef.id.equals(customFieldRef.id)) {
                    space.customFieldValues.remove(customFieldValue);
                    roomDao.saveCustomFieldRefList(space.getId(), space.customFieldValues);
                    break;
                }
            }
        }
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String floorUpdateMessage = "Updated {} {} in {} Floor(s)";
        String zoneUpdateMessage = "Updated {} {} in {} Zone(s)";
        String spaceUpdateMessage = "Updated {} {} in {} Space(s)";
        String occupantsUpdateMessage = "Updated {} {} in {} Occupants(s)";
        String customFieldUpdateMessage = "Updated {} {} in {} CustomField(s)";

        switch (refObjectName) {
            case "CustomFieldRef":
                var customFieldRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustomFieldRef.class);
                id = customFieldRef.getId();

                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    count = roomDao.deleteCustomFieldRefs(customFieldRef);
                    logger.info("Deleted {} {} from {} Space(s)", refObjectName, id, count);
                } else {
                    count = roomDao.updateCustomFieldRefs(customFieldRef);
                    logger.info(spaceUpdateMessage, refObjectName, id, count);
                }

                break;
            case "FacilityRef":
                var facilityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
                id = facilityRef.getId();

                count = floorDao.updateFacilityRefs(facilityRef);
                logger.info(floorUpdateMessage, refObjectName, id, count);

                count = zoneDao.updateFacilityRefs(facilityRef);
                logger.info(zoneUpdateMessage, refObjectName, id, count);

                count = roomDao.updateFacilityRefs(facilityRef);
                logger.info(spaceUpdateMessage, refObjectName, id, count);

                break;
            case "OccupantRef":
                var occupantRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OccupantRef.class);
                id = occupantRef.getId();

                count = roomDao.updateOccupantRefs(occupantRef);
                logger.info(spaceUpdateMessage, refObjectName, id, count);

                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = customFieldDao.updateOrgRefs(organizationRef);
                logger.info(customFieldUpdateMessage, refObjectName, id, count);

                count = floorDao.updateOrgRefs(organizationRef);
                logger.info(floorUpdateMessage, refObjectName, id, count);

                count = roomDao.updateOrgRefs(organizationRef);
                logger.info(spaceUpdateMessage, refObjectName, id, count);

                count = occupantDao.updateOrgRefs(organizationRef);
                logger.info(occupantsUpdateMessage, refObjectName, id, count);

                break;
            case "SiteRef":
                var siteRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SiteRef.class);
                id = siteRef.getId();

                count = floorDao.updateSiteRefs(siteRef);
                logger.info(floorUpdateMessage, refObjectName, id, count);

                count = roomDao.updateSiteRefs(siteRef);
                logger.info(spaceUpdateMessage, refObjectName, id, count);

                count = occupantDao.updateSiteRefs(siteRef);
                logger.info(occupantsUpdateMessage, refObjectName, id, count);

                break;
            case "TagRef":
                var tagRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), TagRef.class);
                id = tagRef.getId();

                count = roomDao.updateTagRefs(tagRef);
                logger.info(spaceUpdateMessage, refObjectName, id, count);

                break;
            case "ZoneTypeRef":
                var zoneTypeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ZoneTypeRef.class);
                id = zoneTypeRef.getId();

                count = zoneDao.updateZoneTypeRefs(zoneTypeRef);
                logger.info(zoneUpdateMessage, refObjectName, id, count);
                break;
            case "DmisIdRef":
                var dmisIdRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), DmisIdRef.class);
                id = dmisIdRef.getId();

                count = roomDao.updateDmisIdRefs(dmisIdRef);
                logger.info(spaceUpdateMessage, refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update SpaceManager data references", refObjectName);
                break;
        }
    }

    public SpaceDashboardInfo getSpaceDashboardCounts(List<String> facilityIds) {
        SpaceDashboardInfo spaceDashboardInfo = new SpaceDashboardInfo();
        spaceDashboardInfo.activeRooms = 0;
        spaceDashboardInfo.totalSpaceArea = 0;
        spaceDashboardInfo.vacantSpace = 0;
        spaceDashboardInfo.auditsOverdue = 0;
        spaceDashboardInfo.auditsExpiring = 0;

        LocalDate currentDate = LocalDate.now();

        List<Space> roomsInThisFacility = getSpacesByFacilityIds(facilityIds, true, false);
        for (Space space : roomsInThisFacility) {
            spaceDashboardInfo.activeRooms++;

            double size = (space.measurement.size != null ? space.measurement.size : 0);
            spaceDashboardInfo.totalSpaceArea += size;
            if (Boolean.TRUE.equals(space.isVacant)) {
                spaceDashboardInfo.vacantSpace += size;
            }

            if (space.lastAuditDate != null) {
                LocalDate lastAuditDate = DateUtil.localDateFromDate(space.lastAuditDate);
                LocalDate auditDueDate = lastAuditDate.plusYears(1);
                LocalDate auditExpiryReferenceDate = auditDueDate.minusDays(90);
                if (currentDate.compareTo(auditExpiryReferenceDate) >= 0) {
                    if (currentDate.compareTo(auditDueDate) >= 0) {
                        spaceDashboardInfo.auditsOverdue++;
                    } else {
                        spaceDashboardInfo.auditsExpiring++;
                    }
                }
            }
        }
        return spaceDashboardInfo;
    }

    public int bulkUpdateRoomHazardsToRooms(RoomHazardBulkUpdates roomHazardBulkUpdates) {
    	List<String> roomIds = roomHazardBulkUpdates.roomIds;
    	if ( ListUtil.isEmpty(roomIds))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<Space> spaces = roomDao.findByIds(roomIds);
    	if ( ListUtil.isEmpty(spaces))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<RoomHazardUpdate>  updatedHazards = roomHazardBulkUpdates.roomHazardUpdates;
    	if ( !ListUtil.isEmpty (updatedHazards) ) {
			List<RoomHazard> addedHazardList = new ArrayList<>();
			List<RoomHazard> removedHazardList = new ArrayList<>();

	        List<HazardType> hazardTypes = lookUpManager.getAllHazardType();

	        HazardTypeRef foundHazardRef;
			for (RoomHazardUpdate hazard : updatedHazards ) {
				foundHazardRef = findHazardTypeRef(hazardTypes, hazard);
				RoomHazard roomHazard = null;
				if ( foundHazardRef != null ) {
					roomHazard = new RoomHazard();
					roomHazard.comments = hazard.comments;
					roomHazard.hazardTypeRef = foundHazardRef;
					if (RoomHazardUpdate.ACTION_ADD.equalsIgnoreCase(hazard.updateAction))
						addedHazardList.add(roomHazard);
					else if (RoomHazardUpdate.ACTION_REMOVE.equalsIgnoreCase(hazard.updateAction))
						removedHazardList.add(roomHazard);
				}
			}

			for( Space space : spaces ) {
				if ( !ListUtil.isEmpty(addedHazardList) ) {
					RoomHazard exisitingHazard = null;
					for( RoomHazard roomHazard : addedHazardList ) {
						exisitingHazard = findExistingRoomHazard(space, roomHazard);
						if ( exisitingHazard  == null ) {
							if ( space.hazards == null ) {
								space.hazards = new ArrayList<RoomHazard>();
							}
							space.hazards.add(roomHazard);
						}
					}
				}

				if ( !ListUtil.isEmpty(removedHazardList) ) {
					RoomHazard exisitingHazard = null;
					for( RoomHazard roomHazard : removedHazardList ) {
						exisitingHazard = findExistingRoomHazard(space, roomHazard);
						if ( exisitingHazard  != null ) {
							space.hazards.remove(exisitingHazard);
						}
					}
				}

				updateRoom(space);
			}
        }

    	return 0;
    }

    private RoomHazard findExistingRoomHazard(Space space, RoomHazard roomHazard) {
    	List<RoomHazard> existingHazards = space.hazards;
    	if ( !ListUtil.isEmpty(existingHazards)) {
    		for( RoomHazard hazard: existingHazards ) {
    			if ( hazard.hazardTypeRef.id.equals(roomHazard.hazardTypeRef.id) )
    				return hazard;
    		}
    	}

    	return null;
    }

    private HazardTypeRef findHazardTypeRef(List<HazardType> hazardTypes, RoomHazardUpdate hazard) {
        for (HazardType hazardType : hazardTypes) {
            if (hazardType.getId().equals(hazard.id) || hazardType.name.equalsIgnoreCase(hazard.name))
                return (HazardTypeRef) hazardType.getRef();
        }

        return null;
    }

    public int bulkUpdateRoomAttributesToRooms(RoomAttributeBulkUpdates roomAttributeBulkUpdates) {
    	List<String> roomIds = roomAttributeBulkUpdates.roomIds;
    	if ( ListUtil.isEmpty(roomIds))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<Space> spaces = roomDao.findByIds(roomIds);
    	if ( ListUtil.isEmpty(spaces))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<RoomAttributeUpdate>  updatedAttributs = roomAttributeBulkUpdates.roomAttributeUpdates;
    	if ( !ListUtil.isEmpty (updatedAttributs) ) {
			List<RoomAttribute> addedList = new ArrayList<>();
			List<RoomAttribute> removedList = new ArrayList<>();

	        List<AttributeType> attrTypes = lookUpManager.getAllAttributeType();

	        AttributeTypeRef foundAttrTypeRef;
			for (RoomAttributeUpdate attr : updatedAttributs ) {
				foundAttrTypeRef = findAttributeTypeRef(attrTypes, attr.id, attr.name);
				RoomAttribute roomAttribute = null;
				if ( foundAttrTypeRef != null ) {
					roomAttribute = new RoomAttribute();
					roomAttribute.value = attr.value;
					roomAttribute.attributeTypeRef = foundAttrTypeRef;
					if (RoomAttributeUpdate.ACTION_ADD.equalsIgnoreCase(attr.updateAction))
						addedList.add(roomAttribute);
					else if (RoomHazardUpdate.ACTION_REMOVE.equalsIgnoreCase(attr.updateAction))
						removedList.add(roomAttribute);
				}
			}

			for( Space space : spaces ) {
				if ( !ListUtil.isEmpty(addedList) ) {
					RoomAttribute exisitingAttr = null;
					for( RoomAttribute roomAttribute : addedList ) {
						exisitingAttr = findExistingRoomAttribute(space, roomAttribute);
						if ( exisitingAttr  == null ) {
							if ( space.attributes == null ) {
								space.attributes = new ArrayList<RoomAttribute>();
							}
							space.attributes.add(roomAttribute);
						}
					}
				}

				if ( !ListUtil.isEmpty(removedList) ) {
					RoomAttribute exisitingAttr = null;
					for( RoomAttribute roomAttribute : removedList ) {
						exisitingAttr = findExistingRoomAttribute(space, roomAttribute);
						if ( exisitingAttr  != null ) {
							space.attributes.remove(exisitingAttr);
						}
					}
				}

				updateRoom(space);
			}
        }

    	return 0;
    }

    private RoomAttribute findExistingRoomAttribute(Space space, RoomAttribute roomAttribute) {
    	List<RoomAttribute> existingAttributes = space.attributes;
    	if ( !ListUtil.isEmpty(existingAttributes)) {
    		for( RoomAttribute attribute: existingAttributes ) {
    			if ( attribute.compareTo(roomAttribute) == 0 )
    				return attribute;
    		}
    	}

    	return null;
    }

    private AttributeTypeRef findAttributeTypeRef(List<AttributeType> attributeTypes, String attributeId, String attributeName) {
        for (AttributeType attrType : attributeTypes) {
            if (StringUtil.isEmptyOrNull(attributeId) ) {
            	if (attrType.name.equalsIgnoreCase(attributeName)) {
                    return (AttributeTypeRef) attrType.getRef();
            	}
            } else if ( attrType.getId().equals(attributeId) ){
                return (AttributeTypeRef) attrType.getRef();
            }
        }

        return null;
    }

    public int bulkUpdateRoomTypeAndCodeToRoom(RoomTypeAndCodeBulkUpdate roomTypeAndCodeBulkUpdate) {
    	List<String> roomIds = roomTypeAndCodeBulkUpdate.roomIds;
    	if ( ListUtil.isEmpty(roomIds))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<Space> spaces = roomDao.findByIds(roomIds);
    	if ( ListUtil.isEmpty(spaces))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	if ( StringUtil.isEmptyOrNull(roomTypeAndCodeBulkUpdate.roomTypeId ))
    		throw new ApplicationException(STR_ERR_ROOM_TYPE_NOT_EXISTS);

    	SpaceType spaceType = lookUpManager.getRoomTypeById((roomTypeAndCodeBulkUpdate.roomTypeId));
    	if ( spaceType == null )
    		throw new ApplicationException(STR_ERR_ROOM_TYPE_NOT_EXISTS);

    	String updatedCode = null;
    	if ( !ListUtil.isEmpty(spaceType.subtypes) && !StringUtil.isEmptyOrNull(roomTypeAndCodeBulkUpdate.roomCode)) {
        	for ( SpaceCode spaceCode : spaceType.subtypes ) {
        		if ( roomTypeAndCodeBulkUpdate.roomCode.equalsIgnoreCase(spaceCode.code) ) {
        			updatedCode = roomTypeAndCodeBulkUpdate.roomCode;
        			break;
        		}
        	}
    	}

    	String dataName = roomTypeAndCodeBulkUpdate.dataName;
    	SpaceTypeRef spaceTypeRef = (SpaceTypeRef)spaceType.getRef();
    	int count = 0;
    	switch( dataName ) {
    		case RoomTypeAndCodeBulkUpdate.DATA_NAME_CURRENT :
    			count = bulkUpdateCurrentRoomTypeAndCodeToRooms(spaces, spaceTypeRef, updatedCode);
    			break;
    		case RoomTypeAndCodeBulkUpdate.DATA_NAME_DESIGN :
    			count = bulkUpdateDesignRoomTypeAndCodeToRooms(spaces, spaceTypeRef, updatedCode);
   			 	break;
    		default:
    			throw new ApplicationException("not supported operation");
    	}

    	return count;
    }

    private int bulkUpdateCurrentRoomTypeAndCodeToRooms(List<Space> spaces, SpaceTypeRef roomTypeRef, String updatedCode) {
  		List<String> roomIds = spaces.stream().map(Space::getId).collect(Collectors.toList());
  		return roomDao.updateRoomsCurrentRoomTypeAndCode(roomIds, roomTypeRef, updatedCode);
    }

    private int bulkUpdateDesignRoomTypeAndCodeToRooms(List<Space> spaces, SpaceTypeRef roomTypeRef, String updatedCode) {
    	List<String> roomIds = spaces.stream().map(Space::getId).collect(Collectors.toList());
  		return roomDao.updateRoomsDesignRoomTypeAndCode(roomIds, roomTypeRef, updatedCode);
    }

	public int bulkUpdateRoomAuditDataToRooms(RoomAuditDataBulkUpdate roomAuditDataBulkUpdate) {
		List<String> roomIds = roomAuditDataBulkUpdate.roomIds;
		if ( ListUtil.isEmpty(roomIds))
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

		List<Space> spaces = roomDao.findByIds(roomIds);
		if ( ListUtil.isEmpty(spaces))
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

		if ( StringUtil.isEmptyOrNull(roomAuditDataBulkUpdate.lastAuditBy ))
			throw new ApplicationException("The room last audit by is not set");

		if ( roomAuditDataBulkUpdate.lastAuditDate == null )
			throw new ApplicationException("The room last audit data is not set");

		List<String> updatedRoomIds = spaces.stream().map(Space::getId).collect(Collectors.toList());
		return roomDao.updateRoomsAuditData(updatedRoomIds, roomAuditDataBulkUpdate.lastAuditBy, roomAuditDataBulkUpdate.lastAuditDate);
	}

    public int bulkUpdateRoomOccupanciesToRooms(RoomOccupancyBulkUpdates roomOccupancyBulkUpdates) {
    	List<String> roomIds = roomOccupancyBulkUpdates.roomIds;
    	if ( ListUtil.isEmpty(roomIds))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<Space> spaces = roomDao.findByIds(roomIds);
    	if ( ListUtil.isEmpty(spaces))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<RoomOccupancyUpdate>  updatedOccupancies = roomOccupancyBulkUpdates.roomOccupancyUpdates;
    	if ( !ListUtil.isEmpty (updatedOccupancies) ) {
			List<RoomOccupancy> addedList = new ArrayList<>();
			List<RoomOccupancy> removedList = new ArrayList<>();

	        OccupantRef foundOccupantRef = null;
			for (RoomOccupancyUpdate occupancy : updatedOccupancies ) {
			    Occupant occupant = occupantDao.findById(occupancy.id);
			    if (occupant != null) {
                    foundOccupantRef = occupant.getRef();
                }

				RoomOccupancy roomOccupancy = null;
				if ( foundOccupantRef != null ) {
					roomOccupancy = new RoomOccupancy();
					roomOccupancy.isPrimary = occupancy.isPrimary;
					roomOccupancy.sharedSpace = occupancy.sharedSpace;
					roomOccupancy.occupantRef = foundOccupantRef;
					if (RoomOccupancyUpdate.ACTION_ADD.equalsIgnoreCase(occupancy.updateAction))
						addedList.add(roomOccupancy);
					else if (RoomHazardUpdate.ACTION_REMOVE.equalsIgnoreCase(occupancy.updateAction))
						removedList.add(roomOccupancy);
				}
			}

			for( Space space : spaces ) {
				if ( !ListUtil.isEmpty(addedList) ) {
					RoomOccupancy exisitingOccupant = null;
					for( RoomOccupancy roomOccupancy : addedList ) {
						exisitingOccupant = findExistingRoomOccupancy(space, roomOccupancy);
						if ( exisitingOccupant  == null ) {
							if ( space.occupants == null ) {
								space.occupants = new ArrayList<RoomOccupancy>();
							}
							adjustOccupancySharedSpace(space, exisitingOccupant, roomOccupancy, RoomOccupancyUpdate.ACTION_ADD);
							space.occupants.add(roomOccupancy);
						}
					}
				}

				if ( !ListUtil.isEmpty(removedList) ) {
					RoomOccupancy exisitingOccupant = null;
					for( RoomOccupancy roomOccupancy : removedList ) {
						exisitingOccupant = findExistingRoomOccupancy(space, roomOccupancy);
						if ( exisitingOccupant  != null ) {
							adjustOccupancySharedSpace(space, exisitingOccupant, roomOccupancy, RoomHazardUpdate.ACTION_REMOVE);
							space.occupants.remove(exisitingOccupant);
						}
					}
				}

				updateRoom(space);
			}
        }

    	return 0;
    }

    private RoomOccupancy findExistingRoomOccupancy(Space space, RoomOccupancy roomOccupancy) {
    	List<RoomOccupancy> existingOccupancies = space.occupants;
    	if ( !ListUtil.isEmpty(existingOccupancies)) {
    		for( RoomOccupancy occupancy: existingOccupancies ) {
    			if ( occupancy.occupantRef.id.equals(roomOccupancy.occupantRef.id) )
    				return occupancy;
    		}
    	}

    	return null;
    }


    private RoomOccupancy findPrimaryRoomOccupancy(Space space) {
    	List<RoomOccupancy> existingOccupancies = space.occupants;
    	if ( !ListUtil.isEmpty(existingOccupancies)) {
    		for( RoomOccupancy occupancy: existingOccupancies ) {
    			if ( occupancy.isPrimary )
    				return occupancy;
    		}
    	}

    	return null;
    }

    private boolean checksharedspace(Space space, RoomOccupancy updatedOccupancy) {
        boolean returnValue = false;
        List<RoomOccupancy> existingOccupancies = space.occupants;
        if (!ListUtil.isEmpty(existingOccupancies)) {
            RoomOccupancy primaryOccupancy = null;
            for (RoomOccupancy occupancy : existingOccupancies) {
                if (occupancy.isPrimary) {
                    primaryOccupancy = occupancy;
                    break;
                }
            }

            if (primaryOccupancy != null) {
                Double tmp = primaryOccupancy.sharedSpace - updatedOccupancy.sharedSpace;
                if (tmp <= 0) {
                    returnValue = true;
                }
            }
        }
        return returnValue;
    }

    private void adjustOccupancySharedSpace(Space space, RoomOccupancy existingOccupancy, RoomOccupancy updatedOccupancy, String operation) {
        if (updatedOccupancy.sharedSpace < 0)
            return;

        List<RoomOccupancy> existingOccupancies = space.occupants;
        if (!ListUtil.isEmpty(existingOccupancies)) {
            RoomOccupancy primaryOccupancy = null;
            for (RoomOccupancy occupancy : existingOccupancies) {
                if (occupancy.isPrimary) {
                    primaryOccupancy = occupancy;
                    break;
                }
            }

            if (primaryOccupancy != null) {
                if (BulkFieldUpdateValue.ACTION_REMOVE.equalsIgnoreCase(operation))
                    primaryOccupancy.sharedSpace += existingOccupancy.sharedSpace;
                else if (BulkFieldUpdateValue.ACTION_ADD.equalsIgnoreCase(operation)) {
                    Double tmp = primaryOccupancy.sharedSpace - updatedOccupancy.sharedSpace;
                    if (tmp > 0) {
                        primaryOccupancy.sharedSpace = tmp;
                    } else {
                        updatedOccupancy.sharedSpace = 0.0;
                    }
                } else if (BulkFieldUpdateValue.ACTION_UPDATE.equalsIgnoreCase(operation)) {
                	if ( existingOccupancy.sharedSpace > updatedOccupancy.sharedSpace)
                		primaryOccupancy.sharedSpace += existingOccupancy.sharedSpace - updatedOccupancy.sharedSpace;
                	else
                		primaryOccupancy.sharedSpace -= updatedOccupancy.sharedSpace - existingOccupancy.sharedSpace;
                	existingOccupancy.sharedSpace = updatedOccupancy.sharedSpace;
                }

            }
        }
    }

    public List<Occupant> getActiveOccupantsBySite(String siteId, Boolean isActive){
        return occupantDao.findActiveBySite(siteId, isActive);
    }

    public List<Occupant> getActiveOccupantsBySiteIds(List<String> siteIds, Boolean isActive) {
        return occupantDao.findActiveBySiteIds(siteIds, isActive);
    }

    public long setRoomsActiveByFacilityIds(List<String> facilityIds) {
        return roomDao.setRoomsActiveByFacilityIds(facilityIds);
    }

    public Boolean deleteRoom(String id) {
    	Space space = getRoomById(id);
    	if (space == null) {
    		throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);
    	}

    	roomDao.deleteById(id);
    	return Boolean.TRUE;
    }

    public List<Space> getRoomsByIds(List<String> roomIds) {
    	return roomDao.findByIds(roomIds);
    }

	public BulkUpdateResult bulkUpdateMultiRoomDataToRooms(RoomBulkMultiUpdate roomBulkMultiUpdate) {
		List<String> roomIds = roomBulkMultiUpdate.roomIds;
    	if ( ListUtil.isEmpty(roomIds))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

    	List<Space> spaces = roomDao.findByIds(roomIds);
    	if ( ListUtil.isEmpty(spaces))
            throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

        Map<String, Object> updatedFields = new HashMap<>();
    	BulkUpdateResult result = new BulkUpdateResult();

    	for ( BulkDataFieldUpdate dataFieldUpdate : roomBulkMultiUpdate.dataFieldUpdateList) {
	    	String dataName = dataFieldUpdate.dataName;
	    	switch( dataName ) {
	    		case BulkDataFieldUpdate.DATA_NAME_FLOOR :
	    			spaces = mapBulkUpdateRoomFloorField(dataFieldUpdate.dataValues, spaces, updatedFields, result);
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_ROOMNAME :
	    			mapBulkUpdateRoomNameField(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_CATEGORY_CODE :
	    			mapBulkUpdateRoomCategoryCodeField(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_CLEANING_REQUIREMENT :
	    			mapBulkUpdateRoomCleaningReqField(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_TAG :
	    			return mapBulkUpdateRoomTagField(dataFieldUpdate.dataValues, updatedFields, spaces);
                case BulkDataFieldUpdate.DATA_NAME_SIGNAGENAME :
	    			mapBulkUpdateRoomSignageNameField(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_VACANT :
	    			mapBulkUpdateRoomVacantField(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_DMIS :
	    			mapBulkUpdateRoomDMISField(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_AUDIT :
	    			mapBulkUpdateRoomAuditFields(dataFieldUpdate.dataValues, updatedFields );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_CURRENT_ROOM_TYPE_CODE :
	    			mapBulkUpdateRoomTypeAndCodeFields(dataFieldUpdate.dataValues, updatedFields, false );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_DESIGN_ROOM_TYPE_CODE :
	    			mapBulkUpdateRoomTypeAndCodeFields(dataFieldUpdate.dataValues, updatedFields, true );
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_PRIMARY_OCCUPANCY :
	    			mapBulkUpdateRoomPrimaryOccupancyField(dataFieldUpdate.dataValues, updatedFields);
	    			break;
	    		case BulkDataFieldUpdate.DATA_NAME_HAZARD :
	    			return mapBulkUpdateRoomHazardField(dataFieldUpdate.dataValues, spaces );
	    		case BulkDataFieldUpdate.DATA_NAME_ATTRIBUTE :
	    			return mapBulkUpdateRoomAttributeField(dataFieldUpdate.dataValues, spaces);
	    		case BulkDataFieldUpdate.DATA_NAME_SHARED_OCCUPANCY :
	    			return mapBulkUpdateRoomOccupancyField(dataFieldUpdate.dataValues, spaces);
	    		case BulkDataFieldUpdate.DATA_NAME_ZONE :
	    			return mapBulkUpdateRoomZoneField(dataFieldUpdate.dataValues, spaces);

	    		default:
	    			throw new ApplicationException("not supported operation");
	    	}
    	}

        if ( ListUtil.isEmpty(spaces))
            throw new ApplicationException("None of selected rooms is qualified for updating these field(s)" );

    	int succeedCount = 0;
		String errMsg = "Changing room fields failed due to Space database document update";

        roomIds = spaces.stream().map(Space::getId).collect(Collectors.toList());
    		succeedCount = roomDao.bulkUpdateMultiRoomFields(roomIds, updatedFields);
    		if ( succeedCount == roomIds.size()) {
            	result.succeedItems = roomIds;
     		} else  {
    			//TODO: since mongodb driver bulk update method cannot currently return detailed failed records, need to find out a better efficient way to get failed ids and succeeded ids
     			spaces = roomDao.findByIds(roomIds);

                for ( Space space : spaces) {
     				if ( isUpdateFailed(space, updatedFields) ) {
     					FailedItem failedItem = new FailedItem();
     					failedItem.id = space.getId();
     					failedItem.errorMsg = errMsg;
     					result.failedItems.add(failedItem);
     				} else {
     					result.succeedItems.add(space.getId());
     				}
     			}
     		}

        return result;
	}

	private Object getRoomFieldObject(Space space, String fieldName) {
		Object fieldObject = null;

		if ( !fieldName.contains(".")) {
			try {
				fieldObject = Space.class.getField(fieldName).get(space);
			} catch (NoSuchFieldException | IllegalAccessException e) {
				fieldObject = null;
			}
		} else { // embedded field
			String[]  fieldList = fieldName.split("\\.");
			Class fieldClass = Space.class;
			fieldObject = space;
			try {
				for(String subField : fieldList ) {
					fieldObject = fieldClass.getField(subField).get(fieldObject);
					fieldClass = fieldObject.getClass();
				}
			} catch (NoSuchFieldException | IllegalAccessException e) {
				fieldObject = null;
			}
		}

		return fieldObject;
	}

	private boolean isUpdateFailed(Space space, Map<String, Object>updatedFields) {
		String fieldName;
		Object fieldValue;
		Object fieldObject = null;

		for ( Entry<String, Object> field : updatedFields.entrySet()) {
			fieldName = field.getKey();
			fieldValue = field.getValue();

			fieldObject = getRoomFieldObject(space, fieldName);

			if ( fieldObject == null )
				return true;

			if ( fieldObject instanceof ReferenceObject && fieldValue instanceof ReferenceObject ) {
				if ( !((ReferenceObject)fieldObject).id.equalsIgnoreCase(((ReferenceObject)fieldValue).id))
					return true;
			} else {
				if ( !fieldObject.equals(fieldValue))
					return true;
			}
		}

		return false;
	}

	private List<Space> mapBulkUpdateRoomFloorField(List<BulkFieldUpdateValue> dataValue, List<Space> spaces, Map<String, Object>updatedFields, BulkUpdateResult result)  {

    	if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException(STR_ERR_FLOOR_NOT_EXISTS);

    	Floor floor = floorDao.findById(getBulkUpdateDataValue(dataValue).toString());
    	if ( floor == null )
    		throw new ApplicationException(STR_ERR_FLOOR_NOT_EXISTS);

		List<Space> qualifiedRooms = new ArrayList<>();
    	String errMsg = "Doesn't have the same facility as the one in the updated floor";
    	for( Space space : spaces ) {
    		// change floor only when room has the same facility as the one in updated floor.
    		if ( space.facilityRef.id.equals(floor.facilityRef.getId())) {
    		    space.floorRef = (FloorRef)floor.getRef();
    			qualifiedRooms.add(space);
    		} else {
    			FailedItem failedItem = new FailedItem();
    			failedItem.id = space.getId();
    			failedItem.errorMsg = errMsg;
    			result.failedItems.add(failedItem);
    		}
    	}

		updatedFields.put("floorRef", floor.getRef());
    	return qualifiedRooms;
    }

	private Object getBulkUpdateDataValue (List<BulkFieldUpdateValue> dataValue) {
		return dataValue.get(0).updateValues.values().iterator().next();
	}

	private void mapBulkUpdateRoomNameField(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields)  {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException("The room name is not defined");

		updatedFields.put("localName", getBulkUpdateDataValue(dataValue));
    }

	private void mapBulkUpdateRoomCategoryCodeField(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields)  {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException("The room category code is not defined");

		updatedFields.put("categoryCodeRef", getBulkUpdateDataValue(dataValue));
    }

    private BulkUpdateResult mapBulkUpdateRoomTagField(List<BulkFieldUpdateValue> dataValue, Map<String, Object> updatedFields, List<Space> spaces) {
        BulkUpdateResult result = new BulkUpdateResult();

        if (!ListUtil.isEmpty(dataValue)) {
            List<TagRef> addTagRefList = new ArrayList<>();
            List<TagRef> removeTagRefList = new ArrayList<>();

            for (BulkFieldUpdateValue tag : dataValue) {
                TagRef foundTagRef = new TagRef();
                foundTagRef.id = tag.updateValues.get("id").toString();
                foundTagRef.name = tag.updateValues.get("name").toString();

                if (BulkFieldUpdateValue.ACTION_ADD.equalsIgnoreCase(tag.updateAction)) {
                    addTagRefList.add(foundTagRef);
                } else if (BulkFieldUpdateValue.ACTION_REMOVE.equalsIgnoreCase(tag.updateAction)) {
                    removeTagRefList.add(foundTagRef);
                }
            }

            int addTagRefListSize = addTagRefList.size();
            int removeTagRefListSize = removeTagRefList.size();

            for (Space space : spaces) {
                boolean isChanged = false;

                if (addTagRefListSize > 0 || removeTagRefListSize > 0) {
                    if (space.tagRefList == null) {
                        space.tagRefList = new ArrayList<>();
                    }

                    int spaceTagRefListSize = space.tagRefList.size();

                    if (spaceTagRefListSize > 0 && removeTagRefListSize > 0) {
                        // only do the remove tag part if there are tags associated with the space
                        for (TagRef tagRef : removeTagRefList) {
                            if (space.tagRefList.stream().anyMatch(ref1 -> ref1.id.equals(tagRef.id))) {
                                space.tagRefList.removeIf(ref -> ref.id.equals(tagRef.id));
                                isChanged = true;
                            }
                        }
                    }

                    if (addTagRefListSize > 0) {
                        if (spaceTagRefListSize == 0) {
                            // if the space tagRef is empty and there are tags to add, go ahead and add them all.
                            space.tagRefList.addAll(addTagRefList);
                            isChanged = true;
                        } else {
                            for (TagRef tagRef : addTagRefList) {
                                if (space.tagRefList.stream().noneMatch(ref1 -> ref1.id.equals(tagRef.id))) {
                                    space.tagRefList.add(tagRef);
                                    isChanged = true;
                                }
                            }
                        }
                    }
                }

                if (isChanged) {
                    try {
                        updateRoom(space);
                        result.succeedItems.add(space.getId());
                    } catch (ApplicationException ex) {
                        FailedItem failedItem = new FailedItem();
                        failedItem.id = space.getId();
                        failedItem.errorMsg = "Changing room tags failed due to Space database document update";
                        result.failedItems.add(failedItem);
                    }
                } else {
                    result.succeedItems.add(space.getId());
                }
            }
        }
        return result;
    }

	private void mapBulkUpdateRoomSignageNameField(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields)  {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException("The room signage name  is not defined");

		updatedFields.put("signageName", getBulkUpdateDataValue(dataValue));
    }

	private void mapBulkUpdateRoomCleaningReqField(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields) {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException(STR_ERR_CLEAN_REQIREMENT_NOT_EXISTS);

  		CleaningRequirement cleaningReq = lookUpManager.getCleaningRequirementById(getBulkUpdateDataValue(dataValue).toString());
    	if ( cleaningReq == null )
    		throw new ApplicationException(STR_ERR_CLEAN_REQIREMENT_NOT_EXISTS);

		updatedFields.put("cleaningReq.cleaningReqmtRef", cleaningReq.getRef());
  	}

	private void  mapBulkUpdateRoomVacantField(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields)  {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException("The room vacant status is not defined");

  		boolean isVacant = Boolean.parseBoolean(getBulkUpdateDataValue(dataValue).toString());

  		updatedFields.put("isVacant", isVacant);
  	}

    private void mapBulkUpdateRoomDMISField(List<BulkFieldUpdateValue> dataValue, Map<String, Object> updatedFields) {
        if (ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null) {
            throw new ApplicationException(STR_ERR_DMIS_NOT_EXISTS);
        }

        Map<String, Object> dataMap = dataValue.get(0).updateValues;

        String id = dataMap.get("id").toString();
        String dmisId = dataMap.get("dmisId").toString();
        String facilityName = dataMap.get("facilityName").toString();

        if (StringUtil.isEmptyOrNull(id)) {
            throw new ApplicationException("The ID is not set");
        }

        if (StringUtil.isEmptyOrNull(dmisId)) {
            throw new ApplicationException("The DMIS ID is not set");
        }

        if (StringUtil.isEmptyOrNull(facilityName)) {
            throw new ApplicationException("The DMIS Facility Name is not set");
        }

        DmisIdRef dmisIdRef = new DmisIdRef();
        dmisIdRef.id = id;
        dmisIdRef.dmisId = dmisId;
        dmisIdRef.facilityName = facilityName;

        updatedFields.put("dmisIdRef", dmisIdRef);
    }

	private void mapBulkUpdateRoomAuditFields(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields) {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
			throw new ApplicationException("The room last audit data is not defined");

		Map<String, Object> dataMap = dataValue.get(0).updateValues;
		String lastAuditBy = dataMap.get("lastAuditBy").toString();
		if ( StringUtil.isEmptyOrNull(lastAuditBy))
			throw new ApplicationException("The room last audit by is not set");

		EDateTimeFormat dateFormat = EDateTimeFormat.TECH;
		Date lastAuditDate;
		try {
			lastAuditDate = dateFormat.parse(dataMap.get("lastAuditDate").toString());
		} catch (ParseException e) {
			throw new ApplicationException("The room last audit data is not set");
		}

		updatedFields.put("lastAuditBy", lastAuditBy);
		updatedFields.put("lastAuditDate", lastAuditDate);
	}

	private void mapBulkUpdateRoomTypeAndCodeFields(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields, boolean isDesignType) {
		String exceptionMsg = isDesignType ? STR_ERR_DESIGN_ROOM_TYPE_NOT_EXISTS : STR_ERR_CURRENT_ROOM_TYPE_NOT_EXISTS;

		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException(exceptionMsg);

		Map<String, Object> dataMap = dataValue.get(0).updateValues;
		String roomTypeId = dataMap.get("roomTypeId").toString();
		if ( StringUtil.isEmptyOrNull(roomTypeId))
			throw new ApplicationException(exceptionMsg);
		String roomCode = dataMap.get("roomCode").toString();

	    SpaceType roomType = lookUpManager.getRoomTypeById(roomTypeId );
	    if ( roomType == null )
	    	throw new ApplicationException(exceptionMsg);

	    String updatedCode = null;
	    if ( !ListUtil.isEmpty(roomType.subtypes) && !StringUtil.isEmptyOrNull(roomCode)) {
	    	for ( SpaceCode roomCodeObj : roomType.subtypes ) {
	    		if ( roomCode.equalsIgnoreCase(roomCodeObj.code) ) {
	    			updatedCode = roomCode;
	    			break;
	    		}
	    	}
	    }

	    if ( isDesignType ) {
	    	updatedFields.put("designSpaceTypeRef", roomType.getRef());
			updatedFields.put("designCode", updatedCode);
	    } else {
		    updatedFields.put("currentSpaceTypeRef", roomType.getRef());
		    updatedFields.put("currentCode", updatedCode);
	    }
	}

	private BulkUpdateResult mapBulkUpdateRoomHazardField(List<BulkFieldUpdateValue> dataValue, List<Space> spaces) {
    	BulkUpdateResult result = new BulkUpdateResult();

    	if ( !ListUtil.isEmpty (dataValue) ) {
			List<RoomHazard> addedHazardList = new ArrayList<>();
			List<RoomHazard> removedHazardList = new ArrayList<>();
			List<RoomHazard> updatedHazardList = new ArrayList<>();

	        List<HazardType> hazardTypes = lookUpManager.getAllHazardType();

	        HazardTypeRef foundHazardRef;
			for (BulkFieldUpdateValue hazard : dataValue) {
				String hazardId = hazard.updateValues.get("id").toString();
				String hazardName = hazard.updateValues.get("name").toString();
				String hazardComments = hazard.updateValues.get("comments").toString();
				foundHazardRef = findHazardTypeRef(hazardTypes, hazardId,  hazardName);

				RoomHazard roomHazard;
				if ( foundHazardRef != null ) {
					roomHazard = new RoomHazard();
					roomHazard.comments = hazardComments;
					roomHazard.hazardTypeRef = foundHazardRef;
					if (BulkFieldUpdateValue.ACTION_ADD.equalsIgnoreCase(hazard.updateAction))
						addedHazardList.add(roomHazard);
					else if (BulkFieldUpdateValue.ACTION_REMOVE.equalsIgnoreCase(hazard.updateAction))
						removedHazardList.add(roomHazard);
					else if (BulkFieldUpdateValue.ACTION_UPDATE.equalsIgnoreCase(hazard.updateAction))
						updatedHazardList.add(roomHazard);
				}
			}

			String errMsg = "Changing room hazards failed due to Space database document update";

			for( Space space : spaces ) {
				boolean isChanged = false;
				if ( !ListUtil.isEmpty(addedHazardList) ) {
					RoomHazard exisitingHazard;
					for( RoomHazard roomHazard : addedHazardList ) {
						exisitingHazard = findExistingRoomHazard(space, roomHazard);
						if ( exisitingHazard  == null ) {
							if ( space.hazards == null ) {
								space.hazards = new ArrayList<>();
							}
							space.hazards.add(roomHazard);
							isChanged = true;
						}
					}
				}

				if ( !ListUtil.isEmpty(removedHazardList) ) {
					RoomHazard exisitingHazard;
					for( RoomHazard roomHazard : removedHazardList ) {
						exisitingHazard = findExistingRoomHazard(space, roomHazard);
						if ( exisitingHazard  != null ) {
							space.hazards.remove(exisitingHazard);
							isChanged = true;
						}
					}
				}

				if ( !ListUtil.isEmpty(updatedHazardList) ) {
					RoomHazard exisitingHazard;
					for( RoomHazard roomHazard : updatedHazardList ) {
						exisitingHazard = findExistingRoomHazard(space, roomHazard);
						if ( exisitingHazard  != null ) {
							exisitingHazard.comments = roomHazard.comments;
							isChanged = true;
						}
					}
				}

				if ( isChanged ) {
					try {
						updateRoom(space);
						result.succeedItems.add(space.getId());
					} catch (ApplicationException ex) {
						FailedItem failedItem = new FailedItem();
						failedItem.id = space.getId();
						failedItem.errorMsg = errMsg;
						result.failedItems.add(failedItem);
					}
				} else {
					result.succeedItems.add(space.getId());
				}
			}
    	}

    	return result;
	}

	private BulkUpdateResult mapBulkUpdateRoomAttributeField(List<BulkFieldUpdateValue> dataValue, List<Space> spaces ) {
    	BulkUpdateResult result = new BulkUpdateResult();

		if ( !ListUtil.isEmpty (dataValue) ) {
			List<RoomAttribute> addedList = new ArrayList<>();
			List<RoomAttribute> removedList = new ArrayList<>();

	        List<AttributeType> attrTypes = lookUpManager.getAllAttributeType();

	        AttributeTypeRef foundAttrTypeRef;
			for (BulkFieldUpdateValue attr : dataValue) {
				String attrId = attr.updateValues.get("id").toString();
				String attrName = attr.updateValues.get("name").toString();
				String attrValue = attr.updateValues.get("value").toString();
				foundAttrTypeRef = findAttributeTypeRef(attrTypes, attrId, attrName);

				RoomAttribute roomAttribute = null;
				if ( foundAttrTypeRef != null ) {
					roomAttribute = new RoomAttribute();
					roomAttribute.value = attrValue;
					roomAttribute.attributeTypeRef = foundAttrTypeRef;
					if (BulkFieldUpdateValue.ACTION_ADD.equalsIgnoreCase(attr.updateAction))
						addedList.add(roomAttribute);
					else if (BulkFieldUpdateValue.ACTION_REMOVE.equalsIgnoreCase(attr.updateAction))
						removedList.add(roomAttribute);
				}
			}

			String errMsg = "Changing room attributes failed due to Space database document update";

			for( Space space : spaces ) {
				boolean isChanged = false;

				if ( !ListUtil.isEmpty(addedList) ) {
					RoomAttribute exisitingAttr;
					for( RoomAttribute roomAttribute : addedList ) {
						exisitingAttr = findExistingRoomAttribute(space, roomAttribute);
						if ( exisitingAttr  == null ) {
							if ( space.attributes == null ) {
								space.attributes = new ArrayList<>();
							}
							space.attributes.add(roomAttribute);
							isChanged = true;
						}
					}
				}

				if ( !ListUtil.isEmpty(removedList) ) {
					RoomAttribute exisitingAttr = null;
					for( RoomAttribute roomAttribute : removedList ) {
						exisitingAttr = findExistingRoomAttribute(space, roomAttribute);
						if ( exisitingAttr  != null ) {
							space.attributes.remove(exisitingAttr);
							isChanged = true;
						}
					}
				}

				if ( isChanged ) {
					try {
						updateRoom(space);
						result.succeedItems.add(space.getId());
					} catch (ApplicationException ex) {
						FailedItem failedItem = new FailedItem();
						failedItem.id = space.getId();
						failedItem.errorMsg = errMsg;
						result.failedItems.add(failedItem);
					}
				} else {
					result.succeedItems.add(space.getId());
				}
			}
        }

    	return result;
	}

	private void mapBulkUpdateRoomPrimaryOccupancyField(List<BulkFieldUpdateValue> dataValue,  Map<String, Object>updatedFields) {
		if ( ListUtil.isEmpty(dataValue) || dataValue.get(0) == null || dataValue.get(0).updateValues == null )
    		throw new ApplicationException("Not define updated primary occupancy");

		Occupant occupant = occupantDao.findById(getBulkUpdateDataValue(dataValue).toString());
    	if ( occupant == null )
    		throw new ApplicationException("Occupant doesn't exist");

		updatedFields.put("occupants.occupantRef", (OccupantRef)occupant.getRef());
  	}



	private BulkUpdateResult mapBulkUpdateRoomOccupancyField(List<BulkFieldUpdateValue> dataValue, List<Space> spaces ) {
		BulkUpdateResult result = new BulkUpdateResult();

		if ( !ListUtil.isEmpty (dataValue) ) {
			List<RoomOccupancy> addedList = new ArrayList<>();
			List<RoomOccupancy> removedList = new ArrayList<>();
			List<RoomOccupancy> updatedList = new ArrayList<>();

			OccupantRef foundOccupantRef = null;
			for (BulkFieldUpdateValue occupancy : dataValue) {
				String occupantId = occupancy.updateValues.get("id").toString();
				Double sharedSpace = 0.0;
				try {
					sharedSpace = stringUtil.convertStringToDouble(occupancy.updateValues.get("sharedSpace").toString());
				} catch(EmptyStackException e) {
				    logger.error("Error Occurred : "+e.getMessage());
                }

				Occupant occupant = occupantDao.findById(occupantId);
				if (occupant != null){
                    foundOccupantRef = occupant.getRef();
                }

				RoomOccupancy roomOccupancy = null;
				if ( foundOccupantRef != null ) {
					roomOccupancy = new RoomOccupancy();
					roomOccupancy.isPrimary = false;
					roomOccupancy.sharedSpace = sharedSpace;
					roomOccupancy.occupantRef = foundOccupantRef;
					if (BulkFieldUpdateValue.ACTION_ADD.equalsIgnoreCase(occupancy.updateAction))
						addedList.add(roomOccupancy);
					else if (BulkFieldUpdateValue.ACTION_REMOVE.equalsIgnoreCase(occupancy.updateAction))
						removedList.add(roomOccupancy);
					else if (BulkFieldUpdateValue.ACTION_UPDATE.equalsIgnoreCase(occupancy.updateAction))
						updatedList.add(roomOccupancy);
				}
			}

			String errMsg = "Changing shared occupancies failed due to room database document update";

			for( Space space : spaces ) {
				boolean isChanged = false;
                boolean failedItemAdded = false;
				RoomOccupancy primaryOccupant = findPrimaryRoomOccupancy(space);
				if (primaryOccupant == null || primaryOccupant.occupantRef == null
						|| StringUtil.isEmptyOrNull(primaryOccupant.occupantRef.id)) {

					FailedItem failedItem = new FailedItem();
					failedItem.id = space.getId();
					failedItem.errorMsg = "Changing shared occupancies failed due to no primary occupant in the room";
					result.failedItems.add(failedItem);
					continue;
				}

				if ( !ListUtil.isEmpty(addedList) ) {
					RoomOccupancy exisitingOccupant = null;
					for( RoomOccupancy roomOccupancy : addedList ) {
						if ( primaryOccupant != null && primaryOccupant.occupantRef.id.equals(roomOccupancy.occupantRef.id) )
							continue;

						exisitingOccupant = findExistingRoomOccupancy(space, roomOccupancy);
						if ( exisitingOccupant  == null ) {
							if ( space.occupants == null ) {
								space.occupants = new ArrayList<RoomOccupancy>();
							}
                            if (checksharedspace(space, roomOccupancy)) {
                                FailedItem failedItem = new FailedItem();
                                failedItem.id = space.getId();
                                failedItem.errorMsg = "The shared occupancy % shared space must be less than the primary occupancy % shared space.";
                                result.failedItems.add(failedItem);
                                failedItemAdded = true;
                                continue;
                            }
							adjustOccupancySharedSpace(space, exisitingOccupant, roomOccupancy, BulkFieldUpdateValue.ACTION_ADD);
							space.occupants.add(roomOccupancy);
							isChanged = true;
						}
					}
				}

				if ( !ListUtil.isEmpty(removedList) ) {
					RoomOccupancy exisitingOccupant = null;
					for( RoomOccupancy roomOccupancy : removedList ) {
                        if (primaryOccupant != null && primaryOccupant.occupantRef.id.equals(roomOccupancy.occupantRef.id)) {
                            FailedItem failedItem = new FailedItem();
                            failedItem.id = space.getId();
                            failedItem.errorMsg = "A Primary Occupant cannot be deleted via Bulk Update.";
                            result.failedItems.add(failedItem);
                            failedItemAdded = true;
                            continue;
                        }

						exisitingOccupant = findExistingRoomOccupancy(space, roomOccupancy);
						if ( exisitingOccupant  != null ) {
							adjustOccupancySharedSpace(space, exisitingOccupant, roomOccupancy, BulkFieldUpdateValue.ACTION_REMOVE);
							space.occupants.remove(exisitingOccupant);
							isChanged = true;
						}
					}
				}

				if ( !ListUtil.isEmpty(updatedList) ) {
					RoomOccupancy exisitingOccupant = null;
					for( RoomOccupancy roomOccupancy : updatedList ) {
						if ( primaryOccupant != null && primaryOccupant.occupantRef.id.equals(roomOccupancy.occupantRef.id) )
							continue;

						exisitingOccupant = findExistingRoomOccupancy(space, roomOccupancy);
						if ( exisitingOccupant  != null ) {
							adjustOccupancySharedSpace(space, exisitingOccupant, roomOccupancy, BulkFieldUpdateValue.ACTION_UPDATE);
							isChanged = true;
						}
					}
				}

				if ( isChanged ) {
					try {
						updateRoom(space);
						result.succeedItems.add(space.getId());
					} catch (ApplicationException ex) {
						FailedItem failedItem = new FailedItem();
						failedItem.id = space.getId();
						failedItem.errorMsg = errMsg;
						result.failedItems.add(failedItem);
					}
				} else {
				    if (!failedItemAdded) {
                        result.succeedItems.add(space.getId());
                    }
				}
			}
		}

		return result;
	}

	private BulkUpdateResult mapBulkUpdateRoomZoneField(List<BulkFieldUpdateValue> dataValue, List<Space> spaces) {
    	BulkUpdateResult result = new BulkUpdateResult();

    	if ( !ListUtil.isEmpty (dataValue) ) {
			List<Zone> addedZoneList = new ArrayList<>();
			List<Zone> removedZoneList = new ArrayList<>();

			for (BulkFieldUpdateValue zone : dataValue ) {
				String zoneId = zone.updateValues.get("id").toString();
				Zone foundZone = zoneDao.findById(zoneId);

				if ( foundZone != null ) {
					if (BulkFieldUpdateValue.ACTION_ADD.equalsIgnoreCase(zone.updateAction))
						addedZoneList.add(foundZone);
					else if (BulkFieldUpdateValue.ACTION_REMOVE.equalsIgnoreCase(zone.updateAction))
						removedZoneList.add(foundZone);
				}
			}

			for( Space space : spaces ) {
				boolean isChanged = false;
				boolean isFailed = false;

				if ( !ListUtil.isEmpty(addedZoneList) ) {
					ZoneRef exisitingZoneRef = null;
					for( Zone zone : addedZoneList ) {
						// change zone only when room has the same facility as the one in updated zone.
			    		if ( space.facilityRef.id.equals(zone.facilityRef.getId())) {
							exisitingZoneRef = findExistingRoomZoneRef(space, zone);
							if ( exisitingZoneRef  == null ) {
								if ( space.zoneRefs == null ) {
									space.zoneRefs = new ArrayList<ZoneRef>();
								}
								space.zoneRefs.add((ZoneRef)zone.getRef());
								isChanged = true;
							}
			    		} else {
			    			FailedItem failedItem = new FailedItem();
							failedItem.id = space.getId();
							failedItem.errorMsg = "Doesn't have the same facility as the one in the updated zone";
							result.failedItems.add(failedItem);
							isFailed = true;
							break;
			    		}
					}
				}

				if ( !isFailed && !ListUtil.isEmpty(removedZoneList) ) {
					ZoneRef exisitingZoneRef = null;
					for( Zone zone : removedZoneList ) {
						exisitingZoneRef = findExistingRoomZoneRef(space, zone);
						if ( exisitingZoneRef  != null ) {
							space.zoneRefs.remove(exisitingZoneRef);
							isChanged = true;
						}
					}
				}

				if ( !isFailed ) {
					if ( isChanged ) {
						try {
							updateRoom(space);
							result.succeedItems.add(space.getId());
						} catch (ApplicationException ex) {
							FailedItem failedItem = new FailedItem();
							failedItem.id = space.getId();
							failedItem.errorMsg = "Changing room zones failed due to Space database document update";
							result.failedItems.add(failedItem);
						}
					} else {
						result.succeedItems.add(space.getId());
					}
				}
			}
    	}

    	return result;
	}

	private ZoneRef findExistingRoomZoneRef(Space space, Zone zone) {
		List<ZoneRef> existingZoneRefs = space.zoneRefs;
		if ( !ListUtil.isEmpty(existingZoneRefs)) {
			for( ZoneRef zoneRef: existingZoneRefs ) {
				if ( zoneRef.id.equals(zone.getId()) )
					return zoneRef;
			}
		}

		return null;
	}

	public BulkUpdateResult bulkSetRoomActiveToRooms(List<String> roomIds) {
		return bulkUpdateActiveStatus(roomIds, true);
	}

	public BulkUpdateResult bulkSetRoomInactiveToRooms(List<String> roomIds) {
		return bulkUpdateActiveStatus(roomIds, false);
	}

  	private BulkUpdateResult bulkUpdateActiveStatus(List<String> roomIds, boolean isActive) {
  		if ( ListUtil.isEmpty(roomIds))
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

		List<Space> spaces = roomDao.findByIds(roomIds);
		if ( ListUtil.isEmpty(spaces))
			throw new ApplicationException(STR_ERR_ROOM_NOT_EXISTS);

        // If room is set active or inactive, discrepancies need to be rerun
        for (Space space : spaces) {
            if (space.isRecordActive != isActive && space.floorRef != null) {
                markDiscrepanciesNotCurrent(space.floorRef.id);
            }
        }

		List<String> foundRoomIds = spaces.stream().map(Space::getId).collect(Collectors.toList());

  		int succeedCount = roomDao.updateRoomsActive(foundRoomIds, isActive);

  		BulkUpdateResult result = new BulkUpdateResult();
  		if ( succeedCount == 0 ) {
  			throw new ApplicationException("All of selected rooms failed in updating room active status" );
  		} else if ( succeedCount == roomIds.size()) {
  			result.succeedItems = roomIds;
  		} else  {
  			String errMsg = "Changing room active status failed due to Space database document update";
  			spaces = roomDao.findByIds(foundRoomIds);

  			for ( Space space : spaces) {
  				if ( space.isRecordActive != isActive ) {
  					FailedItem failedItem = new FailedItem();
  					failedItem.id = space.getId();
  					failedItem.errorMsg = errMsg;
  					result.failedItems.add(failedItem);
  				} else {
  					result.succeedItems.add(space.getId());
  				}
  			}
  		}

  		return result;
  	}

    public List<FloorPlanLegendEntry> getDrawingLegend(String floorId, String legendType) {
	    if (legendType.equals("Department")){
            return getDepartmentLegend(floorId);
        } else if (legendType.equals("Occupant")){
            return getOccupantLegend(floorId);
        } else if (legendType.equals("Room Type")){
	        return getRoomTypeLegend(floorId);
        } else {
	        throw new ApplicationException("Unknown legend type.");
        }
    }


    private List<FloorPlanLegendEntry> getDepartmentLegend(String floorId) {
        List<FloorPlanLegendEntry> departmentLegend = new ArrayList<>();

        List<Space> spaces = getRoomsByFloorId(floorId);

        HashMap<String, String> departmentColorMap = new HashMap<>();

        for (Space space : spaces) {
            if (space.isRecordActive){
                List<OccupantSummary> occupants = getOccupantsByRoomId(space.getId());

                if (occupants != null) {
                    for (OccupantSummary occupant : occupants) {
                        if (occupant.isPrimary) {
                            String color;

                            if (occupant.spaceFillColor != null){
                                color = occupant.spaceFillColor;
                            } else if (departmentColorMap.containsKey(occupant.departmentName)) {
                                color = departmentColorMap.get(occupant.departmentName);
                            } else {
                                // Make sure the color does match any other random colors chosen
                                color = getRandomColor();
                                while (departmentColorMap.containsValue(color)){
                                    color = getRandomColor();
                                }
                            }

                            departmentColorMap.put(occupant.departmentName, color);

                            FloorPlanLegendEntry legendEntry = new FloorPlanLegendEntry();
                            legendEntry.key = occupant.departmentName;
                            legendEntry.roomNumber = space.identifier;
                            legendEntry.color = color;
                            legendEntry.pattern = occupant.spaceFillPattern;

                            departmentLegend.add(legendEntry);
                        }
                    }
                }
            }
        }

        return departmentLegend;
    }

    private List<FloorPlanLegendEntry> getOccupantLegend(String floorId) {
        List<FloorPlanLegendEntry> occupantLegend = new ArrayList<>();

        List<Space> spaces = getRoomsByFloorId(floorId);

        HashMap<String, String> occupantColorMap = new HashMap<>();

        for (Space space : spaces) {
            if (space.isRecordActive){
                List<OccupantSummary> occupants = getOccupantsByRoomId(space.getId());

                if (occupants != null) {
                    for (OccupantSummary occupant : occupants) {
                        if (occupant.isPrimary) {
                            String color;

                            if (occupantColorMap.containsKey(occupant.customerName)) {
                                color = occupantColorMap.get(occupant.customerName);
                            } else {
                                // Make sure the color does match any other random colors chosen
                                color = getRandomColor();
                                while (occupantColorMap.containsValue(color)){
                                    color = getRandomColor();
                                }
                            }

                            occupantColorMap.put(occupant.customerName, color);

                            FloorPlanLegendEntry legendEntry = new FloorPlanLegendEntry();
                            legendEntry.key = occupant.customerName;
                            legendEntry.roomNumber = space.identifier;
                            legendEntry.color = color;

                            occupantLegend.add(legendEntry);
                        }
                    }
                }
            }
        }

        return occupantLegend;
    }

    private List<FloorPlanLegendEntry> getRoomTypeLegend(String floorId) {
        List<FloorPlanLegendEntry> roomTypeLegend = new ArrayList<>();

        List<Space> spaces = getRoomsByFloorId(floorId);

        HashMap<String, String> roomTypeColorMap = new HashMap<>();

        for (Space space : spaces) {
            if (space.isRecordActive) {
                String color;
                if (roomTypeColorMap.containsKey(space.currentSpaceTypeRef.name)) {
                    color = roomTypeColorMap.get(space.currentSpaceTypeRef.name);
                } else {
                    // Make sure the color does match any other random colors chosen
                    color = getRandomColor();
                    while (roomTypeColorMap.containsValue(color)) {
                        color = getRandomColor();
                    }
                    roomTypeColorMap.put(space.currentSpaceTypeRef.name, color);
                }

                FloorPlanLegendEntry legendEntry = new FloorPlanLegendEntry();
                legendEntry.key = space.currentSpaceTypeRef.name;
                legendEntry.roomNumber = space.identifier;
                legendEntry.color = color;
                roomTypeLegend.add(legendEntry);
            }
        }

        return roomTypeLegend;
    }

    private OccupantSummary buildOccupantSummary(Occupant occupant, Space space){
        OccupantSummary occupantSummary = new OccupantSummary();
        occupantSummary.occupantId = occupant.getId();
        occupantSummary.customerId = occupant.customerId;
        occupantSummary.customerName = occupant.customerName;
        occupantSummary.departmentId = occupant.departmentId;
        occupantSummary.departmentName = occupant.departmentName;
        occupantSummary.meprsCode = occupant.meprsCode;
        occupantSummary.officeSymbol = occupant.officeSymbol;
        occupantSummary.spaceFillColor = occupant.spaceFillColor;
        occupantSummary.spaceFillPattern = occupant.spaceFillPattern;
        occupantSummary.siteRef = occupant.siteRef;
        occupantSummary.isActive = occupant.isActive;

        RoomOccupancy roomOccupancy = findRoomOccupancy(occupant.getId(), space.occupants);
        if (roomOccupancy != null) {
            occupantSummary.sharedSpace = roomOccupancy.sharedSpace;
            occupantSummary.sharedRoomSize = (space.measurement.size * (occupantSummary.sharedSpace / 100));
            occupantSummary.isPrimary = roomOccupancy.isPrimary;
        }

        return occupantSummary;
    }

    private void markDiscrepanciesNotCurrent(String floorId) {
        FloorPlanDiscrepancy discrepancy = floorPlanDiscrepancyDao.findFloorPlanDiscrepancyByFloorId(floorId);

        if (discrepancy != null) {
            discrepancy.isCurrent = false;
            floorPlanDiscrepancyDao.update(discrepancy);
        }
    }

    private String getRandomColor(){
        String letters = "0123456789ABCDEF";
        StringBuilder color = new StringBuilder("#");
        for (int i = 0; i < 6; i++) {
            Random random = new Random();
            color.append(letters.charAt(random.nextInt(16)));
        }

        return color.toString();
    }

    public List<Space> getSpacesByFacilityIds(List<String> facilityIds,  Boolean isActive, Boolean isLimitedInfo) {
    	boolean isProjected = isLimitedInfo != null && isLimitedInfo;
        return roomDao.findSpacesByFacilityIds(facilityIds, isActive, isProjected);
    }

    public Floor getCOBieFloor(COBieFloorImportSummary cobieFloorImportSummary) {
        return convertCOBieFloorImportSummaryToFloor(cobieFloorImportSummary);
    }

    public List<Floor> getCOBieFloors(List<COBieFloorImportSummary> cobieFloorImportSummaries) {
        List<Floor> cobieFloors = new ArrayList<>();
        for (COBieFloorImportSummary cobieFloorImportSummary: cobieFloorImportSummaries){
            cobieFloors.add(getCOBieFloor(cobieFloorImportSummary));
        }

        return cobieFloors;
    }

    public Space getCOBieSpace(COBieSpaceImportSummary cobieSpaceImportSummary) {
        return convertCOBieSpaceImportSummaryToSpace(cobieSpaceImportSummary);
    }

    public List<Space> getCOBieSpaces(List<COBieSpaceImportSummary> cobieSpaceImportSummaries) {
	    List<Space> cobieSpaces = new ArrayList<>();
        for (COBieSpaceImportSummary cobieSpaceImportSummary: cobieSpaceImportSummaries){
            cobieSpaces.add(getCOBieSpace(cobieSpaceImportSummary));
        }

        return cobieSpaces;
    }
    
    public String getSubTypeDescription(String spaceTypeId, String subTypeCode) {
        String description = null;
        if (subTypeCode != null) {
            SpaceType spaceType = spaceTypeDao.findById(spaceTypeId);
            if ((spaceType != null) && (!ListUtil.isEmpty(spaceType.subtypes))) {
                for (SpaceCode code : spaceType.subtypes) {
                    if (subTypeCode.equalsIgnoreCase(code.code)) {
                        description = code.description;
                        break;
                    }
                }
            }
        }
        return description;
    }

    public Zone getCOBieZone(COBieZoneImportSummary cobieZoneImportSummary) {
        return convertCOBieZoneImportSummaryToZone(cobieZoneImportSummary);
    }

    public Zone createCOBieZone(COBieZoneImportSummary cobieZoneImportSummary) {
        Zone zone = getCOBieZone(cobieZoneImportSummary);
        zone = addZone(zone);
        for (String roomNumber : cobieZoneImportSummary.roomNumbers) {
            Space space = getRoomByRoomNumber(cobieZoneImportSummary.facilityRef.id, roomNumber);

            if (space != null) {
                if (space.zoneRefs == null) {
                    space.zoneRefs = new ArrayList<>();
                }
                space.zoneRefs.add((ZoneRef) zone.getRef());
                updateRoom(space);
            }
        }
        return zone;
    }
    
    public BulkUpdateResult createCOBieZones(List<COBieZoneImportSummary> cobieZoneImportSummaries) {
        List<Zone> zones = new ArrayList<>();
        for (COBieZoneImportSummary cobieZoneImportSummary : cobieZoneImportSummaries) {
            zones.add(getCOBieZone(cobieZoneImportSummary));
        }

        BulkUpdateResult results = new BulkUpdateResult();

        for (Zone zone : zones) {
            try {
                zone = addZone(zone);

                for (COBieZoneImportSummary cobieZoneImportSummary : cobieZoneImportSummaries) {
                    if (cobieZoneImportSummary.zoneName.equals(zone.name)) {
                        for (String roomNumber : cobieZoneImportSummary.roomNumbers) {
                            Space space = getRoomByRoomNumber(cobieZoneImportSummary.facilityRef.id, roomNumber);

                            if (space != null) {
                                if (space.zoneRefs == null) {
                                    space.zoneRefs = new ArrayList<>();
                                }
                                space.zoneRefs.add((ZoneRef) zone.getRef());
                                updateRoom(space);
                            }
                        }
                    }
                }

                results.succeedItems.add(zone.name);
            } catch (ApplicationException e) {
                logger.error(e);
                FailedItem failedItem = new FailedItem();
                failedItem.id = zone.name;
                failedItem.errorMsg = e.getMessage();
                results.failedItems.add(failedItem);
            }
        }

        return results;
    }

    private Floor convertCOBieFloorImportSummaryToFloor(COBieFloorImportSummary cobieFloorImportSummary){
        Floor floor = new Floor();

        floor.siteRef = cobieFloorImportSummary.siteRef;
        floor.facilityRef = cobieFloorImportSummary.facilityRef;
        floor.identifier = cobieFloorImportSummary.cobieFloorName;
        floor.name = cobieFloorImportSummary.cobieFloorName;
        floor.description = cobieFloorImportSummary.floorDescription;
        floor.elevation = cobieFloorImportSummary.floorElevation;
        floor.height = cobieFloorImportSummary.floorHeight;
        floor.isVacant = false;

        return floor;
    }

    private Space convertCOBieSpaceImportSummaryToSpace(COBieSpaceImportSummary cobieSpaceImportSummary) {
        Space space = new Space();

        space.siteRef = cobieSpaceImportSummary.siteRef;
        space.facilityRef = cobieSpaceImportSummary.facilityRef;
        space.localName = cobieSpaceImportSummary.architectRoomName;
        space.identifier = cobieSpaceImportSummary.localRoomNumber;

        if (cobieSpaceImportSummary.facilityRef != null && cobieSpaceImportSummary.roomFloorNumber != null) {
            Floor floor = floorDao.findByFacilityAndFloorNum(cobieSpaceImportSummary.facilityRef.id, cobieSpaceImportSummary.roomFloorNumber);
            if (floor != null){
                space.floorRef = (FloorRef) floor.getRef();
            }
        }

        if (cobieSpaceImportSummary.roomCode != null){
            space.currentCode = cobieSpaceImportSummary.roomCode;
            space.designCode = cobieSpaceImportSummary.roomCode;

            SpaceType spaceType = spaceTypeDao.findByUniqueField("subtypes.code", cobieSpaceImportSummary.roomCode);
            if (spaceType != null){
                space.currentSpaceTypeRef = (SpaceTypeRef) spaceType.getRef();
                space.designSpaceTypeRef = (SpaceTypeRef) spaceType.getRef();
            }
        }

        space.signageName = cobieSpaceImportSummary.signageName;
        space.isRecordActive = true;

        RoomMeasurement measurement = new RoomMeasurement();
        measurement.size = cobieSpaceImportSummary.roomSize;
        measurement.sizeUnit = EMeasurementUnit.SF;
        measurement.perimeter = cobieSpaceImportSummary.roomPerimeter;
        measurement.perimeterUnit = EMeasurementUnit.FT;
        measurement.usableHeight = cobieSpaceImportSummary.usableHeight;
        measurement.usableHeightUnit = EMeasurementUnit.FT;
        space.measurement = measurement;

        List<Occupant> occupants = occupantDao.findByCustomerNameAndDepartmentName(cobieSpaceImportSummary.serviceName,
                cobieSpaceImportSummary.departmentName, cobieSpaceImportSummary.siteRef.id, true);

        if (occupants != null && !occupants.isEmpty()) {
            RoomOccupancy roomOccupancy = new RoomOccupancy();
            roomOccupancy.isPrimary = true;
            roomOccupancy.sharedSpace = 100.0;
            roomOccupancy.occupantRef = occupants.get(0).getRef();
            space.occupants = new ArrayList<>();
            space.occupants.add(roomOccupancy);
        }

        RoomCleaningRequirement cleaningRequirement = new RoomCleaningRequirement();
        cleaningRequirement.areaCleanedUom = EMeasurementUnit.SF;
        space.cleaningReq = cleaningRequirement;

        return space;
    }

    private Zone convertCOBieZoneImportSummaryToZone(COBieZoneImportSummary cobieZoneImportSummary){
        Zone zone = new Zone();

        zone.facilityRef = cobieZoneImportSummary.facilityRef;
        zone.name = cobieZoneImportSummary.zoneName;
        zone.description = cobieZoneImportSummary.zoneDescription;

        ZoneType zoneType = zoneTypeDao.findByName(cobieZoneImportSummary.zoneCategory);
        if (zoneType != null){
            zone.zoneTypeRef = (ZoneTypeRef) zoneType.getRef();
        }

        return zone;
    }

    public List<Occupant> getActiveOccupantsByManagedByNode(String managedByNodeId){
	    return occupantDao.findActiveOccupantsByManagedByNode(managedByNodeId);
    }

    public COBieFileImport getCOBieFileImportsById(String cobieFileImportId) {
	    return cobieFileImportDao.findById(cobieFileImportId);
    }

    public List<SpaceRef> getSpaceRefListByRoomNumberList(String facilityId, List<String> roomNumberList) {
	    List<Space> spaceList = roomDao.getSpaceRecordsByRoomNumberList(facilityId, roomNumberList);
	    List<SpaceRef> spaceRefList = new ArrayList<>();
	    for (Space space : spaceList) {
	        spaceRefList.add(space.getRef());
        }
	    return spaceRefList;
    }

    public AttributeType getRoomAttributeType(String attributeType, String attributeName) {
	    return attributeTypeDao.findByTypeAndName(attributeType, attributeName);
    }

    public HazardType getRoomHazardType(String attributeValue) {
	    return hazardTypeDao.findByName(attributeValue);
    }

    public SpaceType getSpaceTypeBySubtype(String code) {
        return spaceTypeDao.findBySubtype(code);
    }

    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
    	return roomDao.syncFacilityManagedByNodeRef(facilityId, organizationRef);
    }

    public Floor getFloorByFloorNumber(String facilityId, String floorNumber) {
        return floorDao.getFloorByFloorNumber(facilityId, floorNumber);
    }

    public Zone updateCOBieZone(COBieZoneImportSummary cobieZoneImportSummary) {
        Zone zoneToImport = getCOBieZone(cobieZoneImportSummary);
        String facilityId = zoneToImport.facilityRef.id;
        String zoneTypeId = zoneToImport.zoneTypeRef.id;
        Zone zone = getFacilityZoneByTypeId(facilityId, zoneTypeId);
        zone = mergeZoneChanges(zone, zoneToImport);
        zone = updateZone(zone);
        for (String roomNumber : cobieZoneImportSummary.roomNumbers) {
            Space space = getRoomByRoomNumber(cobieZoneImportSummary.facilityRef.id, roomNumber);

            if (space != null) {
                if (space.zoneRefs == null) {
                    space.zoneRefs = new ArrayList<>();
                }
                ZoneRef zoneRef = (ZoneRef) zone.getRef();
                clearExistingZoneType(space.zoneRefs, zoneRef.zoneTypeRef.name);
                space.zoneRefs.add(zoneRef);
                updateRoom(space);
            }
        }
        return zone;
    }

    public Zone getFacilityZoneByTypeId(String facilityId, String zoneTypeId) {
        return zoneDao.getFacilityZoneByTypeId(facilityId, zoneTypeId);
    }

    protected boolean zoneExists(Zone zone) {
        Zone result = zoneDao.findByName(zone.name, zone.facilityRef.id, zone.zoneTypeRef.id);
        return (result != null);
    }

    protected Zone mergeZoneChanges(Zone zone, Zone zoneToImport) {
        zone.description = zoneToImport.description;
        zone.name = zoneToImport.name;
        return zone;
    }

    protected void clearExistingZoneType(List<ZoneRef> zoneRefs, String zoneTypeName) {
        Iterator<ZoneRef> iterator = zoneRefs.iterator();
        while (iterator.hasNext()) {
            ZoneRef zr = iterator.next();
            if (zr.zoneTypeRef.name.equalsIgnoreCase(zoneTypeName)) {
                iterator.remove();
            }
        }
    }
}
