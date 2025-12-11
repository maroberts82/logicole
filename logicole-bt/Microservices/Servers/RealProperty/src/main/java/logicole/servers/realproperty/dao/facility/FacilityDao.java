package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class FacilityDao extends BaseRealPropertyDao<Facility> {

    private static final String COLLECTION_NAME = "Facility";
    private static final String MANAGED_BY_REF = "managedByNodeRef";
    private static final String MANAGED_BY_REF_ID = MANAGED_BY_REF + ".id";
    private static final String MANAGED_BY_REF_ANCESTRY = MANAGED_BY_REF + ".ancestry";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String SITE_REF_RPSUID = SITE_REF + ".rpsuid";
    private static final String IS_ACTIVE = "isFacilityActive";
    private static final String IS_DELETED = "_metadata.isDeleted";
   
    public FacilityDao() {
        super(Facility.class, COLLECTION_NAME, FacilityRef.class);
    }

    public Facility findByUID(String uid) {
        Query<Facility> query = this.getQuery();
        query.field("facilityRpuid").equal(uid);
        return query.get();
    }

    public List<String> getFacilityIdListByUserOrgId(String userNodeId, String selectedStatus) {
        Query<Facility> query = getQueryForType();
        query.criteria(IS_DELETED).notEqual(true);
        if ("ACTIVE".equalsIgnoreCase(selectedStatus)) {
            query.criteria(IS_ACTIVE).notEqual(false);
        } else if ("INACTIVE".equalsIgnoreCase(selectedStatus)) {
            query.criteria(IS_ACTIVE).equal(false);
        }
        if (!isRootOrDevUser(userNodeId)) {
            query.field(MANAGED_BY_REF_ANCESTRY).regexMatchIgnoreCase(userNodeId);
        }
        query.project("_id", true);
        return query.asList(Facility.class).stream().map(PersistedEntity::getId).collect(Collectors.toList());
    }

    public List<Facility> findByRpsuid(String rpsuid, String userNodeId, Boolean isActive) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_RPSUID).equal(rpsuid);
        if (!isRootOrDevUser(userNodeId)) {
            query.field(MANAGED_BY_REF_ANCESTRY).contains(userNodeId);
        }
        if (isActive != null) {
            query.field(IS_ACTIVE).equal(isActive.booleanValue());
        }
        return query.asList();
    }

    public List<Facility> findBySiteId(String siteId, String userNodeId, Boolean isActive) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_ID).equal(siteId);
        if (!isRootOrDevUser(userNodeId)){
        	query.field(MANAGED_BY_REF_ANCESTRY).contains(userNodeId);
        }
        if (isActive != null) {
        	query.field(IS_ACTIVE).equal(isActive.booleanValue());
        }
        return query.asList();
    }

    public List<Facility> findActiveFacilityBySiteIds(List<String> ids, boolean project, int limit) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_ID).in(ids);
        query.field(IS_ACTIVE).equal(true);
        if (project) query.project("_id", true);
        if (limit > 0) {
            query.limit(limit);
        }
        return query.asList();
    }

    public List<Facility> findActiveFacilityByRpsuid(String rpsuid) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_RPSUID).equal(rpsuid);
        query.field(IS_ACTIVE).equal(true);
        query.project("_id", true);
        return query.asList();
    }

    public Long activeFacilityCountBySiteIds(List<String> siteIds) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_ID).in(siteIds);
        query.field(IS_ACTIVE).equal(true);
        return query.count();
    }

    public Integer findactiveFacilitiesBySiteIds(List<String> siteIds) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_ID).in(siteIds);
        query.field(IS_ACTIVE).equal(true);
        query.project("_id", true);
        return query.asList().size();
    }

    public Integer activeFacilityCountBySiteId(String siteId) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_RPSUID).equal(siteId);
        query.field(IS_ACTIVE).equal(true);
        query.project("_id", true);
        return query.asList().size();
    }

    public Facility getdmlssFacility(String sitedodaac){
        Query<Facility> query = this.getQuery();
        query.field("siteDodaac").equal(sitedodaac);
        query.order(Sort.descending("dmlssFacilitySerial"));
        List<Facility> facilityList = query.asList();
        Facility retVal = null;

        if (!facilityList.isEmpty()) {
            retVal = facilityList.get(0);
        }
        return retVal;
    }

    public List<String> getDistinct(String fieldName) {
        Query<Facility> query = this.getQuery();
        query.field(fieldName).exists();

        return distinct(String.class, query.getFilter(), fieldName);
    }

    public Facility findByDmlssSerial(String siteDodaac, Integer dmlssFacilitySerial) {
        Query<Facility> query = this.getQuery();
        query.field("siteDodaac").equal(siteDodaac);
        query.field("dmlssFacilitySerial").equal(dmlssFacilitySerial);
        return query.get();
    }

    public Facility findBySerialAndDodaac(String dmlssFacilitySerial, String siteDodaac) {
        return findBySerialAndDodaac(Integer.parseInt(dmlssFacilitySerial), siteDodaac);
    }

    public Facility findBySerialAndDodaac(Integer dmlssFacilitySerial, String siteDodaac) {
        Query<Facility> query = this.getQuery();
        query.field("dmlssFacilitySerial").equal(dmlssFacilitySerial);
        query.field("siteDodaac").equal(siteDodaac);
        return query.get();
    }

    public Integer facilityHistoricEvalReqCount(List<String> ids,  Date historicDueDate ) {
        Query<Facility> query = this.getQuery();

        query.field(SITE_REF_ID).in(ids);
        query.field(IS_ACTIVE).equal(true);
        query.project("_id", true);
        query.field("yearBuilt").exists();
        query.field("rpaHistoricStatusRef.code").equal("NEV");
        query.field("yearBuilt").lessThanOrEqual(historicDueDate);

        return query.asList().size();
    }

    public long facilityInventoryDueCount(List<String> ids, Date inventoryDueDate ) {
        Query<Facility> query = this.getQuery();

        query.field(SITE_REF_ID).in(ids);
        query.field(IS_ACTIVE).equal(true);
        query.project("_id", true);
        query.field("lastAuditDate").exists();
        query.field("lastAuditDate").lessThanOrEqual(inventoryDueDate);

        return query.count();
    }

    public void createFacilitySyncResponse(String facilityId, RealPropertyDataSyncResponse response) {
        Query<Facility> query = getQueryForId(facilityId);

        UpdateOperations<Facility> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilitySyncResponse(RealPropertyDataSyncResponse response) {
        Query<Facility> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<Facility> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    public List<Facility> findFailedFacilitiesWithDataSyncResponses() {
        Query<Facility> query = this.getQuery();
        query.field("dataSyncResponses.responseStatus").equalIgnoreCase("FAILED");
        return query.asList();
    }
    
    public List<Facility> findBySiteId(String siteId) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_ID).equal(siteId);
        return query.asList();
    }

    public Facility findFacilityByDataSyncRequestId(String requestId) {
        Query<Facility> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(requestId);
        return query.get();
    }

    public Facility findByFacilityNumber(String siteId, String facilityNumber ) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_ID).equal(siteId);
        query.field("facilityNumber").equal(facilityNumber);
        return query.get();
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<Facility> query = getQuery();
        query.field("siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public Facility getFacilityByImageDataId(String imageDataId) {
        Query<Facility> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }

    public List<Facility> getFacilitiesByNodeIdentifiers(List<String> nodeIdentifiers, String selectedStatus) {
        Query<Facility> query = this.getQuery();
        query.field(SITE_REF_RPSUID).in(nodeIdentifiers);
        if (selectedStatus.equals("ACTIVE")) {
            query.field(IS_ACTIVE).equal(true);
        } else if (selectedStatus.equals("INACTIVE")) {
            query.field(IS_ACTIVE).equal(false);
        }
        return query.asList();
    }

    public void deleteAttachmentsByDodaac(String dodaac) {
        Query<Facility> query = this.getQuery();
        query.field("siteDodaac").equal(dodaac);

        UpdateOperations<Facility> op = getDatabaseOperation();
        op.set("attachments", new ArrayList<Attachment>());

        this.update(query, op);
    }

    public void saveAttachments(Facility facility) {
        Query<Facility> query = this.getQueryForId(facility.getId());

        UpdateOperations<Facility> op = getDatabaseOperation();
        op.set("attachments", facility.attachments);

        this.update(query, op);
    }

    public List<Facility> getFacilityHistoricEvalRequired(List<String> ids,  Date historicDueDate ) {
        Query<Facility> query = this.getQuery();

        query.field(SITE_REF_ID).in(ids);
        query.field(IS_ACTIVE).equal(true);
        query.field("yearBuilt").exists();
        query.field("rpaHistoricStatusRef.code").equal("NEV");
        query.field("yearBuilt").lessThanOrEqual(historicDueDate);

        return query.asList();
    }

    public List <Facility> getFacilitiesByDateRange(LocalDate low, LocalDate high ) {
        Query<Facility> query = this.getQuery();

        query.field("yearBuilt").exists();
        query.field("yearBuilt").greaterThanOrEq(low);
        query.field("yearBuilt").lessThanOrEqual(high);

        return query.asList();
    }

    public int updateFacilitiesActive(List<String> ids, boolean isActive) {
        Query<Facility> query = getQueryByIds(ids);

        UpdateOperations<Facility> ops = getDatabaseOperation();
        ops.set(IS_ACTIVE, isActive);

        return update(query, ops);
    }

    public List<String> findFailedLastDataSyncIds(){
        List<String> failedLastSyncIds = new ArrayList<String>();

        Document projectStage1 = Document.parse(
                "{ $project: { _id: 1, dataSyncResponse: { $slice: [\"$dataSyncResponses\", -1] } } }");
        Document matchStage1 = Document.parse(
                "{$match:{'dataSyncResponse.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");
        Document projectStage2 = Document.parse("{ $project: { _id: 1 } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1, projectStage2); // the order matters

        // Execute aggregation
        List<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());

        // Convert and return result
        for (Document document: aggregation){
            failedLastSyncIds.add( document.get("_id").toString() );
        }

        return failedLastSyncIds;
    }
    
    private boolean isRootOrDevUser(String userOrgId) {
        return OrganizationConstants.isRootOrDevUser(userOrgId);
	}
    
    public int updateManagedByNodeRef(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_REF, organizationRef);
    }

   public List<Facility> getFacilitiesBySiteAndOrg(String siteId, String managedByNodeRefId, String selectedStatus) {
      Query<Facility> query = this.getQuery();
      query.field(SITE_REF_ID).equal(siteId);
      query.field("managedByNodeRef.id").equal(managedByNodeRefId);
      if (selectedStatus.equals("ACTIVE")) {
         query.field(IS_ACTIVE).equal(true);
      } else if (selectedStatus.equals("INACTIVE")) {
         query.field(IS_ACTIVE).equal(false);
      }
      return query.asList();
   }

    public boolean isContactInFacility(String contactId) {
        Query<Facility> query = this.getQuery();
        query.field("businessContacts.contactId").equal(contactId);
        if (query.count() > 0) {return true;} else {return false;}
    }

}
