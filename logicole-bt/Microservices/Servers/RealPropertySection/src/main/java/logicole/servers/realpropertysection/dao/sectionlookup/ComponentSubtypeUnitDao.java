package logicole.servers.realpropertysection.dao.sectionlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeUnit;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeUnitRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertysection.dao.BaseSectionDao;

import javax.enterprise.context.Dependent;

@Dependent
public class ComponentSubtypeUnitDao extends BaseSectionDao<ComponentSubtypeUnit> {

    private static final String COLLECTION_NAME = "ComponentSubtypeUnit";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ComponentSubtypeUnitDao() { super(ComponentSubtypeUnit.class, COLLECTION_NAME, ComponentSubtypeUnitRef.class, false); }

    public ComponentSubtypeUnit findByDescription(String description) {
        Query<ComponentSubtypeUnit> query = getQuery();
        query.field("description").equalIgnoreCase(description);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}


