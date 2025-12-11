package logicole.servers.finance.dao;


import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class FinancialSystemDao extends BaseFinanceDao<FinancialSystem> {
    private static final String COLLECTION_NAME = "FinancialSystem";

    public FinancialSystemDao() {
        super(FinancialSystem.class, COLLECTION_NAME);
    }

    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigListByType(
            String financialSystemId,
            String fieldType) {

        Query<FinancialSystem> query = getQuery();
        query.field("_id").equal(new ObjectId(financialSystemId));

        List<FinancialSystem> financialSystemList = query.asList();

        List<FundingSourceFieldConfig> retVal = new ArrayList<>();
        if (financialSystemList != null && financialSystemList.size() > 0) {
            List<FundingSourceFieldConfig> fieldConfigList = financialSystemList.get(0).fields;

            if (fieldType != null) {
                for (FundingSourceFieldConfig field : fieldConfigList) {
                    if (field.type.toString().equals(fieldType)) {
                        retVal.add(field);
                    }
                }
            } else {
                retVal = fieldConfigList;
            }
        }

        return retVal;
    }

    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigList(
            String financialSystemId) {

        return getFinancialSystemFieldConfigListByType(financialSystemId, null);
    }

}
