package logicole.servers.realpropertyproject.dao.projectlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ProjectTypeDao extends BaseProjectDao<ProjectType> {
    private static final String COLLECTION_NAME = "ProjectType";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ProjectTypeDao() {
        super(ProjectType.class, COLLECTION_NAME, false);
    }

    public ProjectType findByType(String type) {
        Query<ProjectType> query = getQuery();
        query.field("type").equal(type);
        return query.get();
    }

    public ProjectType findByTypeIgnoreCase(String type) {

        Query<ProjectType> query = getQuery();
        query.field("type").equalIgnoreCase(type);

        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
