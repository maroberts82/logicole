package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.lookupdata.*;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class CleaningRequirementDao extends BaseSpaceDao<CleaningRequirement> {

    private static final String COLLECTION_NAME = "CleaningRequirement";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public CleaningRequirementDao() {
        super(CleaningRequirement.class, COLLECTION_NAME, CleaningRequirementRef.class, false);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

}
