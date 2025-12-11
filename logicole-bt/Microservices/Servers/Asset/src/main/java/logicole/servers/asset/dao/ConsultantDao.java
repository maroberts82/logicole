package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.ConsultantRef;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ConsultantDao extends BaseAssetDao<Consultant> {

    private static final String COLLECTION_NAME = "Consultant";
    private static final boolean ALLOW_DELETE = false;

    private static final String IS_ACTIVE = "isActive";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String MODALITY_REFS = "modalityRefs";
    private static final String MODALITY_REFS_ID = MODALITY_REFS + ".id";
    private static final String USER_PROFILE_REF = "userProfileRef";
    private static final String USER_PROFILE_REF_ID = USER_PROFILE_REF + ".id";

    public ConsultantDao() {
        super(Consultant.class, COLLECTION_NAME, ConsultantRef.class, ALLOW_DELETE);
    }

    public List<Consultant> getAllActiveConsultantsByOrg(String orgId) {
        Query<Consultant> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.field(MANAGED_BY_NODE_ID).equal(orgId);
        return query.asList();
    }

    public List<Consultant> getAllConsultantsByOrg(String orgId) {
        Query<Consultant> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(orgId);
        return query.asList();
    }

    public Consultant findByUserIdAndOrg(String userProfileId, String orgId) {
        Query<Consultant> query = getQuery();
        query.field(USER_PROFILE_REF_ID).equal(userProfileId);
        query.field(MANAGED_BY_NODE_ID).equal(orgId);
        return query.get();
    }

    public Boolean getHasConsultantsByModalityAndOrg(String modalityId, String orgId) {
        Query<Consultant> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.field(MODALITY_REFS_ID).equal(modalityId);
        query.field(MANAGED_BY_NODE_ID).equal(orgId);
        return !query.asList().isEmpty();
    }

    public Consultant setConsultantIsActive(String id, boolean isActive) {
        UpdateOperations<Consultant> op = getDatabaseOperation();
        op.set(IS_ACTIVE, isActive);
        return findOneAndUpdate(id, op);
    }

    public List<Consultant> getAllConsultantsByModality(String modalityId) {
        Query<Consultant> query = getQuery();
        query.field(MODALITY_REFS_ID).equal(modalityId);
        return query.asList();
    }

    public List<Consultant> getActiveConsultantsByModality(String modalityId) {
        Query<Consultant> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.field(MODALITY_REFS_ID).equal(modalityId);
        return query.asList();
    }

    public Integer addModalityRef(List<String> ids, ModalityRef modalityRef) {
        Query<Consultant> query = getQueryByIds(ids);
        UpdateOperations<Consultant> op = getDatabaseOperation();
        op.push(MODALITY_REFS, modalityRef);
        return update(query, op);
    }

    public Integer removeModalityRef(ModalityRef modalityRef) {
        Query<Consultant> query = getQuery();
        UpdateOperations<Consultant> op = getDatabaseOperation();
        op.pull(MODALITY_REFS, modalityRef);
        return update(query, op);
    }

    public Integer removeModalityRef(List<String> ids, ModalityRef modalityRef) {
        Query<Consultant> query = getQueryByIds(ids);
        UpdateOperations<Consultant> op = getDatabaseOperation();
        op.pull(MODALITY_REFS, modalityRef);
        return update(query, op);
    }

    public int updateModalityRef(ModalityRef modalityRef) {
        Query<Consultant> query = getQuery();
        query.field(MODALITY_REFS_ID).equal(modalityRef.id);
        UpdateOperations<Consultant> op = getDatabaseOperation();
        op.set("modalityRefs.$", modalityRef);
        return update(query, op);
    }

    public int updateUserProfileRef(UserProfileRef userProfileRef) {
        return updateRefs(USER_PROFILE_REF, userProfileRef);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

}
