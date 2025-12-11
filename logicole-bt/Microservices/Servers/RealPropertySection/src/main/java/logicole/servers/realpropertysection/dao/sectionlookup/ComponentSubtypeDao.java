package logicole.servers.realpropertysection.dao.sectionlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtype;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertysection.dao.BaseSectionDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ComponentSubtypeDao extends BaseSectionDao<ComponentSubtype> {

    private static final String COLLECTION_NAME = "ComponentSubtype";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    
    public ComponentSubtypeDao() { super(ComponentSubtype.class, COLLECTION_NAME, ComponentSubtypeRef.class, false); }

    public ComponentSubtype findByDescription(String description) {
        Query<ComponentSubtype> query = getQuery();
        query.field("description").equalIgnoreCase(description);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
