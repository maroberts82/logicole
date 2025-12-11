package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Dependent
public class FacilityReviewDao extends BaseRealPropertyDao<FacilityReview> {

    private static final String COLLECTION_NAME = "FacilityReview";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityReviewDao() {
        super(FacilityReview.class, COLLECTION_NAME);
    }

    public List<FacilityReview> findByFacilityId(String facilityId) {
        Query<FacilityReview> query = this.getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public void createFacilityReviewSyncResponse(String facilityReviewId, RealPropertyDataSyncResponse response) {
        Query<FacilityReview> query = getQueryForId(facilityReviewId);

        UpdateOperations<FacilityReview> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilityReviewSyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityReview> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityReview> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityReview> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public List<FacilityReview> findFailedLastDataSyncIds() {
        var projectStage1 = Document.parse(
                "{ $project: { \"facilityRef.id\": 1, dataSyncResponses: { $slice: [\"$dataSyncResponses\", -1] } } }");
        var matchStage1 = Document.parse(
                "{ $match:{'dataSyncResponses.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1);

        return aggregate(pipeline, FacilityReview.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public FacilityReview getFacilityReviewByImageDataId(String imageDataId) {
        Query<FacilityReview> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }
}
