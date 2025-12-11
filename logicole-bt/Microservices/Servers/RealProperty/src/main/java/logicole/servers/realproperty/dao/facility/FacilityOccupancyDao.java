package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Dependent
public class FacilityOccupancyDao extends BaseRealPropertyDao<FacilityOccupancy> {

    private static final String COLLECTION_NAME = "FacilityOccupancy";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityOccupancyDao() {
        super(FacilityOccupancy.class, COLLECTION_NAME);
    }

    public List<FacilityOccupancy> findByFacilityId(String facilityId) {
        Query<FacilityOccupancy> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public FacilityOccupancy getdmlssOccupancy(String sitedodaac) {
        Query<FacilityOccupancy> query = this.getQuery();
        query.field("facilityRef.siteDodaac").equal(sitedodaac);
        query.order(Sort.descending("dmlssOccupancySerial"));
        List<FacilityOccupancy> occupancyList = query.asList();
        FacilityOccupancy retVal = null;
        if( !occupancyList.isEmpty()) {
            retVal = occupancyList.get(0);
        }
        return retVal;
    }

    public FacilityOccupancy findBySerial(String facilityId, Integer dmlssOccupancySerial) {
        Query<FacilityOccupancy> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        query.field("dmlssOccupancySerial").equal(dmlssOccupancySerial);
        return query.get();
    }

    public void createFacilityOccupancySyncResponse(String facilityOccupancyId, RealPropertyDataSyncResponse response) {
        Query<FacilityOccupancy> query = getQueryForId(facilityOccupancyId);

        UpdateOperations<FacilityOccupancy> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilityOccupancySyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityOccupancy> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityOccupancy> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityOccupancy> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public List<FacilityOccupancy> findFailedLastDataSyncIds() {
        var projectStage1 = Document.parse(
                "{ $project: { \"facilityRef.id\": 1, dataSyncResponses: { $slice: [\"$dataSyncResponses\", -1] } } }");
        var matchStage1 = Document.parse(
                "{ $match:{'dataSyncResponses.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1);

        return aggregate(pipeline, FacilityOccupancy.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public FacilityOccupancy getFacilityOccupancyByImageDataId(String imageDataId) {
        Query<FacilityOccupancy> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }
}
