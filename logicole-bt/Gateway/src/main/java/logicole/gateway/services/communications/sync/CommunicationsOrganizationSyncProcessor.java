package logicole.gateway.services.communications.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.communications.CommunicationsResponseService;
import logicole.gateway.services.communications.DmlssCommunicationsService;
import logicole.gateway.services.communications.EntityGlobalLocatorNumberService;
import logicole.gateway.services.communications.ResponseAuditService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class CommunicationsOrganizationSyncProcessor implements ISyncProcessor {

    @Inject
    private CommunicationsResponseService communicationsResponseService;
    @Inject
    private DmlssCommunicationsService dmlssCommunicationsService;
    @Inject
    private EntityGlobalLocatorNumberService entityGlobalLocationNumberService;
    @Inject
    private ResponseAuditService responseAuditService;

    @Inject
    private JSONUtil jsonUtil;

    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            OrganizationRef orgRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
            communicationsResponseService.updateCommunicationResponseNodeRef(orgRef);
            entityGlobalLocationNumberService.updateEntityGlobalLocationNumberNodeRef(orgRef);
            responseAuditService.updateResponseAuditNodeRef(orgRef);
            dmlssCommunicationsService.updateCommunicationsDmlssHostRefNodeRef(orgRef);
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated or deleted Organization: " + e.getMessage());
        }
    }
}
