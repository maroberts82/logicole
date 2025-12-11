package logicole.servers.realpropertysection.dao.sectionlookup;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintType;
import logicole.common.datamodels.realpropertysection.lookupdata.PaintTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertysection.dao.BaseSectionDao;

import javax.enterprise.context.Dependent;

@Dependent
public class PaintTypeDao extends BaseSectionDao<PaintType> {
    private static final String COLLECTION_NAME = "PaintType";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public PaintTypeDao() { super(PaintType.class, COLLECTION_NAME, PaintTypeRef.class, false); }

    public PaintType findByType(String type) {
        Query<PaintType> query = getQuery();
        query.field("type").equalIgnoreCase(type);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
