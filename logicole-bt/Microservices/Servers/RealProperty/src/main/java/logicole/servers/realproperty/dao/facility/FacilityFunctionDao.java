package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FacilityFunctionDao extends BaseRealPropertyDao<FacilityFunction> {

    private static final String COLLECTION_NAME = "FacilityFunction";

    private static final String FACILITY_REF = "facilityRef";

    public FacilityFunctionDao() {
        super(FacilityFunction.class, COLLECTION_NAME);
    }

    public List<FacilityFunction> findByFacilityId(String facilityId) {
        Query<FacilityFunction> query = this.getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public void createFacilityFunctionSyncResponse(String facilityFunctionId, RealPropertyDataSyncResponse response) {
        Query<FacilityFunction> query = this.getQueryForId(facilityFunctionId);

        UpdateOperations<FacilityFunction> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);

    }

    public void updateFacilityFunctionSyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityFunction> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityFunction> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityFunction> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
    }

    public FacilityFunction getFacilityFunctionByImageDataId(String imageDataId) {
        Query<FacilityFunction> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }
}
