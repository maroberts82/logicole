package logicole.servers.maintenance.business;

import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.maintenance.business.validator.MaintenanceActivityValidator;
import logicole.servers.maintenance.dao.MaintenanceActivityDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaintenanceActivityManager extends BaseManager {

    @Inject
    private MaintenanceActivityDao maintenanceActivityDao;
    @Inject
    private MaintenanceActivityValidator maintenanceActivityValidator;

    public MaintenanceActivity findById(String id) {
        return maintenanceActivityDao.findById(id);
    }

    public MaintenanceActivity createMaintenanceActivity(MaintenanceActivity maintenanceActivity) {
        maintenanceActivityValidator.validate(maintenanceActivity);
        maintenanceActivityValidator.validateMaintenanceActivityNotDuplicate(maintenanceActivity);
        if (maintenanceActivity.isDefault) {
            maintenanceActivityValidator.validateOnlyOneMaintenanceActivityIsDefault(maintenanceActivity);
        }
        return maintenanceActivityDao.insert(maintenanceActivity);
    }

    public List<MaintenanceActivity> getMaintenanceActivities() {
        String currentNodeId = getCurrentUser().currentOrgId;
        return maintenanceActivityDao.getMaintenanceActivities(currentNodeId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int recsUpdated = 0;
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                recsUpdated = processOrganizationRefUpdate(dataReferenceUpdate);
                break;
            default:
                logger.warn(String.format("Invalid DataReferenceUpdate object type specified (%s)", dataReferenceUpdate.getRefObjectName()));
        }
        logger.info("Processed {} data reference updates in MaintenanceActivity for Ref type {}",
                recsUpdated, dataReferenceUpdate.getRefObjectName());
    }

    private int processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) {
        OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
        if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
            throw new ApplicationException("Not valid to delete an OrganizationRef.");
        }
        return maintenanceActivityDao.updateOrganizationRef(organizationRef);
    }
}
