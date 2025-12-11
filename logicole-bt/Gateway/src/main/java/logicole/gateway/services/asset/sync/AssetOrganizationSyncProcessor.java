package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetGroupService;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;
import logicole.gateway.services.asset.AssetService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AssetOrganizationSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;
    @Inject
    private AssetService assetService;
    @Inject
    private AssetGroupService assetGroupService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            processMaintenanceProcedureUpdates(dataReferenceUpdate);

            OrganizationRef organizationRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
            assetService.updateOrganizationRefsInAssets(organizationRef);
            assetGroupService.updateOrganizationRefInAssetGroups(organizationRef);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Organization: " + e.getMessage());
        }
    }

    private void processMaintenanceProcedureUpdates(DataReferenceUpdate dataReferenceUpdate) {
        try {
            assetMaintenanceProcedureService.processOrganizationRefUpdate(dataReferenceUpdate);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted {}: {}",
                    EReferences.ORGANIZATION.toString(), e.getMessage());
        }
    }

}
