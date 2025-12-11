package logicole.servers.finance.dao;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FundingNodeConfigDao extends BaseFinanceDao<FundingNodeConfig> {
    private static final String COLLECTION_NAME = "FundingNodeConfig";
    private static final String FINANCIALSYSTEMREF_ID = "financialSystemRef.id";
    private static final String TYPE = "type";
    private static final String SUBTYPE = "subType";

    public FundingNodeConfigDao() {
        super(FundingNodeConfig.class,COLLECTION_NAME);
    }

    public List<FundingNodeConfig> getAllowCreateConfigsByFinancialSystem(String financialSystemId) {
        Query<FundingNodeConfig> query = getQuery();
        query.field(FINANCIALSYSTEMREF_ID).equal(financialSystemId);
        query.field("allowCreate").equal(true);

        return query.asList();
    }

    public FundingNodeConfig getFundingNodeConfigByType(
            String financialSystemNameId,
            EFundingSourceType type,
            EFundingSourceSubType subType) {

        Query<FundingNodeConfig> query = getQuery();
        query.field(FINANCIALSYSTEMREF_ID).equal(financialSystemNameId);
        query.field(TYPE).equal(type.name());
        query.field(SUBTYPE).equal(subType.name());

        List<FundingNodeConfig> fundingNodeConfigList = query.asList();

        FundingNodeConfig retVal = null;

        if (fundingNodeConfigList.isEmpty()) {
            logger.info(
                    "getFundingNodeConfigByType call - financialSystemName - {}, type - {}, subType - {}. records found 0",
                    financialSystemNameId,type,subType);
        } else {
            logger.info(
                    "getFundingNodeConfigByType call - financialSystemName - {}, type - {}, subType - {}. records found {}",
                    financialSystemNameId,type,subType, fundingNodeConfigList.size());
            retVal = fundingNodeConfigList.get(0);
        }

        return retVal;
    }

    public List<FundingNodeConfig> getFundingNodeConfigsByFinanceSystem(String financeSystemName) {

        Query<FundingNodeConfig> query = getQuery();
        query.field(FINANCIALSYSTEMREF_ID).equal(financeSystemName);

        return query.asList();
    }

    public List<String> getSubTypesByFinancialSystems(List<String> financialSystems) {

        Query<FundingNodeConfig> query = getQuery();
        query.field(FINANCIALSYSTEMREF_ID).hasAnyOf(financialSystems);

        return query.distinct(SUBTYPE, new BasicDBObject());

    }
}
