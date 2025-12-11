package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import org.apache.commons.collections4.CollectionUtils;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class CommodityCodeDao extends BaseFinanceDao<CommodityCode> {

    private static final String COLLECTION_NAME = "CommodityCode";
    private static final String FINANCIAL_SYSTEM_ID = "financialSystemRef.id";

    public CommodityCodeDao() {
        super(CommodityCode.class, COLLECTION_NAME);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public List<CommodityCode> getCommodityByFinancialSystem(String financialSystemId) {
        Query<CommodityCode> query = getQuery();
        query.field(FINANCIAL_SYSTEM_ID).equal(financialSystemId);
        return query.asList();
    }

    public List<CommodityCode> getCommodityByFinancialSystemType(String financialSystemId, String commType) {
        Query<CommodityCode> query = getQuery();
        query.field(FINANCIAL_SYSTEM_ID).equal(financialSystemId);
        Pattern pattern = buildPattern(commType);
//        query.field("commodityType").equal(commType);
        query.criteria("commodityType").regexMatchIgnoreCase(pattern.pattern());
        return query.asList();
    }

    public List<CommodityCode> getCommodityCodesByName(String financialSystemId, String commodityClassName) {
        Query<CommodityCode> query = getQuery();
        query.field(FINANCIAL_SYSTEM_ID).equal(financialSystemId);
        Pattern pattern = buildPattern(commodityClassName);
//        query.field("commodityType").equal(commType);
        query.criteria("commodityClassName").regexMatchIgnoreCase(pattern.pattern());
        return query.asList();
    }

    public List<CommodityCode> getCommodityCodesBySystemAndUsage(String financialSystemId, String commodityUsageType) {
        Query<CommodityCode> query = getQuery();
        query.criteria("usageType").contains(commodityUsageType);
        query.field(FINANCIAL_SYSTEM_ID).equal(financialSystemId);
        query.order(Sort.ascending("code"));
        return query.asList();
    }

    public List<CommodityCode> getCommodityCodes(String financialSystemId, String commodityCode, String commodityUsageType) {
        Query<CommodityCode> query = getQuery();
        query.field("code").equal(commodityCode);
        query.field(FINANCIAL_SYSTEM_ID).equal(financialSystemId);
        query.field("usageType").contains(commodityUsageType);
        return query.asList();
    }


    public List<CommodityCodeRef> getCommodityCodeRefsByTransportation(String financialSystemId) {
        List<CommodityCodeRef> commodityCodeRefs = new ArrayList<>();

        List<CommodityCode> commodityCodes = this.getCommodityCodesBySystemAndUsage(financialSystemId, "Transportation");
        if (CollectionUtils.isNotEmpty(commodityCodes)) {
            for (CommodityCode commodityCode : commodityCodes) {
                commodityCodeRefs.add(commodityCode.getRef());
            }
        }
        return commodityCodeRefs;
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
