package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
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
public class FacilitySyncProcessor implements ISyncProcessor {
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    AssetService assetService;
    @Inject
    AssetGroupService assetGroupService;
    @Inject
    AssetScheduleService assetScheduleService;
    @Inject
    private ILogger logger;
    
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {

            assetScheduleService.processFacilityRefUpdate(dataReferenceUpdate);

            FacilityRef facilityRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
            if (dataReferenceUpdate.getEntityDeleted().equals(Boolean.TRUE)) {
                logger.info("NOT removing {} {} from any Asset documents.", EReferences.FACILITY.toString(), facilityRef.id);
            } else {
                logger.info("Updating Facility {}.", facilityRef.id);
                assetService.updateFacilityRefsInAssets(facilityRef);
                assetGroupService.updateFacilityRefInAssetGroups(facilityRef);
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Facility: " + e.getMessage());
        }
    }
}
