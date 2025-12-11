package logicole.gateway.services.system.sync;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.system.SystemFeatureFlagService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class ElementSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private SystemFeatureFlagService systemFeatureFlagService;
    @Inject
    private ILogger logger;
  
    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
    	EDataReferenceEventType dataReferenceEventType = EDataReferenceEventType.UPDATE;
        try {
        	if ( Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
        		dataReferenceEventType = EDataReferenceEventType.DELETE;
        	}
            ElementRef elementRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), ElementRef.class);
            systemFeatureFlagService.updateElementRef(elementRef, dataReferenceEventType);

        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Element{}: {} ", EReferences.ELEMENT.toString(),  e.getMessage());
        }
    }

}
