package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.StateRef;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.PermissionService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class UserStateSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private PermissionService permissionService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {

        try {
            StateRef stateRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), StateRef.class);
            List<Permission> permissions = permissionService.getPermissionsForState(stateRef.id);
            syncUtil.logQueryResults(
                    permissions.size(), "Permission", EReferences.STATE.toString(), stateRef.id);

            for (Permission permission : permissions) {

                if (dataReferenceUpdate.getEntityDeleted()) {
                    logger.info("Removing {} {} from Permission {}",
                            EReferences.STATE.toString(), stateRef.id, permission.getId());
                    deletePermissionStateRefs(permission, stateRef);
                } else {
                    logger.info(
                            "Updating Permission {} from State {}", permission.getId(), stateRef.id);
                    updatePermissionStateRefs(permission, stateRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted State: " + e.getMessage());
        }
    }

    void deletePermissionStateRefs(Permission permission, StateRef stateRef) {

        List<StateRef> stateRefs = permission.stateRefs;

        if (syncUtil.refObjectsHaveDeletes(stateRefs, stateRef)) {
            try {
                permissionService.savePermissionStates(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("Failed to remove " + EReferences.STATE.toString() + ": " + e.getMessage());
            }
        }
    }

    void updatePermissionStateRefs(Permission permission, StateRef stateRef) {

        List<StateRef> stateRefs = permission.stateRefs;

        if (syncUtil.refObjectsHaveUpdates(stateRefs, stateRef)) {
            try {
                permissionService.savePermissionStates(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("failed to update " + EReferences.STATE.toString() + ": " + e.getMessage());
            }
        }
    }

}
