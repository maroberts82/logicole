package logicole.gateway.services.system.sync;

import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.system.SystemFeatureFlagService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class EndpointSyncProcessor implements ISyncProcessor {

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
            EndpointRef endpointRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), EndpointRef.class);
            systemFeatureFlagService.updateEndpointRef(endpointRef, dataReferenceEventType);

        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Endpoint{}: {} ", EReferences.ENDPOINT.toString(),  e.getMessage());
        }
    }

}
