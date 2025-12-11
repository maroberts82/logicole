package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.PermissionRef;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.RoleService;

import java.io.IOException;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class UserPermissionSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private RoleService roleService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {

        try {
            PermissionRef permissionRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), PermissionRef.class);
            List<Role> roles = roleService.getRolesForPermission(permissionRef.id);
            syncUtil.logQueryResults(
                    roles.size(), "Role", EReferences.PERMISSION.toString(), permissionRef.id);

            for (Role role : roles) {

                if (dataReferenceUpdate.getEntityDeleted()) {
                    logger.info("Removing {} {} from Role {}",
                            EReferences.PERMISSION.toString(), permissionRef.id, role.getId());
                    deleteRolePermissionRefs(role, permissionRef);
                } else {
                    logger.info(
                            "Updating Role {} from Permission {}", role.getId(), permissionRef.id);
                    updateRolePermissionRefs(role, permissionRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Permission: " + e.getMessage());
        }
    }

    void deleteRolePermissionRefs(Role role, PermissionRef permissionRef) {

        List<PermissionRef> permissionRefs = role.assignedPermissions;

        if (syncUtil.refObjectsHaveDeletes(permissionRefs, permissionRef)) {
            try {
                roleService.saveRolePermissions(role);
            } catch (ObjectNotFoundException e) {
                logger.warn("failed to remove " + EReferences.PERMISSION.toString() + ": " + e.getMessage());
            }
        }
    }

    void updateRolePermissionRefs(Role role, PermissionRef permissionRef) {

        List<PermissionRef> permissionRefs = role.assignedPermissions;

        if (syncUtil.refObjectsHaveUpdates(permissionRefs, permissionRef)) {
            try {
                roleService.saveRolePermissions(role);
            } catch (ObjectNotFoundException e) {
                logger.warn("failed to update " + EReferences.PERMISSION.toString() + ": " + e.getMessage());
            }
        }
    }

}
