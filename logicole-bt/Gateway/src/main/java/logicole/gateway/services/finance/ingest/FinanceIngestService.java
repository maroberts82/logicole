package logicole.gateway.services.finance.ingest;

import logicole.apis.finance.IFinanceIngestMicroserviceApi;
import logicole.common.datamodels.communications.finance.gfebs.GfebsIngestWrapper;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.finance.GfebsWrapper;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.finance.FinanceAdminService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class FinanceIngestService extends BaseGatewayService<IFinanceIngestMicroserviceApi> {

    @Inject
    FinanceAdminService financeAdminService;

    public FinanceIngestService() {
        super("FinanceWbs");
    }

    public void ingest(GfebsIngestWrapper gfebsIngestWrapper) {
        if (ERequestSubtype.GFEBS_FUNDING_SOURCE_2494.equals(gfebsIngestWrapper.requestSubtype)) {
            GfebsWrapper wrapper = new GfebsWrapper();
            wrapper.ingestWrapper = gfebsIngestWrapper;
            wrapper.buyerNodeRef = financeAdminService.getLogBuyer(gfebsIngestWrapper.organizationRef.id);
            microservice.ingestWbs(wrapper);
        }
    }

}
