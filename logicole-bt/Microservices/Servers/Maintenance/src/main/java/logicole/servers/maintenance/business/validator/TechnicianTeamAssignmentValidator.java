package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.servers.maintenance.dao.TechnicianTeamAssignmentDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class TechnicianTeamAssignmentValidator extends BaseMaintenanceValidator {
    @Inject
    private TechnicianTeamAssignmentDao technicianTeamAssignmentDao;

    public void validate(TechnicianTeamAssignment technicianTeamAssignment) {
        throwExceptionIfNull(technicianTeamAssignment, "Technician Team Assignment cannot be null");
        throwExceptionIfNull(technicianTeamAssignment.technicianRef, "Technician cannot be null");
        throwExceptionIfBlankOrNull(technicianTeamAssignment.technicianRef.id, "Technician ID cannot be null");
        throwExceptionIfNull(technicianTeamAssignment.maintenanceTeamRef, "Maintenance Team cannot be null");
        throwExceptionIfBlankOrNull(technicianTeamAssignment.maintenanceTeamRef.id, "Maintenance Team ID cannot be null");
        throwExceptionIfNull(technicianTeamAssignment.dateAssigned, "Date Assigned cannot be null");
    }

    public void validateNoPrimaryAssignments(String maintenanceTeamId) {
        long numberOfPrimaryAssignments = technicianTeamAssignmentDao.getMaintenanceTeamPrimaryAssignments(maintenanceTeamId);
        throwExceptionIfTrue(numberOfPrimaryAssignments > 0L, "This team is marked as a primary team in a technician record and must be updated before it can be deleted");
    }

    public void validateRemove(TechnicianTeamAssignment technicianTeamAssignment) {
        validate(technicianTeamAssignment);
        if (technicianTeamAssignment.isPrimaryAssignment) {
            long numberOfAssignments = technicianTeamAssignmentDao.getTechnicianTeamAssignmentCountByTechnicianId(technicianTeamAssignment.technicianRef.id);
            throwExceptionIfTrue(numberOfAssignments > 1, "Cannot remove technician's primary assignment when also assigned to other teams");
        }
    }
}
