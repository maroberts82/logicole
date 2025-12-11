package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.BiReport;
import logicole.common.datamodels.user.Element;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.State;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.PermissionService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class UserFeatureFlagSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private PermissionService permissionService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) throws IOException {

        FeatureFlagRef featureFlagRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), FeatureFlagRef.class);

        if (dataReferenceUpdate.getEntityDeleted()) {
            permissionService.removeReportFeatureFlags(featureFlagRef);
        } else {
            permissionService.updateReportFeatureFlags(featureFlagRef);
        }
    }

  
    void updateReports(List<BiReport> reports, FeatureFlagRef featureFlagRef, boolean isDeleted) throws IOException {
        for (BiReport report : reports) {

            if (isDeleted) {
                logger.info("Removing {} {} from Report {}",
                        EReferences.REPORT.toString(), featureFlagRef.id, report.getId());
                report.featureFlagRef = null;
            } else {
                logger.info(
                        "Updating Report {} from Feature Flag {}", report.getId(), featureFlagRef.id);
                report.featureFlagRef = featureFlagRef;
            }
            permissionService.saveReport(report);
        }
    }
}
