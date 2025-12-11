package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.schedule.ScheduleSummary;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class ScheduleSummaryDao extends BaseAssetDao<ScheduleSummary> {

    private static final String COLLECTION_NAME = "Schedule";
    private static final boolean ALLOW_DELETE = false;

    private static final String MANAGED_BY_ORGANIZATION_REF = "managedByOrganizationRef";

    public ScheduleSummaryDao() {
        super(ScheduleSummary.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_ORGANIZATION_REF, organizationRef);
    }
}
