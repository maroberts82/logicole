package logicole.servers.maintenance.business;

import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.datamodels.maintenance.technician.TechnicianTeamAssignment;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.business.BaseManager;
import logicole.servers.maintenance.business.validator.TechnicianTeamAssignmentValidator;
import logicole.servers.maintenance.dao.TechnicianTeamAssignmentDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class TechnicianTeamAssignmentManager extends BaseManager {
    @Inject
    private TechnicianTeamAssignmentDao technicianTeamAssignmentDao;
    @Inject
    private TechnicianTeamAssignmentValidator technicianTeamAssignmentValidator;

    public List<TechnicianTeamAssignment> getTechnicianTeamAssignmentsByTeamId(String maintenanceTeamId) {
        return technicianTeamAssignmentDao.getTechnicianTeamAssignmentsByTeamId(maintenanceTeamId);
    }

    public List<TechnicianTeamAssignment> getTechnicianTeamAssignmentsByTechnicianId(String technicianId) {
        return technicianTeamAssignmentDao.getTechnicianTeamAssignmentsByTechnicianId(technicianId);
    }

    public TechnicianTeamAssignment addTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        technicianTeamAssignmentValidator.validate(technicianTeamAssignment);
        long technicianTeamAssignmentCount = technicianTeamAssignmentDao.getTechnicianTeamAssignmentCountByTechnicianId(technicianTeamAssignment.technicianRef.id);
        if (technicianTeamAssignmentCount > 0) {
            updateTechnicianPrimaryAssignment(technicianTeamAssignment);
        } else {
            technicianTeamAssignment.isPrimaryAssignment = true;
        }
        if (technicianTeamAssignment.isTeamLead) {
            technicianTeamAssignmentDao.removeExistingTeamLead(technicianTeamAssignment.maintenanceTeamRef.id);
        }
        return technicianTeamAssignmentDao.insert(technicianTeamAssignment);
    }

    private void updateTechnicianPrimaryAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        TechnicianTeamAssignment technicianPrimaryAssignment = technicianTeamAssignmentDao.getTechnicianPrimaryAssignment(technicianTeamAssignment.technicianRef.id);
        if (technicianTeamAssignment.isPrimaryAssignment && technicianPrimaryAssignment != null) {
            technicianPrimaryAssignment.isPrimaryAssignment = false;
            technicianTeamAssignmentDao.update(technicianPrimaryAssignment);
        }
    }

    public TechnicianTeamAssignment updateTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        technicianTeamAssignmentValidator.validate(technicianTeamAssignment);
        updateTechnicianPrimaryAssignment(technicianTeamAssignment);
        if (technicianTeamAssignment.isTeamLead) {
            technicianTeamAssignmentDao.removeExistingTeamLead(technicianTeamAssignment.maintenanceTeamRef.id);
        }
        return technicianTeamAssignmentDao.update(technicianTeamAssignment);
    }

    public void removeTechnicianTeamAssignment(TechnicianTeamAssignment technicianTeamAssignment) {
        technicianTeamAssignmentValidator.validateRemove(technicianTeamAssignment);
        technicianTeamAssignmentDao.delete(technicianTeamAssignment);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int recsUpdated = 0;
        if ("MaintenanceTeamRef".equals(dataReferenceUpdate.getRefObjectName())) {
            recsUpdated = processMaintenanceTeamRefUpdate(dataReferenceUpdate);
        } else {
            logger.warn(String.format("Invalid DataReferenceUpdate object type specified (%s)", dataReferenceUpdate.getRefObjectName()));
        }
        logger.info("Processed {} data reference updates in TechnicianTeamAssignment for Ref type {}",
                recsUpdated, dataReferenceUpdate.getRefObjectName());
    }

    private int processMaintenanceTeamRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        MaintenanceTeamRef maintenanceTeamRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), MaintenanceTeamRef.class);
        if (Boolean.FALSE.equals(dataReferenceUpdate.getEntityDeleted())) {
            return technicianTeamAssignmentDao.updateMaintenanceTeamRef(maintenanceTeamRef);
        } else {
            return 0;
        }
    }
}
