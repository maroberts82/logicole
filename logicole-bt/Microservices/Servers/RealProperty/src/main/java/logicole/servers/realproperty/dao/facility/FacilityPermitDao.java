package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Dependent
public class FacilityPermitDao extends BaseRealPropertyDao<FacilityPermit> {

    private static final String COLLECTION_NAME = "FacilityPermit";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityPermitDao() {
        super(FacilityPermit.class, COLLECTION_NAME);
    }

    public List<FacilityPermit> findByFacilityId(String facilityId) {
        Query<FacilityPermit> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public void createFacilityPermitSyncResponse(String facilityPermitId, RealPropertyDataSyncResponse response) {
        Query<FacilityPermit> query = getQueryForId(facilityPermitId);

        UpdateOperations<FacilityPermit> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilityPermitSyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityPermit> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityPermit> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public long getPermitsExpired(List<String> facilityIds, Date expiredDate, Date currentDate) {
        Query<FacilityPermit> query = getQuery();
        query.field("facilityRef.id").in(facilityIds);
        query.field("expirationDate").greaterThanOrEq(expiredDate);
        query.field("expirationDate").lessThan(currentDate);

        return query.count();
    }

    public long getPermitExpiring(List<String> facilityIds, Date permitExpiringDate, Date currentDate) {
        Query<FacilityPermit> query = getQuery();
        query.field("facilityRef.id").in(facilityIds);
        query.field("expirationDate").greaterThan(currentDate);
        query.field("expirationDate").lessThan(permitExpiringDate);

        return query.count();
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityPermit> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public FacilityPermit getFacilityPermitByImageDataId(String imageDataId) {
        Query<FacilityPermit> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }

    public List<FacilityPermit> getExpiringPermits(List<String> facilityIds, Date permitExpiringDate, Date currentDate) {
        Query<FacilityPermit> query = getQuery();
        query.field("facilityRef.id").in(facilityIds);
        query.field("expirationDate").greaterThan(currentDate);
        query.field("expirationDate").lessThan(permitExpiringDate);

        return query.asList();
    }

    public List<FacilityPermit> getExpiredPermits(List<String> facilityIds, Date expiredDate, Date currentDate) {
        Query<FacilityPermit> query = getQuery();
        query.field("facilityRef.id").in(facilityIds);
        query.field("expirationDate").greaterThanOrEq(expiredDate);
        query.field("expirationDate").lessThan(currentDate);

        return query.asList();
    }

    public List<FacilityPermit> findFailedLastDataSyncIds(){
        var projectStage1 = Document.parse(
                "{ $project: { \"facilityRef.id\": 1, dataSyncResponses: { $slice: [\"$dataSyncResponses\", -1] } } }");
        var matchStage1 = Document.parse(
                "{ $match:{'dataSyncResponses.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1);

        return aggregate(pipeline, FacilityPermit.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }
}
