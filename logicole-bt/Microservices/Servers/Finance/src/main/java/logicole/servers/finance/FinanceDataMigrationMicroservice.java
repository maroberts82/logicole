package logicole.servers.finance;

import logicole.apis.finance.IFinanceDataMigrationMicroserviceApi;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.datamigration.CommodityCodeRefMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingNodeChildMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingNodeMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingSourceMigrationWrapper;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.FinanceDataMigrationManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class FinanceDataMigrationMicroservice extends Microservice implements IFinanceDataMigrationMicroserviceApi {

    @Inject
    FinanceDataMigrationManager dataMigrationManager;

    public FinanceDataMigrationMicroservice() {
        super("Finance Data Migration");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = dataMigrationManager;
    }

    @Override
    public FundingNode convertFundingNode(FundingNodeMigrationWrapper fundingNodeMigrationWrapper) {
        return dataMigrationManager.convertFundingNode(fundingNodeMigrationWrapper);
    }

    @Override
    public FundingNodeChild convertFundingNodeChild(FundingNodeChildMigrationWrapper childMigrationWrapper) {
        return dataMigrationManager.convertFundingNodeChild(childMigrationWrapper);
    }

    @Override
    public FundingSource convertFundingSource(FundingSourceMigrationWrapper fundingSourceMigrationWrapper) {
        return dataMigrationManager.convertFundingSource(fundingSourceMigrationWrapper);
    }

    @Override
    public FundingNode getFundingNodeByMigrationKey(String migrationKey) {
        return dataMigrationManager.getFundingNodeByMigrationKey(migrationKey);
    }

    @Override
    public FundingNodeRef getExpenseCenterByMigrationId(String migrationKey) {
        return dataMigrationManager.getExpenseCenterByMigrationId(migrationKey);
    }

    @Override
    public CommodityCodeRef getCommodityCodeRef(String financialSystemId, CommodityCodeRefMigrationWrapper wrapper) {
        return dataMigrationManager.getCommodityCodesBySystemAndCode(financialSystemId, wrapper.commodityCodeRef, wrapper.commodityUsageType);
    }
}
