package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetGroupService;
import logicole.gateway.services.asset.AssetScheduleService;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetInstallationSiteSyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetService assetService;
    @Inject
    private AssetGroupService assetGroupService;
    @Inject
    private AssetScheduleService assetScheduleService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            SiteRef installationSiteRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), SiteRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(Boolean.TRUE)) {
                logger.info("NOT removing {} {} from any Asset documents.", EReferences.SITE.toString(), installationSiteRef.id);
            } else {
                logger.info("Updating Installation Site {}.", installationSiteRef.id);
                assetService.updateInstallationSiteRefsInAssets(installationSiteRef);
                assetGroupService.updateInstallationSiteRefsInAssetGroups(installationSiteRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Installation: " + e.getMessage());
        }
    }
}
