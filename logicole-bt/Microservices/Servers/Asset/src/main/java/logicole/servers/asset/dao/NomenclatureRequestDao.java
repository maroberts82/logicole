package logicole.servers.asset.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.EClassificationRequestFilterType;
import logicole.common.datamodels.asset.classification.EClassificationRequestStatus;
import logicole.common.datamodels.asset.classification.NomenclatureRequest;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class NomenclatureRequestDao extends BaseAssetDao<NomenclatureRequest> {
    
    private static final String COLLECTION_NAME = "NomenclatureRequest";
    private static final boolean ALLOW_DELETE = true;

    private static final String CODE = "nomenclatureCode";
    private static final String ENTERED_BY = "enteredBy";
    private static final String ENTERED_BY_ID = ENTERED_BY + ".id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String REQUESTOR = "requestor";
    private static final String REVIEWER = "reviewer";
    private static final String STATUS = "status";
    private static final String TEXT = "nomenclatureText";

    @Inject
    private StringUtil stringUtil;

    public NomenclatureRequestDao() { super(NomenclatureRequest.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<NomenclatureRequest> getAllHistoricalNomenclatureRequests() {
        List<String> statuses = new ArrayList<>();

        statuses.add(EClassificationRequestStatus.ACCEPTED.toString());
        statuses.add(EClassificationRequestStatus.REJECTED.toString());
        statuses.add(EClassificationRequestStatus.CANCELLED.toString());

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(statuses);

        return query.asList();
    }

    public List<NomenclatureRequest> getAllMyHistoricalNomenclatureRequests(String activeFilter, String id) {
        List<String> statuses = new ArrayList<>();

        statuses.add(EClassificationRequestStatus.ACCEPTED.toString());
        statuses.add(EClassificationRequestStatus.REJECTED.toString());
        statuses.add(EClassificationRequestStatus.CANCELLED.toString());

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(statuses);

        if (activeFilter.equalsIgnoreCase(EClassificationRequestFilterType.MY_REQUESTS.displayText)) {
            query.field(ENTERED_BY_ID).equal(id);
        }

        return query.asList();
    }

    public List<NomenclatureRequest> getAllHistoricalNomenclatureRequestsMyOrg(String currentOrgId) {
        List<String> statuses = new ArrayList<>();

        statuses.add(EClassificationRequestStatus.ACCEPTED.toString());
        statuses.add(EClassificationRequestStatus.REJECTED.toString());
        statuses.add(EClassificationRequestStatus.CANCELLED.toString());

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(statuses);
        query.field(MANAGED_BY_NODE_REF_ID).equal(currentOrgId);

        return query.asList();
    }

    public List<NomenclatureRequest> getAllOutstandingNomenclatureRequestsByLevel(String type) {
        List<String> outstandingStatuses = new ArrayList<>();

        if (type.equalsIgnoreCase(REQUESTOR)) {
            outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());
        } else if (type.equalsIgnoreCase(REVIEWER)) {
            outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        }

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);

        return query.asList();
    }

    public List<NomenclatureRequest> getAllOutstandingNomenclatureRequests() {
        List<String> outstandingStatuses = new ArrayList<>();

        outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);

        return query.asList();
    }

    public List<NomenclatureRequest> getAllMyOutstandingNomenclatureRequests(String id) {
        List<String> outstandingStatuses = new ArrayList<>();

        outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);
        query.field(ENTERED_BY_ID).equal(id);

        return query.asList();
    }

    public List<NomenclatureRequest> getAllOutstandingNomenclatureRequestsMyOrg(String currentOrgId) {
        List<String> outstandingStatuses = new ArrayList<>();

        outstandingStatuses.add(EClassificationRequestStatus.SUBMITTED_FOR_REVIEW.toString());
        outstandingStatuses.add(EClassificationRequestStatus.REWORK.toString());

        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).in(outstandingStatuses);
        query.field(MANAGED_BY_NODE_REF_ID).equal(currentOrgId);

        return query.asList();
    }

    public List<NomenclatureRequest> getNomenclatureRequestsMyActionRequired(String activeFilter, String id, String type, String currentOrgId) {
        List<String> outstandingStatuses = new ArrayList<>();

        Query<NomenclatureRequest> query = getQuery();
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

    public NomenclatureRequest removeNomenclatureRequestNote(String id, Note note) {
        Query<NomenclatureRequest> query = getQueryForId(id);
        UpdateOperations<NomenclatureRequest> op = getDatabaseOperation();
        op.pull("notes", note);
        return findOneAndUpdate(query, op);
    }

    public NomenclatureRequest saveNomenclatureRequestNote(String id, Note note) {
        Query<NomenclatureRequest> query = getQueryForId(id);
        UpdateOperations<NomenclatureRequest> op = getDatabaseOperation();
        if (!StringUtil.isEmptyOrNull(note.noteId)) {
            query.field("notes.noteId").equal(note.noteId);
            op.set("notes.$", note);
        } else {
            note.noteId = stringUtil.getUUID();
            op.push("notes", note);
        }
        return findOneAndUpdate(query, op);
    }

    public long getCountsByState(EClassificationRequestStatus status) {
        Query<NomenclatureRequest> query = getQuery();
        query.field(STATUS).equal(status.toString());
        return query.count();
    }

    public NomenclatureRequest findByCode(String code) {
        Query<NomenclatureRequest> query = getQuery();
        query.field(CODE).equalIgnoreCase(code);
        return query.get();
    }

    public NomenclatureRequest findByText(String text) {
        Query<NomenclatureRequest> query = getQuery();
        query.field(TEXT).equalIgnoreCase(text);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
