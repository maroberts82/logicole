package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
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
public class FacilityConfigurationDao extends BaseRealPropertyDao<FacilityConfiguration> {

    private static final String COLLECTION_NAME = "FacilityConfiguration";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityConfigurationDao() {
        super(FacilityConfiguration.class, COLLECTION_NAME);
    }

    public List<FacilityConfiguration> findByFacilityId(String facilityId) {
        Query<FacilityConfiguration> query = this.getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public FacilityConfiguration getdmlssConfiguration(String sitedodaac) {
        Query<FacilityConfiguration> query = this.getQuery();
        query.field("facilityRef.siteDodaac").equal(sitedodaac);
        query.order(Sort.descending("dmlssConfigSerial"));
        List<FacilityConfiguration> configurations = query.asList();
        FacilityConfiguration retVal = null;
        if (!configurations.isEmpty()) {
            retVal = configurations.get(0);
        }
        return retVal;
    }

    public void createFacilityConfigurationSyncResponse(String facilityConfigurationId, RealPropertyDataSyncResponse response) {
        Query<FacilityConfiguration> query = getQueryForId(facilityConfigurationId);

        UpdateOperations<FacilityConfiguration> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilityConfigurationSyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityConfiguration> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityConfiguration> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityConfiguration> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public FacilityConfiguration getFacilityConfigurationByImageDataId(String imageDataId) {
        Query<FacilityConfiguration> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }

    public List<FacilityConfiguration> findFailedLastDataSyncIds(){
        var projectStage1 = Document.parse(
                "{ $project: { \"facilityRef.id\": 1, dataSyncResponses: { $slice: [\"$dataSyncResponses\", -1] } } }");
        var matchStage1 = Document.parse(
                "{ $match:{'dataSyncResponses.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1);

        return aggregate(pipeline, FacilityConfiguration.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }
}
