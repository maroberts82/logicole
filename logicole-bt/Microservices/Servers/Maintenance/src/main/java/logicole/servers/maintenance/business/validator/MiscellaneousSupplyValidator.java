package logicole.servers.maintenance.business.validator;


import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import logicole.servers.maintenance.dao.MiscellaneousSupplyDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class MiscellaneousSupplyValidator extends BaseMaintenanceValidator {
    @Inject
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Inject
    private MiscellaneousSupplyDao miscellaneousSupplyDao;

    protected static final String MISC_SUPPLY_IS_REFERENCED_IN_ACTIVE_PROCEDURE = String.format(IS_REFERENCED_IN_ACTIVE_PROCEDURE, "Miscellaneous Supply");

    public void validateUpdate(MiscellaneousSupply miscellaneousSupply) {
        throwExceptionIfBlankOrNull(miscellaneousSupply.description, "Description is required");
        throwExceptionIfNull(miscellaneousSupply.managedByNodeRef, "Managed By is required");
        throwExceptionIfTrue(miscellaneousSupplyDao.isDuplicate(miscellaneousSupply), "Miscellaneous Supply already exists");
    }

    public void validateDelete(String id) {
        throwExceptionIfTrue(
                maintenanceProcedureDao.isMiscSupplyReferencedInActiveProcedure(id),
                MISC_SUPPLY_IS_REFERENCED_IN_ACTIVE_PROCEDURE);
    }
}
