package logicole.gateway.services.organization.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.CustodianService;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class OrganizationSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CustodianService custodianService;
    @Inject
    private OrganizationService organizationService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {
        try {
            OrganizationRef organizationRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
            custodianService.updateManagedByNodeRefs(organizationRef);
            custodianService.updateCustomerRefs(organizationRef);
            organizationService.updateOrgRefs(organizationRef);

        } catch (IOException e) {
            logger.error("An error occurred while processing the updated Managed By Node: " + e.getMessage());
        }
    }

}
