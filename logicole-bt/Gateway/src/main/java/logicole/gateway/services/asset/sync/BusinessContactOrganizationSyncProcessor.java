package logicole.gateway.services.asset.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.asset.BusinessContactService;

import java.io.IOException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class BusinessContactOrganizationSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private BusinessContactService businessContactService;
    @Inject
    private ILogger logger;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate){
        try{
            OrganizationRef organizationRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
            logger.info("Updating Service Contact records for OrganizationRef id of {}.", organizationRef.id);
            businessContactService.updateOrgRefsInBusinessContact(organizationRef);

        } catch(IOException e){
            logger.error("An error occurred while processing the updated or deleted Organization:" + e.getMessage());
        }
    }

}
