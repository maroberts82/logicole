package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Dependent
public class FacilityMeasurementDao extends BaseRealPropertyDao<FacilityMeasurement> {

    private static final String COLLECTION_NAME = "FacilityMeasurement";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityMeasurementDao() {
        super(FacilityMeasurement.class, COLLECTION_NAME);
    }

    public List<FacilityMeasurement> findByFacilityId(String facilityId) {
        Query<FacilityMeasurement> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public void createFacilityMeasurementSyncResponse(String facilityMeasurementId, RealPropertyDataSyncResponse response) {
        Query<FacilityMeasurement> query = getQueryForId(facilityMeasurementId);

        UpdateOperations<FacilityMeasurement> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilityMeasurementSyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityMeasurement> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityMeasurement> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityMeasurement> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public FacilityMeasurement getFacilityMeasurementByFacilityIdType(String id, String type) {
        Query<FacilityMeasurement> query = this.getQuery();
        query.field("facilityRef.id").equal(id);
        query.field("measurementTypeRef.name").equal(type);
        return query.get();
    }

    public List<FacilityMeasurement> findFailedLastDataSyncIds() {
        var projectStage1 = Document.parse(
                "{ $project: { \"facilityRef.id\": 1, dataSyncResponses: { $slice: [\"$dataSyncResponses\", -1] } } }");
        var matchStage1 = Document.parse(
                "{ $match:{'dataSyncResponses.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1);

        return aggregate(pipeline, FacilityMeasurement.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public FacilityMeasurement getFacilityMeasurementByImageDataId(String imageDataId) {
        Query<FacilityMeasurement> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }
}
