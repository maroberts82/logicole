package logicole.servers.realpropertyproject.dao.projectlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCode;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ProjectCodeDao extends BaseProjectDao<ProjectCode> {
    private static final String COLLECTION_NAME = "ProjectCode";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ProjectCodeDao() {
        super(ProjectCode.class, COLLECTION_NAME, false);
    }

    public ProjectCode findByCode(String code) {
        Query<ProjectCode> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public ProjectCode findByCodeIgnoreCase(String code) {
        Query<ProjectCode> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
