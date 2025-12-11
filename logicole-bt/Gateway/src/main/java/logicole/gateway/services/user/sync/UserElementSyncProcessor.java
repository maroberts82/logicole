package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.datamodels.user.Permission;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.PermissionService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class UserElementSyncProcessor implements ISyncProcessor {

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
            ElementRef elementRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ElementRef.class);
            List<Permission> permissions = permissionService.getPermissionsForElement(elementRef.id);
            syncUtil.logQueryResults(
                    permissions.size(), "Permission", EReferences.ELEMENT.toString(), elementRef.id);

            for (Permission permission : permissions) {

                if (dataReferenceUpdate.getEntityDeleted()) {
                    logger.info("Removing {} {} from Permission {}",
                            EReferences.ELEMENT.toString(), elementRef.id, permission.getId());
                    deletePermissionElementRefs(permission, elementRef);
                } else {
                    logger.info(
                            "Updating Permission {} from Element {}", permission.getId(), elementRef.id);
                    updatePermissionElementRefs(permission, elementRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Element: " + e.getMessage());
        }
    }

    void deletePermissionElementRefs(Permission permission, ElementRef elementRef) {

        List<ElementRef> elementRefs = permission.elementRefs;

        if (syncUtil.refObjectsHaveDeletes(elementRefs, elementRef)) {
            try {
                permissionService.savePermissionElements(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("Failed to remove " + EReferences.ELEMENT.toString() + ": " + e.getMessage());
            }
        }
    }

    void updatePermissionElementRefs(Permission permission, ElementRef elementRef) {

        List<ElementRef> elementRefs = permission.elementRefs;

        if (syncUtil.refObjectsHaveUpdates(elementRefs, elementRef)) {
            try {
                permissionService.savePermissionElements(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("failed to update " + EReferences.ELEMENT.toString() + ": " + e.getMessage());
            }
        }
    }

}
