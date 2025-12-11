package logicole.servers.maintenance.business.validator;


import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.servers.maintenance.dao.GenericPartDao;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class GenericPartValidator extends BaseMaintenanceValidator {
    @Inject
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Inject
    private GenericPartDao genericPartDao;

    protected static final String GENERIC_PART_IS_REFERENCED_IN_ACTIVE_PROCEDURE = String.format(IS_REFERENCED_IN_ACTIVE_PROCEDURE, "Generic Part");

    public void validateUpdate(GenericPart genericPart) {
        throwExceptionIfBlankOrNull(genericPart.number, "Part Number is required");
        throwExceptionIfBlankOrNull(genericPart.description, "Part Description is required");
        throwExceptionIfBlankOrNull(genericPart.manufacturer, "Part Manufacturer is required");
        throwExceptionIfNull(genericPart.managedByNodeRef, "Managed By is required");
        throwExceptionIfTrue(genericPartDao.isDuplicate(genericPart), "Generic Part already exists");
    }

    public void validateDelete(String id) {
        throwExceptionIfTrue(
                maintenanceProcedureDao.isGenericPartReferencedInActiveProcedure(id),
                GENERIC_PART_IS_REFERENCED_IN_ACTIVE_PROCEDURE);
    }
}
