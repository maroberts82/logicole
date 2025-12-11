package logicole.servers.spacemanagement.dao;

import com.mongodb.BasicDBObject;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
import logicole.common.datamodels.space.OccupantRef;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.lookupdata.SpaceTypeRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Dependent
public class RoomDao extends BaseSpaceDao<Space> {

    private static final String COLLECTION_NAME = "Space";
    private static final String ID_FIELD = "_id";
    private static final String CUSTOM_FIELD_VALUES = "customFieldValues";
    private static final String CUSTOM_FIELD_VALUES_REF = CUSTOM_FIELD_VALUES + ".customFieldRef";
    private static final String CUSTOM_FIELD_VALUES_REF_ID = CUSTOM_FIELD_VALUES_REF + ".id";
    private static final String IS_ACTIVE = "isRecordActive";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";
    private static final String MANAGED_BY_REF_ID = "managedByNodeRef.id";
    private static final String MANAGED_BY_REF = "managedByNodeRef";
    private static final String TAG_REF_LIST_NAME = "tagRefList";
    private static final String TAG_REF_LIST_ID_NAME = TAG_REF_LIST_NAME + ".id";
    private static final String IS_DELETED = "_metadata.isDeleted";
    private static final String OCCUPANTS = "occupants";
    private static final String OCCUPANTS_OCCUPANT_REF = OCCUPANTS + ".occupantRef";
    private static final String OCCUPANTS_OCCUPANT_REF_ID = OCCUPANTS_OCCUPANT_REF + ".id";
    private static final String DMISID_REF = "dmisIdRef";

    public RoomDao() {
        super(Space.class, COLLECTION_NAME, SpaceRef.class);
    }

    public List<Space> findActive(Boolean isActive) {
        Query<Space> query = getQuery();
        query.field("isRecordActive").equal(isActive);
        return query.asList();
    }

    public List<Space> findRoomsByDodaac(String dodaac) {
        Query<Space> query = getQuery();
        query.field("siteDodaac").equalIgnoreCase(dodaac);
        return query.asList();
    }

    public List<Space> findRoomsByFacilityId(String facilityId) {
        Query<Space> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public List<Space> findRoomsByFacilityIds(List<String> facilityIds) {
        Query<Space> query = getQuery();
        query.field("facilityRef.id").in(facilityIds);
        return query.asList();
    }

    public List<Space> findRoomsByOccupantIds(List<String> occupantIds) {
        Query<Space> query = getQuery();
        query.field("occupants.occupantRef.id").in(occupantIds);
        return query.asList();
    }

    public long getRoomStatusCountByFacilityId(String facilityId, Boolean isActive) {
        Query<Space> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field(IS_ACTIVE).equal(isActive);
        return query.count();
    }

    public List<Space> findRoomsByFloorId(String floorId) {
        Query<Space> query = getQuery();
        query.field("floorRef.id").equal(floorId);
        return query.asList();
    }

    public List<Space> findRoomsByOccupantId(String occupantId) {
        Query<Space> query = getQuery();
        query.field("occupants.occupantRef.id").equal(occupantId);
        return query.asList();
    }

    public Space findBySerialAndDodaac(Integer roomSerial, String siteDodaac) {
        Query<Space> query = getQuery();
        query.field("dmlssRoomSerial").equal(roomSerial);
        query.field("siteDodaac").equal(siteDodaac);
        return query.get();
    }

    public int updateRoomsActive(List<String> ids, boolean isActive) {
        Query<Space> query = getQueryByIds(ids);

        UpdateOperations<Space> ops = getDatabaseOperation();
        ops.set("isRecordActive", isActive);

        return update(query, ops);
    }

    public long setRoomsActiveByFacilityIds(List<String> facilityIds) {
        Query<Space> query = getQuery();
        query.field(FACILITY_REF_ID).in(facilityIds);
        query.field(IS_ACTIVE).equal(false);

        UpdateOperations<Space> op = getDatabaseOperation();
        op.set(IS_ACTIVE, true);

        return update(query, op);
    }

    public int updateRoomsCurrentRoomTypeAndCode(List<String> ids, SpaceTypeRef roomTypeRef, String updatedCode) {
        Query<Space> query = getQueryByIds(ids);

        UpdateOperations<Space> ops = getDatabaseOperation();
        ops.set("currentRoomTypeRef", roomTypeRef);
        ops.set("currentCode", updatedCode);

        return update(query, ops);
    }
    
    public int updateRoomsDesignRoomTypeAndCode(List<String> ids, SpaceTypeRef roomTypeRef, String updatedCode) {
        Query<Space> query = getQueryByIds(ids);

        UpdateOperations<Space> ops = getDatabaseOperation();
        ops.set("designRoomTypeRef", roomTypeRef);
        ops.set("designCode", updatedCode);

        return update(query, ops);
    }

    public int updateRoomsAuditData(List<String> ids, String lastAuditBy, Date lastAuditDate) {
        Query<Space> query = getQueryByIds(ids);

        UpdateOperations<Space> ops = getDatabaseOperation();
        ops.set("lastAuditBy", lastAuditBy);
        ops.set("lastAuditDate", lastAuditDate);

        return update(query, ops);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        List<Space> recordsWithCustomFieldValues = getSpaceRecordsByCustomFieldId(customFieldId);
        return !(recordsWithCustomFieldValues == null || recordsWithCustomFieldValues.isEmpty());
    }

    public List<Space> getSpaceRecordsByCustomFieldId(String customFieldId) {
        Query<Space> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldId);
        return query.asList();
    }

    public Space saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        Query<Space> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));

        UpdateOperations<Space> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES, customFieldValues);

        this.update(query, op);
        return this.findById(id);
    }

    public Space saveCustomFieldRefList(String spaceId, List<CustomFieldValue> customFieldValues) {
        Query<Space> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(spaceId));

        UpdateOperations<Space> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES, customFieldValues);

        this.update(query, op);
        return this.findById(spaceId);
    }

    public int updateCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<Space> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<Space> op = getDatabaseOperation();
        op.set(CUSTOM_FIELD_VALUES + ".$.customFieldRef", customFieldRef);

        return update(query, op);
    }

    public int deleteCustomFieldRefs(CustomFieldRef customFieldRef) {
        Query<Space> query = getQuery();
        query.field(CUSTOM_FIELD_VALUES_REF_ID).equal(customFieldRef.getId());

        UpdateOperations<Space> databaseOperation = getDatabaseOperation();
        databaseOperation.pull(CUSTOM_FIELD_VALUES, new BasicDBObject("customFieldRef.id", customFieldRef.getId()));

        return update(query, databaseOperation);
    }

    public int bulkUpdateMultiRoomFields(List<String> ids, Map<String, Object>updatedFields) {
        Query<Space> query = getQueryByIds(ids);

        UpdateOperations<Space> ops = getDatabaseOperation();
        Entry<String, Object> primaryOccupantField = null;
        for ( Entry<String, Object> field : updatedFields.entrySet()) {
        	if ( "occupants.occupantRef".equals(field.getKey())) {
        		primaryOccupantField = field;
        	}
        	else {
        		ops.set(field.getKey(),  field.getValue());
        	}
        }

        if ( primaryOccupantField != null ) {
        	String primaryFieldName = "occupants.$[element].occupantRef";
    		ops.set(primaryFieldName,  primaryOccupantField.getValue());
    		
    		UpdateOptions updateOptions = new UpdateOptions();
    	    updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.isPrimary", true)));
        	return update(query, ops, updateOptions);
        }
        else {
        	return update(query, ops);
        }
    }
    
    public List<Space> searchRooms(String searchInput, List<String> searchFieldNames, int limit) {

        String trimmedSearchData = searchInput.trim();
        String escapedSearchString = StringUtil.escapeRegExSpecialCharacters(trimmedSearchData);

        Pattern pattern = Pattern.compile(escapedSearchString, Pattern.CASE_INSENSITIVE);

        Query<Space> query = this.getQuery();

        query.limit(limit);
        List<Constraint> constraints = new ArrayList<>();
        for (String fieldName : searchFieldNames) {
            constraints.add(query.criteria(fieldName.trim()).regexMatchIgnoreCase(pattern.pattern()));
        }
        query.or(constraints);

        return query.asList();
    }

    public List<Space> findSpacesByFacilityIds(List<String> facilityIds, Boolean isActive, boolean isProjected) {
        Query<Space> query = getQuery();
        query.criteria(IS_DELETED).notEqual(true);
        query.field(FACILITY_REF_ID).in(facilityIds);
        if (isActive != null) {
            query.field(IS_ACTIVE).equal(isActive);
        }
        
        if (isProjected) {
        	projectRequiredFields(query);
        }

        return query.asList();
    }

    public List<RoomSummary> getSpacesByAuditDateRange(Date startDate, Date endDate, List<String> facilityIds) {

        String matchString = "{$match: {$and: [";
        matchString += "{$or: [{isRecordActive: true},{isRecordActive: null}, {isRecordActive: {$exists: false}}]},";
        matchString += "{$or: [{'_metadata.isDeleted': false},{'_metadata.isDeleted': null}, {'_metadata.isDeleted': {$exists: false}}]}";
        if (!ListUtil.isEmpty(facilityIds)) {
            String facilityIdCsv = String.join(",", facilityIds.stream()
                    .map(id -> ("'" + id + "'"))
                    .collect(Collectors.toList()));
            matchString +=", {'facilityRef.id': {$in: [" + facilityIdCsv + "]}}";
        }

        if (startDate != null) {
            matchString += ", {lastAuditDate: {$gte: ISODate('" + startDate.toInstant() + "')}}";
        }
        if (endDate != null) {
            matchString += ", {lastAuditDate: {$lte: ISODate('" + endDate.toInstant() + "')}}";
        }
        matchString += "]}}";
        Document match = Document.parse(matchString);

        Document addFields = Document.parse("{" +
                "   $addFields: {" +
                "      'primaryOrganization': {" +
                "         $arrayElemAt: [" +
                "            {" +
                "               $filter: {" +
                "                  input: '$occupants'," +
                "                  as: 'occupant'," +
                "                  cond: {$eq: ['$$occupant.isPrimary', true]}" +
                "               }" +
                "            }, 0" +
                "         ]" +
                "      }" +
                "   }" +
                "}");

        Document project = Document.parse("{" +
                "   $project: {" +
                "      '_id': 1," +
                "      'siteName': '$siteRef.name'," +
                "      'facilityName': '$facilityRef.name'," +
                "      'facilityNumber': '$facilityRef.facilityNumber'," +
                "      'floorNumber': '$floorRef.identifier'," +
                "      'roomName': '$localName'," +
                "      'roomNumber': '$identifier'," +
                "      'localRoomNumber': '$localNumber'," +
                "      'roomType': '$currentSpaceTypeRef.name'," +
                "      'primaryRoomSize': '$measurement.size'," +
                "      'primaryOrganizationName': '$primaryOrganization.occupantRef.customerName'," +
                "      'dmisName': {$concat: ['$dmisIdRef.dmisId', ' - ', '$dmisIdRef.facilityName']}," +
                "      'isRoomActive': '$isRecordActive'," +
                "      'zoneRefName': {" +
                "         $reduce: {" +
                "            input: '$zoneRefs'," +
                "            initialValue: ''," +
                "            in: { $concat : ['$$value', {'$cond': {'if':{ '$eq': ['$$value', '']}, 'then':'', 'else':', '}}, '$$this.name'] }" +
                "         }" +
                "      }," +
                "      'lastAuditDate': 1," +
                "      'lastAuditBy': 1," +
                "      'categoryCode': {$concat: ['$categoryCodeRef.code', ' - ', '$categoryCodeRef.name']}," +
                "      'currentCode': 1," +
                "      'currentRoomType': '$currentSpaceTypeRef.name'," +
                "      'designCode': 1," +
                "      'designRoomType': '$designSpaceTypeRef.name'," +
                "      'signageName': 1," +
                "      'tagRefList': 1," +
                "      'isVacant': 1" +
                "   }" +
                "}");

        List<Document> pipeline = Arrays.asList(match, addFields, project);

        List<RoomSummary> aggregation = aggregate(pipeline, RoomSummary.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());

        return aggregation;
    }

    public List<Space> findRoomsByFacilityIdAndZoneId(String facilityId, String zoneId) {
        Query<Space> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        query.field("zoneRefs.id").equal(zoneId);
        query.field("isRecordActive").equal(true);
        return query.asList();
    }

    public List<Space> getSpaceRecordsByRoomNumberList(String facilityId, List<String> roomNumberList) {
        Query<Space> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        query.field("identifier").in(roomNumberList);
        return query.asList();
    }

    private void projectRequiredFields(Query<Space> query) {
		query.project("identifier", true);
		query.project("localName", true);
		query.project("siteRef", true);
		query.project("facilityRef", true);
		query.project("isRecordActive", true);
		query.project("currentCode", true);
		query.project("floorRef.name", true);

		query.project("currentSpaceTypeRef.name", true);
	}
    
    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_REF, organizationRef);
    }

    public int updateOccupantRefs(OccupantRef occupantRef) {
        Query<Space> query = getQuery();
        query.criteria(OCCUPANTS_OCCUPANT_REF_ID).equal(occupantRef.id);
        UpdateOperations<Space> databaseOperation = getDatabaseOperation();
        databaseOperation.set(OCCUPANTS + ".$.occupantRef", occupantRef);
        return update(query, databaseOperation);
    }
    
    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef managedBy) {
    	 Query<Space> query = getQuery();
         query.field(FACILITY_REF_ID).equal(facilityId);
         UpdateOperations<Space> organizationRefOps = getDatabaseOperation();
         organizationRefOps.set(MANAGED_BY_REF, managedBy);
         return update(query, organizationRefOps);
    }


    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    public int updateTagRefs(TagRef tagRef) {
        return updateArrayRefs(TAG_REF_LIST_NAME, tagRef);
    }

    public int updateDmisIdRefs(DmisIdRef dmisIdRef) {
        return updateRefs(DMISID_REF, dmisIdRef);
    }
}
