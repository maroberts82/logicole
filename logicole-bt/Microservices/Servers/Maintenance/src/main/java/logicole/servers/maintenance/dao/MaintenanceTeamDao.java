package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.team.MaintenanceTeam;
import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MaintenanceTeamDao extends BaseMaintenanceDao<MaintenanceTeam> {

    private static final String COLLECTION_NAME = "MaintenanceTeam";
    private static final boolean ALLOW_DELETE = false;
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String TEAM_NAME = "name";

    public MaintenanceTeamDao() {
        super(MaintenanceTeam.class, COLLECTION_NAME, MaintenanceTeamRef.class, ALLOW_DELETE);
    }

    public boolean isMaintenanceTeamDefined(MaintenanceTeam maintenanceTeam) {
        String currentNodeId = maintenanceTeam.managedByNodeRef.id;
        String teamName = maintenanceTeam.name;

        Query<MaintenanceTeam> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(MANAGED_BY_NODE_REF_ID).contains(currentNodeId);
        query.field(TEAM_NAME).equalIgnoreCase(teamName);
        return query.count() > 0;
    }

    public List<MaintenanceTeam> getMaintenanceTeams(String currentNodeId) {
        Query<MaintenanceTeam> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(MANAGED_BY_NODE_REF_ID).equal(currentNodeId);
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
