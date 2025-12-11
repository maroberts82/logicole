package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.BiReportRef;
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
public class UserReportSyncProcessor implements ISyncProcessor {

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
            BiReportRef reportRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), BiReportRef.class);
            List<Permission> permissions = permissionService.getPermissionsForReport(reportRef.id);
            syncUtil.logQueryResults(
                    permissions.size(), "Permission", EReferences.REPORT.toString(), reportRef.id);

            for (Permission permission : permissions) {

                if (dataReferenceUpdate.getEntityDeleted()) {
                    logger.info("Removing {} {} from Permission {}",
                            EReferences.REPORT.toString(), reportRef.id, permission.getId());
                    deletePermissionReportRefs(permission, reportRef);
                } else {
                    logger.info(
                            "Updating Permission {} from Report {}", permission.getId(), reportRef.id);
                    updatePermissionReportRefs(permission, reportRef);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Report: " + e.getMessage());
        }
    }

    void deletePermissionReportRefs(Permission permission, BiReportRef reportRef) {

        List<BiReportRef> reportRefs = permission.reportRefs;

        if (syncUtil.refObjectsHaveDeletes(reportRefs, reportRef)) {
            try {
                permissionService.savePermissionReports(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("Failed to remove " + EReferences.REPORT.toString() + ": " + e.getMessage());
            }
        }
    }

    void updatePermissionReportRefs(Permission permission, BiReportRef biReportRef) {

        List<BiReportRef> biReportRefs = permission.reportRefs;

        if (syncUtil.refObjectsHaveUpdates(biReportRefs, biReportRef)) {
            try {
                permissionService.savePermissionReports(permission);
            } catch (ObjectNotFoundException e) {
                logger.warn("Failed to update " + EReferences.REPORT.toString() + ": " + e.getMessage());
            }
        }
    }

}
