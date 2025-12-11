package logicole.servers.asset.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.schedule.Review;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleBusinessContact;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Dependent
public class ScheduleDao extends BaseAssetDao<Schedule> {

    @Inject
    private StringUtil stringUtil;

    private static final String ID = "_id";
    private static final String COLLECTION_NAME = "Schedule";
    private static final boolean ALLOW_DELETE = false;
    private static final String ASSET_REF_ID = "assetRefs.id";
    private static final String ASSET_GROUP_REF_ID = "assetGroupRef.id";
    private static final String FACILITY_REF_ID = "facilityRef.id";
    private static final String ROOM_REF_ID = "roomRefs.id";
    private static final String MANAGED_BY_ORGANIZATION_REF = "managedByOrganizationRef";

    private static final String SPACE_REF_LIST = "spaceRefs";
    private static final String SPACE_REF_ELEMENT = SPACE_REF_LIST + ".$[element]";
    private static final String SPACE_REF_ID = SPACE_REF_LIST + ".id";

    public ScheduleDao() {
        super(Schedule.class, COLLECTION_NAME, ScheduleRef.class, ALLOW_DELETE);
    }

    public List<Schedule> getSchedulesByAssetId(String assetId) {
        Query<Schedule> query = getQuery();
        query.or(
                query.criteria(ASSET_REF_ID).equal(assetId),
                query.criteria(ASSET_GROUP_REF_ID).equal(assetId)
        );
        return query.asList();
    }

    public List<Schedule> getSchedulesByAssetGroupId(String assetGroupId) {
        Query<Schedule> query = getQuery();
        query.criteria(ASSET_GROUP_REF_ID).equal(assetGroupId);
        return query.asList();
    }

    public List<Schedule> getSchedulesByAssetIds(List<String> assetIds) {
        Query<Schedule> query = getQuery();
        query.field(ASSET_REF_ID).in(assetIds);
        return query.asList();
    }

    public ScheduleRef findScheduleRefbyId(String id) {
        // Grabs just the ref...optimized for performance for data migration
        Query<Schedule> query = getQuery();
        query.field(ID).equal(new ObjectId(id));
        query.project(ID, true);
        query.project("scheduleIdentifier", true);
        Schedule schedule = query.findFirst();
        if (schedule == null) {
            throw new ApplicationException(String.format("Schedule %s not found", id));
        }
        return schedule.getRef();
    }

    public List<Schedule> findBySiteDodaacAndDmlssScheduleSerial(String siteDodaac, Integer dmlssScheduleSerial) {
        Query<Schedule> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(siteDodaac);
        query.field("dmlssScheduleSerial").equal(dmlssScheduleSerial);
        return query.asList();
    }

    public List<Schedule> getSchedulesByBusinessContact(BusinessContact businessContact) {
        Query<Schedule> query = getQuery();
        query.criteria("scheduleBusinessContact.businessContactRef.id").equal(businessContact.getId());
        return query.asList();
    }

    public boolean schedulesExistForMaintenanceProcedure(String maintenanceProcedureId) {
        boolean retVal = false;
        Query<Schedule> query = getQuery();
        query.field("maintenanceProcedureRef.id").equal(maintenanceProcedureId);
        query.field("_metadata.isDeleted").equal(false);
        Schedule schedule = query.get();
        if (schedule != null) {
            retVal = true;
        }
        return retVal;
    }

    public Schedule addNote(String id, Note note) {
        Query<Schedule> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        note.noteId = stringUtil.getUUID();
        updateOperations.push("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public Schedule saveNote(String id, Note note) {
        Query<Schedule> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        query.field("notes.noteId").equal(note.noteId);
        updateOperations.set("notes.$", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public Schedule removeNote(String id, Note note) {
        Query<Schedule> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.pull("notes", note);

        return findOneAndUpdate(query, updateOperations);
    }

    public List<String> getScheduleIdsByMaintenanceProcedureId(String maintenanceProcedureId) {
        Query<Schedule> query = getQuery();
        query.field("maintenanceProcedureRef.id").equal(maintenanceProcedureId);
        query.project("_id", true);
        List<Schedule> schedules = query.asList();
        return schedules.stream().map(PersistedEntity::getId).collect(Collectors.toList());
    }

    public List<Schedule> getYearlyAndMonthlySchedulesByAssetAndSkill(String assetId,
                                                                      String skillId,
                                                                      String scheduleIdToExclude) {
        Query<Schedule> query = getQuery();
        query.or(
                query.criteria(ASSET_REF_ID).equal(assetId),
                query.criteria(ASSET_GROUP_REF_ID).equal(assetId)
        );
        query.field("maintenanceProcedureRef.skillRef.id").equal(skillId);
        query.or(
                query.and(
                        query.criteria("recurrence.recurrenceType").equal(ERecurrenceType.ANNUALLY.toString()),
                        query.criteria("recurrence.recurEvery").equal(1)
                ),
                query.criteria("recurrence.recurrenceType").equal(ERecurrenceType.MONTHLY.toString())
        );
        if (scheduleIdToExclude != null) {
            query.field("_id").notEqual(new ObjectId(scheduleIdToExclude));
        }
        return query.asList();
    }

    public int bulkUpdateBusinessContact(List<ObjectId> ids, ScheduleBusinessContact scheduleBusinessContact) {
        Query<Schedule> query = getQuery();
        query.field("_id").in(ids);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("scheduleBusinessContact", scheduleBusinessContact);

        return update(query, updateOperations);
    }

    public int bulkUpdateQualityAssurance(List<ObjectId> ids, boolean isQuality) {
        Query<Schedule> query = getQuery();
        query.field("_id").in(ids);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("isQualityAssuranceRequired", isQuality);

        return update(query, updateOperations);
    }

    public int bulkUpdateQualityControl(List<ObjectId> ids, boolean isQuality) {
        Query<Schedule> query = getQuery();
        query.field("_id").in(ids);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("isQualityControlRequired", isQuality);

        return update(query, updateOperations);
    }

    public int bulkUpdateFundingSource(List<ObjectId> ids, RealPropertyFunding laborFunding, RealPropertyFunding materialFunding) {
        Query<Schedule> query = getQuery();
        query.field("_id").in(ids);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("laborFunding", laborFunding);

        if (materialFunding != null && materialFunding.projectFundingNodeRef != null && materialFunding.expenseFundingNodeRef != null
                && materialFunding.commodityCodeRef != null && materialFunding.projectFundingNodeRef.getId() != null
                && materialFunding.expenseFundingNodeRef.getId() != null && materialFunding.commodityCodeRef.getId() != null) {
            updateOperations.set("materialFunding", materialFunding);
        }

        return update(query, updateOperations);
    }

    public int bulkDeleteMaterialFundingSource(List<ObjectId> ids) {
        Query<Schedule> query = getQuery();
        query.field("_id").in(ids);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("materialFunding", null);

        return update(query, updateOperations);
    }

    public Schedule setReview(String id, Review review) {
        Query<Schedule> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("review", review);

        return this.findOneAndUpdate(query, updateOperations);
    }

    public int deleteAssetRef(AssetRef assetRef) {
        return this.updateAssetRef(assetRef, EDataReferenceEventType.DELETE);
    }

    public int updateAssetRef(AssetRef assetRef) {
        return this.updateAssetRef(assetRef, EDataReferenceEventType.UPDATE);
    }

    private int updateAssetRef(AssetRef assetRef, EDataReferenceEventType dataReferenceEventType) {
        Query<Schedule> query = getQuery();
        query.field(ASSET_REF_ID).equal(assetRef.id);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set("assetRefs.$", null);
        } else {
            updateOperations.set("assetRefs.$", assetRef);
        }

        return update(query, updateOperations);
    }

    public int updateAssetGroupRef(AssetGroupRef assetGroupRef) {
        Query<Schedule> query = getQuery();
        query.field(ASSET_GROUP_REF_ID).equal(assetGroupRef.id);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("assetGroupRef", assetGroupRef);

        return update(query, updateOperations);
    }

    public int updateFacilityRef(FacilityRef facilityRef) {
        Query<Schedule> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityRef.id);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("facilityRef", facilityRef);

        return update(query, updateOperations);
    }

    public int deleteFacilityRef(FacilityRef facilityRef) {
        Query<Schedule> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityRef.id);

        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        updateOperations.set("facilityRef", null);

        return update(query, updateOperations);
    }

    public List<String> findIdsByScheduleIdentifier(String scheduleIdentifier) {
        List<String> ids = new ArrayList<>();
        Query<Schedule> query = getQuery();
        query.field("scheduleIdentifier").equal(scheduleIdentifier);
        query.project("_id", true);
        List<Schedule> schedules = query.asList();
        schedules.forEach(s ->
                ids.add(s.getId())
        );
        return ids;
    }

    public long getActiveScheduleCountByAssetId(String assetId) {
        Query<Schedule> query = getQuery();
        query.field(ASSET_REF_ID).equal(assetId);
        query.or(
                query.field("endDate").doesNotExist(),
                query.field("endDate").greaterThan(new Date())
        );
        return query.count();
    }

    public void addAssetToSchedule(AssetRef ref, String id) {
        Query<Schedule> query = getQuery();
        query.field(ASSET_REF_ID).equal(id);

        UpdateOperations<Schedule> ops = getDatabaseOperation();
        ops.push("assetRefs", ref);

        update(query, ops);
    }

    public void removeAssetFromSchedule(AssetRef ref, String id) {
        Query<Schedule> query = getQuery();
        query.field(ASSET_REF_ID).equal(id);

        UpdateOperations<Schedule> ops = getDatabaseOperation();
        ops.pull("assetRefs", ref);

        update(query, ops);
    }


    public int updateSpaceRef(SpaceRef spaceRef, EDataReferenceEventType dataReferenceEventType) {
        Query<Schedule> query = getQuery();
        query.field(SPACE_REF_ID).equal(spaceRef.id);
        UpdateOperations<Schedule> updateOperations = getDatabaseOperation();
        if (EDataReferenceEventType.DELETE.equals(dataReferenceEventType)) {
            updateOperations.set(SPACE_REF_ELEMENT, null);
        } else if (EDataReferenceEventType.UPDATE.equals(dataReferenceEventType)) {
            updateOperations.set(SPACE_REF_ELEMENT, spaceRef);
        } else {
            return 0;
        }

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(
                Collections.singletonList(Filters.eq("element.id", spaceRef.getId())));

        return this.update(query, updateOperations, options);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_ORGANIZATION_REF, organizationRef);
    }
}
