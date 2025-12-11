package logicole.servers.equipment.dao;

import com.mongodb.client.AggregateIterable;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.definition.CustomCriteria;
import logicole.common.datamodels.equipment.workflow.process.EDmlssStatus;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessingRef;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.equipment.datamodel.RequestAggregationResults;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@Dependent
public class EquipmentRequestDao extends BaseEquipmentDao<EquipmentRequest> {

    private static final String COLLECTION_NAME = "EquipmentRequest";

    private static final String REQUEST_INFORMATION = "requestInformation";
    private static final String REQUEST_INFORMATION_EQUIPMENT = REQUEST_INFORMATION + ".equipment";
    private static final String SUBMITTER = REQUEST_INFORMATION + ".submitter";
    private static final String SUBMITTER_NODE_REF = SUBMITTER + ".nodeRef";
    private static final String SUBMITTER_NODE_REF_ID = SUBMITTER_NODE_REF + ".id";
    private static final String SUBMITTER_NODE_REF_ANCESTRY = SUBMITTER_NODE_REF + ".ancestry";
    private static final String MEC_REF = REQUEST_INFORMATION_EQUIPMENT + ".mecRef";
    private static final String MEC_REF_ID = MEC_REF + ".id";
    private static final String WORKFLOW_PROCESSING_REF = "workflowProcessingRef";
    private static final String CURRENT_NODE_REF = WORKFLOW_PROCESSING_REF + ".currentNodeRef";
    private static final String DMLSS_STATUS = WORKFLOW_PROCESSING_REF + ".dmlssStatus";
    private static final String ACQUISITION_INFORMATION = "acquisitionInformation";
    private static final String MODALITY_REF = ACQUISITION_INFORMATION + ".modalityRef";

    public EquipmentRequestDao() {
        super(EquipmentRequest.class, COLLECTION_NAME);
    }

    public List<EquipmentRequest> findByCustomer(String siteNerCustomerId) {
        Query<EquipmentRequest> query = getQuery();
        query.filter("requestInformation.customer._id", siteNerCustomerId);
        return query.asList();
    }

    public List<EquipmentRequest> findBySubmitterNode(String nodeId) {
        Query<EquipmentRequest> query = getQuery();
        query.filter(SUBMITTER_NODE_REF_ID, nodeId);
        return query.asList();
    }

    public List<EquipmentRequest> findByAgency(String currNodeId, String agencyId) {
        Query<EquipmentRequest> query = getQuery();
        // Filter out Requests created at current user's Org
        query.field(SUBMITTER_NODE_REF_ID).notEqual(currNodeId);
        query.field(SUBMITTER_NODE_REF_ANCESTRY).contains(agencyId);
        query.criteria(DMLSS_STATUS).notEqual(EDmlssStatus.CANCELLED_AT_PRIORITIZATION.toString());
        return query.asList();
    }

    public List<EquipmentRequest> findBySubmitterNodeAndProfile(String currNodeId, String currProfileId) {
        Query<EquipmentRequest> query = getQuery();
        query.filter("requestInformation.submitter.userId", currProfileId);
        query.filter(SUBMITTER_NODE_REF_ID, currNodeId);
        return query.asList();
    }

    public boolean getCustomCriteriaMet(List<CustomCriteria> customCriterias, String requestId) {
        boolean retVal = false;
        if (customCriterias != null && customCriterias.isEmpty()) {
            Query<EquipmentRequest> query = getQuery();

            query.filter("id", (new ObjectId(requestId)));

            List<Constraint> constraints = new ArrayList<>();

            for (CustomCriteria customCrit : customCriterias) {
                Constraint constraint;
                switch (customCrit.operator) {
                    case EQUAL:
                        constraint =
                                query.criteria(customCrit.field).equal(customCrit.value);
                        constraints.add(constraint);
                        break;
                    case LESS_THAN:
                        constraint =
                                query.criteria(customCrit.field).lessThan(customCrit.value);
                        constraints.add(constraint);
                        break;
                    case GREATER_THAN:
                        constraint =
                                query.criteria(customCrit.field).greaterThan(customCrit.value);
                        constraints.add(constraint);
                        break;
                    default:
                        logger.error("No constraint found for custom criteria");
                        break;
                }
            }
            query.or(constraints.toArray(new Constraint[constraints.size()]));

            List<EquipmentRequest> list = query.asList();
            retVal = list.isEmpty();
        }
        return retVal;
    }
    
    public EquipmentRequest findByRequestNumber(String reqNum){
        Query<EquipmentRequest> query = getQuery();
        query.filter("requestInformation.requestNumber", reqNum);
        return query.get();
    }

    public List<EquipmentRequest> getEquipmentRequestsByWorflowProcessing(String id) {
        Query<EquipmentRequest> query = getQuery();
        query.filter("workflowProcessingRef.id", id);
        return query.asList();
    }

    public void updateEquipmentRequestWorkflowProcessing(String id, WorkflowProcessingRef workflowProcessingRef) {
        Query<EquipmentRequest> query = getQuery();
        query.filter("_id", new ObjectId(id));

        UpdateOperations<EquipmentRequest> op = getDatabaseOperation();
        op.set(WORKFLOW_PROCESSING_REF, workflowProcessingRef);
        this.update(query, op);
    }

    public void updateMecRefInEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        Query<EquipmentRequest> query = getQuery();
        query.filter(MEC_REF_ID, mecRef.getId());
        UpdateOperations<EquipmentRequest> op = getDatabaseOperation();
        op.set(MEC_REF, mecRef);
        this.update(query, op);
    }

    public void removeMecRefFromEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        Query<EquipmentRequest> query = getQuery();
        query.filter(MEC_REF_ID, mecRef.getId());
        UpdateOperations<EquipmentRequest> op = getDatabaseOperation();
        op.unset(MEC_REF);
        this.update(query, op);
    }

    public void updateModalityRefs(ModalityRef modalityRef) {
        updateRefs(MODALITY_REF, modalityRef);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs(SUBMITTER_NODE_REF, organizationRef);
        updateRefs(CURRENT_NODE_REF, organizationRef);
    }

    public List<EquipmentRequest> getEquipmentRequestsByMecId(String mecId) {
        Query<EquipmentRequest> query = getQuery();
        query.field(MEC_REF_ID).equal(mecId);
        return query.asList();
    }

    public Double getValueOfRequestsSentToDmlss(String orgId, Date startDate, Date endDate) {
        Query<EquipmentRequest> query = getQuery();
        query.field("workflowProcessingRef.currentNodeRef.id").equal(orgId);
        query.field("workflowProcessingRef.sentForProcurementDate").greaterThanOrEq(startDate);
        query.field("workflowProcessingRef.sentForProcurementDate").lessThan(endDate);
        query.or(
                query.criteria(DMLSS_STATUS).equal(EDmlssStatus.SENT_TO_DMLSS.toString()),
                query.criteria(DMLSS_STATUS).equal(EDmlssStatus.RECEIVED_BY_DMLSS.toString())
        );

        Bson queryBson = query.getFilter();
        logger.info("getValueOfRequestsSentToDmlss - " + queryBson.toString());

        List<Bson> list = new ArrayList<>();
        list.add(new Document("$match", queryBson));

        Document projection = new Document("_id", "totalId");
        projection.append("total", new Document("$sum", "$totalRequisitionCost"));

        Document groupDocument = new Document("$group", projection);
        list.add(groupDocument);

        AggregateIterable<RequestAggregationResults> results = mongoDbCollection.aggregate(list, RequestAggregationResults.class);
        Iterator<RequestAggregationResults> iter = results.iterator();

        Double retVal;
        if (iter.hasNext()) {
            RequestAggregationResults result = iter.next();
            retVal = result.total.getDoubleVal();
        } else {
            retVal = 0d;
        }
        return retVal;
    }

    public List<EquipmentRequest> getEquipmentRequestByDeviceCodesAndOrg(List<String> deviceCodes, String orgId) {
        Query<EquipmentRequest> query = getQuery();
        query.field("requestInformation.equipment.deviceCode").hasAnyOf(deviceCodes);
        if (!orgId.equals(OrganizationConstants.DEV_ORG_ID)) {
            query.field("requestInformation.submitter.nodeRef.ancestry").contains(orgId);
        }
        return query.asList();
    }

    public List<EquipmentRequest> getActiveEquipmentRequestsSubmittedByOrg(String orgId) {
        Query<EquipmentRequest> query = getQuery();
        query.field("requestInformation.submitter.nodeRef.id").equal(orgId);
        query.field("workflowProcessingRef.isCompleted").equal(false);

        List<EquipmentRequest> results = query.asList();
        return results;
    }

    public List<EquipmentRequest> getActiveEquipmentRequests() {
        Query<EquipmentRequest> query = getQuery();
        query.field("workflowProcessingRef.isCompleted").equal(false);

        List<EquipmentRequest> results = query.asList();
        return results;
    }

    public void updateWorkflowProcessingRefs(WorkflowProcessingRef workflowProcessingRef) {
        updateRefs(WORKFLOW_PROCESSING_REF, workflowProcessingRef);
    }

}
