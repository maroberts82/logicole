package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.EndpointRef;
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
public class UserEndpointSyncProcessor implements ISyncProcessor {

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
            EndpointRef endpointRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), EndpointRef.class);
            List<Permission> permissions = permissionService.getPermissionsForEndpoint(endpointRef.id);
            syncUtil.logQueryResults(
                    permissions.size(), "Permission", EReferences.ENDPOINT.toString(), endpointRef.id);

            for (Permission permission : permissions) {

                if (dataReferenceUpdate.getEntityDeleted()) {
                    logger.info("Removing {} {} from Permission {}",
                            EReferences.ENDPOINT.toString(), endpointRef.id, permission.getId());
                    deletePermissionEndpointRefs(permission, endpointRef);
                } else {
                    logger.info(
                            "Updating Permission {} from Endpoint {}", permission.getId(), endpointRef.id);
                    updatePermissionEndpointRefs(permission, endpointRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Endpoint: " + e.getMessage());
        }
    }

    void deletePermissionEndpointRefs(Permission permission, EndpointRef endpointRef) {

        List<EndpointRef> endpointRefs = permission.endpointRefs;

        if (syncUtil.refObjectsHaveDeletes(endpointRefs, endpointRef)) {
            try {
                permissionService.savePermissionEndpoints(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("Failed to remove " + EReferences.ENDPOINT.toString() + ": " + e.getMessage());
            }
        }
    }

    void updatePermissionEndpointRefs(Permission permission, EndpointRef endpointRef) {

        List<EndpointRef> endpointRefs = permission.endpointRefs;

        if (syncUtil.refObjectsHaveUpdates(endpointRefs, endpointRef)) {
            try {
                permissionService.savePermissionEndpoints(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("failed to update " + EReferences.ENDPOINT.toString() + ": " + e.getMessage());
            }
        }
    }

}
