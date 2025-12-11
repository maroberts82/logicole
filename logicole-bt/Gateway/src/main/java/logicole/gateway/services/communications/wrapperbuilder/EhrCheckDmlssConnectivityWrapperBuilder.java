package logicole.gateway.services.communications.wrapperbuilder;

import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class EhrCheckDmlssConnectivityWrapperBuilder implements IEhrRequestWrapperBuilder {
    @Inject
    private OrganizationService organizationService;

    @Override
    public EhrRequestWrapper buildWrapper(EhrRequest request) {

        EhrRequestWrapper wrapper = new EhrRequestWrapper();
        wrapper.request = request;
        wrapper.requestRecord = new EhrRequestQueueRecord();

        if (!request.argumentList.isEmpty()) {
            List<DmlssHost> dmlssHostList = new ArrayList<>();
            for (String dodaac : request.argumentList) {
                DmlssHost dmlssHost = organizationService.getDmlssHostByDodaac(dodaac);
                if (dmlssHost != null) {
                    dmlssHostList.add(dmlssHost);
                }
            }
            wrapper.dmlssHosts = dmlssHostList;
        } else {
            wrapper.dmlssHosts = organizationService.getDmlssHostList();
        }

        return wrapper;
    }

}
