package logicole.servers.finance.business.ingest;

import logicole.apis.finance.IFinanceIngestMicroserviceApi;
import logicole.common.datamodels.finance.GfebsWrapper;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.FundingSourceFactory;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class FinanceIngestMicroservice extends Microservice implements IFinanceIngestMicroserviceApi {
    @Inject
    FundingSourceFactory fundingSourceFactory;

    public FinanceIngestMicroservice() {
        super("FinanceIngest");
    }

    @Override
    protected void postConstruct() {
    }

    @Override
    public void ingestWbs(GfebsWrapper gfebsWrapper) {
        fundingSourceFactory.createFundingSource(gfebsWrapper);
    }

}