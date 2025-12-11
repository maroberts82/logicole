package logicole.servers.workorder.dao;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.datamodels.workorder.CmmsError;
import logicole.common.datamodels.workorder.CmmsErrorSearchCriteria;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class CmmsErrorDao extends BaseWorkOrderDao<CmmsError> {

    private static final String COLLECTION_NAME = "CmmsError";
    private static final boolean ALLOW_DELETE = false;
    private static final String ACTION_DATE = "actionDate";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";
    private static final String MANAGED_BY_ORG_REF_ANCESTRY = "managedByOrganizationRef.ancestry";
    private static final String MANAGED_BY_ORG_REF = "managedByOrganizationRef";

    public CmmsErrorDao() {
        super(CmmsError.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    private Query<CmmsError> createCmmsErrorsQuery(CmmsErrorSearchCriteria searchCriteria, String scopeOrgId) {
        Query<CmmsError> query = this.getQuery();
        List<Constraint> filters = new ArrayList<>();
        query.limit(1000);

        if (searchCriteria != null) {
            if (searchCriteria.fromDate != null) {
                filters.add(query.criteria(ACTION_DATE).greaterThanOrEq(searchCriteria.fromDate));
            }

            if (searchCriteria.toDate != null) {
                filters.add(query.criteria(ACTION_DATE).lessThanOrEqual(searchCriteria.toDate));
            }

            if (!StringUtil.isBlankOrNull(searchCriteria.facilityId)) {
                filters.add(query.criteria(FACILITY_REF_ID).equal(searchCriteria.facilityId));
            }

            if (!ListUtil.isEmpty(searchCriteria.siteIds)) {
                filters.add(query.criteria(SITE_REF_ID).in(searchCriteria.siteIds));
            }
            if (!filters.isEmpty()) {
                query.and(filters);
            }
        }

        if (!StringUtil.isBlankOrNull(scopeOrgId)) {
            query.and(query.criteria(MANAGED_BY_ORG_REF_ANCESTRY).contains(scopeOrgId));
        }

        query.order(ACTION_DATE);
        return query;
    }

    public List<CmmsError> getCmmsErrors(CmmsErrorSearchCriteria searchCriteria, String scopeOrgId) {
        return createCmmsErrorsQuery(searchCriteria, scopeOrgId).asList();
    }

    public long getNumberOfCmmsErrors(CmmsErrorSearchCriteria searchCriteria, String scopeOrgId) {
        return createCmmsErrorsQuery(searchCriteria, scopeOrgId).count();
    }

    public void deleteById(String id, CurrentUserBtRef currentUserBtRef) {
        Query<CmmsError> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<CmmsError> updateOperations = getDatabaseOperation();
        updateOperations.set("deletedByUserRef", currentUserBtRef);
        updateOperations.set("deletedDate", new Date());
        update(query, updateOperations);

        super.deleteById(id);
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    @Override
    public List<CmmsError> findAll() {
        // TODO remove this method after BaseMongoDao findAll() bug is fixed (currently includes
        // soft-deleted recs in result)
        Query<CmmsError> query = getQuery();
        query.or(
                query.criteria("_metadata.isDeleted").doesNotExist(),
                query.criteria("_metadata.isDeleted").equal(false)
        );
        return query.asList();
    }

    public int updateManagedByOrganizationRef(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_ORG_REF, organizationRef);
    }

}
