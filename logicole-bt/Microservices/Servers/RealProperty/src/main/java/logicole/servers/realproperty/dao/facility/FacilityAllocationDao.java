package logicole.servers.realproperty.dao.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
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
public class FacilityAllocationDao extends BaseRealPropertyDao<FacilityAllocation> {

    private static final String COLLECTION_NAME = "FacilityAllocation";

    private static final String FACILITY_REF = "facilityRef";

    private static final String DMISID_REF = "dmisIdRef";

    public FacilityAllocationDao() {
        super(FacilityAllocation.class, COLLECTION_NAME);
    }

    public List<FacilityAllocation> getFacilityAllocationByFacilityId(String facilityId) {
        Query<FacilityAllocation> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);

        return query.asList();
    }

   
    public FacilityAllocation getdmlssAllocation(String sitedodaac){
        Query<FacilityAllocation> query = this.getQuery();
        query.field("facilityRef.siteDodaac").equal(sitedodaac);
        query.order(Sort.descending("dmlssAllocSerial") );
        List<FacilityAllocation> allocations = query.asList();
        FacilityAllocation retval = null;
        if(!allocations.isEmpty()){
            retval = allocations.get(0);
        }
        return retval;
    }


    public void createFacilityAllocationSyncResponse(String facilityAllocationId, RealPropertyDataSyncResponse response) {
        Query<FacilityAllocation> query = getQueryForId(facilityAllocationId);

        UpdateOperations<FacilityAllocation> op = getDatabaseOperation();
        op.push("dataSyncResponses", response);

        this.update(query, op);
    }

    public void updateFacilityAllocationSyncResponse(RealPropertyDataSyncResponse response) {
        Query<FacilityAllocation> query = this.getQuery();
        query.field("dataSyncResponses.requestId").equal(response.requestId);

        UpdateOperations<FacilityAllocation> op = getDatabaseOperation();
        op.set("dataSyncResponses.$", response);

        this.update(query, op);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public DeleteResult forceDeleteManyByDodaac(String dodaac, Integer facilitySerial) {
        Query<FacilityAllocation> query = getQuery();
        query.field("facilityRef.siteDodaac").equal(dodaac);
        if (facilitySerial != null) {
            query.field("dmlssFacilitySerial").equal(facilitySerial);
        }
        return forceDeleteMany(query.getFilter());
	}

    public FacilityAllocation getFacilityAllocationByImageDataId(String imageDataId) {
        Query<FacilityAllocation> query = this.getQuery();
        query.field("dataSyncResponses.imageDataId").equal(imageDataId);
        return query.get();
    }

    public List<FacilityAllocation> findFailedLastDataSyncIds() {
        var projectStage1 = Document.parse(
                "{ $project: { \"facilityRef.id\": 1, dataSyncResponses: { $slice: [\"$dataSyncResponses\", -1] } } }");
        var matchStage1 = Document.parse(
                "{ $match:{'dataSyncResponses.responseStatus':{\"$in\":['FAILED','REJECTED'] } } }");

        List<Document> pipeline = Arrays.asList(projectStage1, matchStage1);

        return aggregate(pipeline, FacilityAllocation.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public int updateDmisIdRefs(DmisIdRef dmisIdRef) {
        return updateRefs(DMISID_REF, dmisIdRef);
    }
}
