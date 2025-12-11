package logicole.servers.realpropertyproject.dao.projectlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.CapitalImproveReason;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;

import javax.enterprise.context.Dependent;

@Dependent
public class CapitalImproveReasonDao extends BaseProjectDao<CapitalImproveReason> {
    private static final String COLLECTION_NAME = "CapitalImproveReason";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public CapitalImproveReasonDao() {
        super(CapitalImproveReason.class, COLLECTION_NAME, false);
    }

    public CapitalImproveReason findByCode(String code) {
        Query<CapitalImproveReason> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public CapitalImproveReason findByCodeIgnoreCase(String code) {
        Query<CapitalImproveReason> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}