package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class TechnicianTeamAssignmentDao extends BaseMaintenanceDao<TechnicianTeamAssignment> {
    private static final String COLLECTION_NAME = "TechnicianTeamAssignment";
    private static final boolean ALLOW_DELETE = true;
    private static final String IS_TEAM_LEAD = "isTeamLead";
    private static final String IS_PRIMARY_ASSIGNMENT = "isPrimaryAssignment";

    public TechnicianTeamAssignmentDao() {
        super(TechnicianTeamAssignment.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<TechnicianTeamAssignment> getTechnicianTeamAssignmentsByTeamId(String maintenanceTeamId) {
        return getQueryByMaintenanceTeamId(maintenanceTeamId).asList();
    }

    public List<TechnicianTeamAssignment> getTechnicianTeamAssignmentsByTechnicianId(String technicianId) {
        return getQueryByTechnicianId(technicianId).asList();
    }

    public TechnicianTeamAssignment getTechnicianPrimaryAssignment(String technicianId) {
        Query<TechnicianTeamAssignment> query = getQueryByTechnicianId(technicianId);
        query.filter(IS_PRIMARY_ASSIGNMENT, true);
        return query.findFirst();
    }

    public long getTechnicianTeamAssignmentCountByTechnicianId(String technicianId) {
        return getQueryByTechnicianId(technicianId).count();
    }

    public void removeExistingTeamLead(String maintenanceTeamId) {
        Query<TechnicianTeamAssignment> query = getQueryByMaintenanceTeamId(maintenanceTeamId);
        query.filter(IS_TEAM_LEAD, true);
        UpdateOperations<TechnicianTeamAssignment> updateOperations = new UpdateOperations<>();
        updateOperations.set(IS_TEAM_LEAD, false);
        update(query, updateOperations);
    }

    public long getMaintenanceTeamPrimaryAssignments(String maintenanceTeamId) {
        Query<TechnicianTeamAssignment> query = getQueryByMaintenanceTeamId(maintenanceTeamId);
        query.filter(IS_PRIMARY_ASSIGNMENT, true);
        return query.count();
    }

    private Query<TechnicianTeamAssignment> getQueryByMaintenanceTeamId(String maintenanceTeamId) {
        Query<TechnicianTeamAssignment> query = getQuery();
        query.filter("maintenanceTeamRef.id", maintenanceTeamId);
        return query;
    }

    private Query<TechnicianTeamAssignment> getQueryByTechnicianId(String technicianId) {
        Query<TechnicianTeamAssignment> query = getQuery();
        query.filter("technicianRef.id", technicianId);
        return query;
    }

    public void deleteTechnicianTeamAssignmentsForTeam(String maintenanceTeamId) {
        Query<TechnicianTeamAssignment> query = getQueryByMaintenanceTeamId(maintenanceTeamId);
        deleteMany(query.getFilter());
    }

    public int updateMaintenanceTeamRef(MaintenanceTeamRef maintenanceTeamRef) {
        return updateRefs("maintenanceTeamRef", maintenanceTeamRef);
    }
}
