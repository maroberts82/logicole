package logicole.common.servers.businessevent;

import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.RequestData;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import java.util.function.Function;

@RequestScoped
public class BusinessEventProcessor {

    @Inject
    private RequestData requestData;

    public <T> T handleEvent(BaseManager manager, Function<BusinessEventHistory, T> someFunction) {
        CurrentUserBtRef currUserRef = requestData.getCurrentUserRef();
        BusinessEventHistory businessEventHistory = new BusinessEventHistory(
                currUserRef.id,
                currUserRef.fullName,
                currUserRef.organizationRef);
        // TODO: Current orgId added to ancestry because we don't yet have the appropriate OrganizationRef.
        //       This will be fixed when the ref is available.
        businessEventHistory.setNewObjectId();

        T result = someFunction.apply(businessEventHistory);
        manager.saveBusinessEvent(businessEventHistory);

        return result;
    }
}
