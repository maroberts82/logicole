package logicole.servers.maintenance.business.validator;


import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;
import logicole.servers.maintenance.dao.MaintenanceProcedureDao;
import logicole.servers.maintenance.dao.TestEquipmentSpecialToolDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class TestEquipmentSpecialToolValidator extends BaseMaintenanceValidator {

    @Inject
    private MaintenanceProcedureDao maintenanceProcedureDao;
    @Inject
    private TestEquipmentSpecialToolDao testEquipmentSpecialToolDao;

    protected static final String SITE_DOES_NOT_MATCH_TEST_EQUIPMENT_SPECIAL_TOOLS_SITE = "Test Equipment and Special Tool may not be updated for different site";
    protected static final String DESCRIPTION_REQUIRED = "Description is required";
    protected static final String TEST_EQUIPMENT_SPECIAL_TOOL_EXIST = "A test equipment/special tool already exist for your site with the same description";
    protected static final String TEST_EQUIPMENT_IS_REFERENCED_IN_ACTIVE_PROCEDURE = String.format(IS_REFERENCED_IN_ACTIVE_PROCEDURE, "Test Equipment / Special Tool");

    protected static final String TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED = "Test Equipment/Special Tool is required";

    public void validateAdd(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfNull(testEquipmentSpecialTool, TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED);
        throwExceptionIfBlankOrNull(testEquipmentSpecialTool.description, DESCRIPTION_REQUIRED);
        throwExceptionIfDuplicate(testEquipmentSpecialTool);
    }

    public void validateUpdate(String userSite, TestEquipmentSpecialTool testEquipmentSpecialTool) {
        validateAdd(testEquipmentSpecialTool);
        throwExceptionIfNull(testEquipmentSpecialTool.getId(), TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED);
        throwExceptionIfSiteDoesNotMatchUserSite(userSite, testEquipmentSpecialTool.managedByNodeRef.id);
    }

    public void validateDelete(String userSite, TestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfNull(testEquipmentSpecialTool, TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED);
        throwExceptionIfNull(testEquipmentSpecialTool.getId(), TEST_EQUIPMENT_SPECIAL_TOOL_REQUIRED);
        throwExceptionIfSiteDoesNotMatchUserSite(userSite, testEquipmentSpecialTool.managedByNodeRef.id);
        throwExceptionIfReferencedInActiveProcedure(testEquipmentSpecialTool);
    }

    private void throwExceptionIfSiteDoesNotMatchUserSite(String userSite, String testEquipmentSpecialToolSite) {
        throwExceptionIfTrue(!userSite.equals(testEquipmentSpecialToolSite), SITE_DOES_NOT_MATCH_TEST_EQUIPMENT_SPECIAL_TOOLS_SITE);
    }

    private void throwExceptionIfDuplicate(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfTrue(testEquipmentSpecialToolDao.isDuplicate(testEquipmentSpecialTool), TEST_EQUIPMENT_SPECIAL_TOOL_EXIST);
    }

    private void throwExceptionIfReferencedInActiveProcedure(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        throwExceptionIfTrue(
                maintenanceProcedureDao.isTestEquipmentReferencedInActiveProcedure(testEquipmentSpecialTool.getId()),
                TEST_EQUIPMENT_IS_REFERENCED_IN_ACTIVE_PROCEDURE);
    }
}
