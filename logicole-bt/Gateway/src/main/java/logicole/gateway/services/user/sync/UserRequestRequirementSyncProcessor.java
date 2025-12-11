package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserRequirementRef;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.UserRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class UserRequestRequirementSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private UserRequestService userRequestService;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        UserRequirementRef userRequirementRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), UserRequirementRef.class);
        userRequestService.updateUserRequestRequirementRefs(userRequirementRef);
    }
}
