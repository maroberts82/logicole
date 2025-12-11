package logicole.gateway.services.communications.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.communications.DmlssCommunicationsService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class CommunicationsDmlssHostSyncProcessor implements ISyncProcessor {

    @Inject
    private DmlssCommunicationsService dmlssCommunicationsService;

    @Inject
    private JSONUtil jsonUtil;

    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            DmlssHostRef dmlssHostRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), DmlssHostRef.class);
            dmlssCommunicationsService.updateCommunicationsDmlssHostRef(dmlssHostRef);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted DmlssHostRef: " + e.getMessage());
        }
    }
}
