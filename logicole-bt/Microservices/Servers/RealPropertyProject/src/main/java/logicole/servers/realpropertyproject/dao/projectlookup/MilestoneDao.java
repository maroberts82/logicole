package logicole.servers.realpropertyproject.dao.projectlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.Milestone;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;

import javax.enterprise.context.Dependent;

@Dependent
public class MilestoneDao extends BaseProjectDao<Milestone> {
    private static final String COLLECTION_NAME = "Milestone";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public MilestoneDao() {
        super(Milestone.class, COLLECTION_NAME, false);
    }

    public Milestone findByCode(String code) {
        Query<Milestone> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public Milestone findByCodeIgnoreCase(String code) {
        Query<Milestone> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}