package logicole.servers.asset.dao;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.Custodian;
import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.asset.management.ECustodianType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class CustodianDao extends BaseAssetDao<Custodian> {
    private static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "Custodian";
    private static final String CUSTOMER_ID = "customerRef.id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String CUSTODIAN_TYPE = "custodianType";
    private static final String USER_PROFILE_REF = "profileRef";
    private static final String USER_PROFILE_REF_ID = "profileRef.id";
    private static final String CUSTOMER_REF = "customerRef";
    private static final String CUSTOMER_REF_ID = "customerRef.id";

    @Inject
    private StringUtil stringUtil;

    public CustodianDao() {  super(Custodian.class, COLLECTION_NAME, CustodianRef.class, ALLOW_DELETE); }

    public Custodian getCustodianByCustomerId(String customerId) {
        Query<Custodian> query = getQuery();
        query.field(CUSTOMER_ID).equal(customerId);
        return query.get();
    }

    public List<Custodian> getCustodiansBySiteId(String siteId) {
        Query<Custodian> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(siteId);
        query.field(CUSTODIAN_TYPE).equal(ECustodianType.CUSTODIAN.toString());
        return query.asList();
    }

    public Custodian getCustodianByOrgAndCustomer(String customerId, String currentNodeRefId, ECustodianType custodianType) {
        Query<Custodian> query = getQuery();
        query.field(CUSTOMER_ID).equalIgnoreCase(customerId);
        query.field(MANAGED_BY_NODE_REF_ID).equalIgnoreCase(currentNodeRefId);
        query.field(CUSTODIAN_TYPE).equal(custodianType.toString());
        return query.get();
    }

    public Custodian removeCustodianNote(String id, Note note) {
        Query<Custodian> query = getQueryForId(id);
        UpdateOperations<Custodian> op = getDatabaseOperation();
        op.pull("notes", note);
        return findOneAndUpdate(query, op);
    }

    public Custodian saveCustodianNote(String id, Note note) {
        Query<Custodian> query = getQueryForId(id);
        UpdateOperations<Custodian> op = getDatabaseOperation();
        if (!StringUtil.isEmptyOrNull(note.noteId)) {
            query.field("notes.noteId").equal(note.noteId);
            op.set("notes.$", note);
        } else {
            note.noteId = stringUtil.getUUID();
            op.push("notes", note);
        }
        return findOneAndUpdate(query, op);
    }

    public int updateUserProfileRefs(UserProfileRef userProfileRef) {
        return updateRefs(USER_PROFILE_REF, userProfileRef);
    }

    public int updateManagedByNodeRefs(OrganizationRef organizationRef) {
        Query<Custodian> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(organizationRef.getId());
        UpdateOperations<Custodian> op = getDatabaseOperation();
        op.set(MANAGED_BY_NODE_REF, organizationRef);
        return this.update(query, op);
    }

    public int updateCustomerRefs(OrganizationRef organizationRef) {
        Query<Custodian> query = getQuery();
        query.field(CUSTOMER_REF_ID).equal(organizationRef.getId());
        UpdateOperations<Custodian> op = getDatabaseOperation();
        op.set(CUSTOMER_REF, organizationRef);
        return this.update(query, op);
    }

    public List<Custodian> getSubCustodiansByCustomerId(String customerId) {
        Query<Custodian> query = getQuery();
        query.field(CUSTOMER_ID).equal(customerId);
        query.field(CUSTODIAN_TYPE).equal(ECustodianType.SUBCUSTODIAN.toString());
        return query.asList();
    }
}
