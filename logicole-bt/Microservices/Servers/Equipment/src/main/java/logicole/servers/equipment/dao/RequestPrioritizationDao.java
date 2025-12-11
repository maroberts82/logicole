package logicole.servers.equipment.dao;

import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import logicole.common.datamodels.equipment.request.RequestPrioritization;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class RequestPrioritizationDao extends BaseEquipmentDao<RequestPrioritization> {

    private static final String COLLECTION_NAME = "RequestPrioritization";

    private static final String SEQUENCE = "sequence";
    private static final String APPROVED_ORG_ID = "approvedOrgId";
    private static final String SUBMITTED_BY_ORG_ID = "submittedByOrgId";

    public RequestPrioritizationDao() {
        super(RequestPrioritization.class, COLLECTION_NAME, true);
    }

    public RequestPrioritization getRequestPrioritizationByRequestId(String requestId) {
        Query<RequestPrioritization> query = getQuery();
        query.field("equipmentRequestId").equal(requestId);
        return query.get();
    }

    public List<RequestPrioritization> getUnPrioritized(String orgId) {
        Query<RequestPrioritization> query = getQuery();
        query.or(
                query.field(APPROVED_ORG_ID).equal(orgId),
                query.field(SUBMITTED_BY_ORG_ID).equal(orgId)
        );
        query.or(
                query.criteria(SEQUENCE).doesNotExist(),
                query.criteria(SEQUENCE).equal(null)
        );

        return query.asList();
    }

    public List<RequestPrioritization> getPrioritized(String orgId) {
        Query<RequestPrioritization> query = getQuery();
        query.or(
                query.field(APPROVED_ORG_ID).equal(orgId),
                query.field(SUBMITTED_BY_ORG_ID).equal(orgId)
        );
        query.and(
                query.criteria(SEQUENCE).exists(),
                query.criteria(SEQUENCE).notEqual(null)
        );
        query.order(SEQUENCE);

        return query.asList();
    }

    public int updateAll(List<RequestPrioritization> items) {
        List<WriteModel<RequestPrioritization>> writes = new ArrayList<>();

        for (RequestPrioritization item: items) {
            writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", item._id), // filter
                            new Document("$set", new Document(SEQUENCE, item.sequence)) // update
                    )
            );
        }

        int modifiedCount = this.bulkUpdate(writes);
        logger.info("Number of RequestPrioritizations updated - " +  modifiedCount);
        return modifiedCount;
    }

    public RequestPrioritization updatePublishedRequestPrioritization(RequestPrioritization requestPrioritization,
                                                                      Date sentForProcurementDate) {
        Query<RequestPrioritization> query = getQuery();
        String id = requestPrioritization.getId();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<RequestPrioritization> op = getDatabaseOperation();

        op.set("equipmentForwardType", requestPrioritization.equipmentForwardType);

        if (sentForProcurementDate != null) {
            op.set("dmlssForwardDate", sentForProcurementDate);
        }
        this.update(query, op);
        return findById(id);

    }

}
