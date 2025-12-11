package logicole.servers.asset.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.EClassificationRequestFilterType;
import logicole.common.datamodels.asset.classification.EClassificationRequestStatus;
import logicole.common.datamodels.asset.classification.ManufacturerRequest;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class ManufacturerRequestDao extends BaseAssetDao<ManufacturerRequest> {
    
    private static final String COLLECTION_NAME = "ManufacturerRequest";
    private static final boolean ALLOW_DELETE = true;


    private static final String ACTIVE = "isActive";
    private static final String CAGE_CODE = "cageCode";
    private static final String DUNS_CODE = "dunsCode";
    private static final String ENTERED_BY = "enteredBy";
    private static final String ENTERED_BY_ID = ENTERED_BY + ".id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String MANAGED_BY_NODE_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";
    private static final String MANUFACTURER_CODE = "manufacturerCode";
    private static final String REQUESTOR = "requestor";
    private static final String REVIEWER = "reviewer";

    private static final String STATUS = "status";

    @Inject
    private StringUtil stringUtil;

    public ManufacturerRequestDao() { super(ManufacturerRequest.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<ManufacturerRequest> getAllHistoricalManufacturerRequests() {
        List<String> statuses = new ArrayList<>();

        statuses.add(EClassificationRequestStatus.ACCEPTED.toString());
        statuses.add(EClassificationRequestStatus.REJECTED.toString());
        statuses.add(EClassificationRequestStatus.CANCELLED.toString());

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(statuses);

        return query.asList();
    }

    public List<ManufacturerRequest> getAllMyHistoricalManufacturerRequests(String activeFilter, String id) {
        List<String> statuses = new ArrayList<>();

        statuses.add(EClassificationRequestStatus.ACCEPTED.toString());
        statuses.add(EClassificationRequestStatus.REJECTED.toString());
        statuses.add(EClassificationRequestStatus.CANCELLED.toString());

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(statuses);

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_REQUESTS.displayText)) {
            query.field(ENTERED_BY_ID).equal(id);
        }

        return query.asList();
    }

    public List<ManufacturerRequest> getAllHistoricalManufacturerRequestsMyOrg(String currentOrgId) {
        List<String> statuses = new ArrayList<>();

        statuses.add(EClassificationRequestStatus.ACCEPTED.toString());
        statuses.add(EClassificationRequestStatus.REJECTED.toString());
        statuses.add(EClassificationRequestStatus.CANCELLED.toString());

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(statuses);
        query.field(MANAGED_BY_NODE_REF_ID).equal(currentOrgId);

        return query.asList();
    }

    public List<ManufacturerRequest> getAllMyOutstandingManufacturerRequests(String id) {
        List<String> outstandingStatuses = new ArrayList<>();

        outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);
        query.field(ENTERED_BY_ID).equal(id);

        return query.asList();
    }

    public List<ManufacturerRequest> getAllOutstandingManufacturerRequests() {
        List<String> outstandingStatuses = new ArrayList<>();

        outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);

        return query.asList();
    }

    public ManufacturerRequest getManufacturerRequestByManufacturerCodeAndOrg(String manufacturerCode, String organizationId) {
        Query<ManufacturerRequest> query = getQuery();
        query.field(MANUFACTURER_CODE).equalIgnoreCase(manufacturerCode);
        query.field(MANAGED_BY_NODE_ANCESTRY).contains(organizationId);
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public ManufacturerRequest getManufacturerRequestByCageCodeAndOrg(String cageCode, String organizationId) {
        Query<ManufacturerRequest> query = getQuery();
        query.field(CAGE_CODE).equalIgnoreCase(cageCode);
        query.field(MANAGED_BY_NODE_ANCESTRY).contains(organizationId);
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public ManufacturerRequest getManufacturerRequestByDunsCodeAndOrg(String dunsCode, String organizationId) {
        Query<ManufacturerRequest> query = getQuery();
        query.field(DUNS_CODE).equalIgnoreCase(dunsCode);
        query.field(MANAGED_BY_NODE_ANCESTRY).contains(organizationId);
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public List<ManufacturerRequest> getAllOutstandingManufacturerRequestsByLevel(String type) {
        List<String> outstandingStatuses = new ArrayList<>();

        if (type.equalsIgnoreCase(REQUESTOR)) {
            outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());
        } else if (type.equalsIgnoreCase(REVIEWER)) {
            outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        }

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);

        return query.asList();
    }

    public List<ManufacturerRequest> getAllOutstandingManufacturerRequestsMyOrg(String currentOrgId) {
        List<String> outstandingStatuses = new ArrayList<>();

        outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);
        query.field(MANAGED_BY_NODE_REF_ID).equal(currentOrgId);

        return query.asList();
    }

    public List<ManufacturerRequest> getManufacturerRequestsMyActionRequired(String activeFilter, String id, String type, String currentOrgId) {
        List<String> outstandingStatuses = new ArrayList<>();

        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_ACTION_REQUIRED.displayText)) {
            if (type.equalsIgnoreCase(REQUESTOR)) {
                query.field(ENTERED_BY_ID).equal(id);
                query.field(MANAGED_BY_NODE_REF_ID).equal(currentOrgId);
                outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());
            } else if (type.equalsIgnoreCase(REVIEWER)) {
                query.field(ENTERED_BY_ID).equal(id);
                outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
            }
        }

        return query.asList();
    }

    public long getCountsByState(EClassificationRequestStatus status) {
        Query<ManufacturerRequest> query = getQuery();
        query.field(STATUS).equal(status.toString());
        return query.count();
    }

    public ManufacturerRequest removeManufacturerRequestNote(String id, Note note) {
        Query<ManufacturerRequest> query = getQueryForId(id);
        UpdateOperations<ManufacturerRequest> op = getDatabaseOperation();
        op.pull("notes", note);
        return findOneAndUpdate(query, op);
    }

    public ManufacturerRequest saveManufacturerRequestNote(String id, Note note) {
        Query<ManufacturerRequest> query = getQueryForId(id);
        UpdateOperations<ManufacturerRequest> op = getDatabaseOperation();
        if (!StringUtil.isEmptyOrNull(note.noteId)) {
            query.field("notes.noteId").equal(note.noteId);
            op.set("notes.$", note);
        } else {
            note.noteId = stringUtil.getUUID();
            op.push("notes", note);
        }
        return findOneAndUpdate(query, op);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
