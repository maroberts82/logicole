package logicole.servers.finance.business;

import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.datamigration.FundingNodeChildMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingNodeMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingSourceMigrationWrapper;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.CommodityCodeDao;
import logicole.servers.finance.dao.FinanceDataMigrationDao;
import logicole.servers.finance.dao.FundingSourceDataMigrationDao;
import org.apache.commons.collections4.CollectionUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class FinanceDataMigrationManager extends BaseManager {
    @Inject
    private FinanceDataMigrationDao financeDataMigrationDao;
    @Inject
    private FundingSourceDataMigrationDao financeSourceDataMigrationDao;
    @Inject
    private CommodityCodeDao commodityCodeDao;
    @Inject
    private FundingNodeManager fundingNodeManager;

    private static String NERP_FINANCIAL_SYSTEM_ID = "60e89a26da3c6a2f7a643936";

    public FundingNode convertFundingNode(FundingNodeMigrationWrapper fundingNodeMigrationWrapper) {

        FundingSource fundingSource = financeSourceDataMigrationDao.findByMigrationKey(fundingNodeMigrationWrapper.fundingSourceMigrationKey);

        if (fundingSource == null) {
            throw new ApplicationException("Funding Source migration key not found - " + fundingNodeMigrationWrapper.fundingSourceMigrationKey);
        }
        FundingNode fundingNode = fundingNodeMigrationWrapper.fundingNode;
        fundingNode.fundingSourceRefs.clear();
        fundingNode.fundingSourceRefs.add(fundingSource.getRef());

        FinancialSystemRef financialSystemRef = fundingNode.fundingSourceRefs.get(0).financialSystemRef;

        // Reset the commodity code refs
        updateCategories(fundingNodeMigrationWrapper.fundingNode.categories, financialSystemRef.getId());

        return financeDataMigrationDao.insert(fundingNode);
    }

    public FundingNodeChild convertFundingNodeChild(FundingNodeChildMigrationWrapper wrapper) {
        FundingNode parent = wrapper.parent;
        FundingNodeChild expenseCenter = wrapper.child;

        // Child comes in with an empty funding source except for the owning org. Replace with the parent value.
        expenseCenter.fundingSourceRef = parent.fundingSourceRefs.get(0);

        // Reset the commodity code refs
        updateCategories(expenseCenter.categories, expenseCenter.fundingSourceRef.financialSystemRef.getId());

        //return financeDataMigrationDao.update(parent);
        financeDataMigrationDao.addFundingNodeChild(parent._id, expenseCenter);
        return expenseCenter;
    }

    public FundingSource convertFundingSource(FundingSourceMigrationWrapper fundingSourceMigrationWrapper) {
        FundingSource fundingSource = fundingSourceMigrationWrapper.fundingSource;
        FundingNodeConfig fundingNodeConfig = fundingNodeManager.getFundingNodeConfigByType(fundingSource.getRef());
        fundingSource.isRollover = fundingNodeConfig.rolloverDefaultValue;
        return financeSourceDataMigrationDao.insert(fundingSource);
    }

    private void updateCategories(List<FundingCategory> categories, String financialSystemId) {
        if (categories == null || categories.isEmpty()) {
            return;
        }
        for (FundingCategory category : categories) {
            CommodityCodeRef commodityCodeRef = getCommodityCodesBySystemAndCode(
                    financialSystemId, category.commodityCodeRef, "Facility Management");
            if (commodityCodeRef == null) {
                throw new ApplicationException(String.format("Unable to identify matching Commodity Code entry for code %s with name %s: ",
                        category.commodityCodeRef.code, category.commodityCodeRef.name));
            }

            category.commodityCodeRef = commodityCodeRef;
        }
    }

    public CommodityCodeRef getCommodityCodesBySystemAndCode(String financialSystemId, CommodityCodeRef commodityCodeRef,
                                                             String commodityUsageType) {
        CommodityCodeRef codeRef = null;
        String code = overrideCommodityCode(commodityCodeRef.code, commodityCodeRef.name, financialSystemId);
        List<CommodityCode> commodityCodes = commodityCodeDao.getCommodityCodes(
            financialSystemId, code, commodityUsageType
        );
        if (CollectionUtils.isNotEmpty(commodityCodes)) {
            if (commodityCodes.size() > 1) {
                if (commodityCodeRef.name != null && commodityCodeRef.name.length() >= 4) {
                    String legacyName = commodityCodeRef.name.trim().toLowerCase();
                    for (CommodityCode commodityCode : commodityCodes) {
                        if (commodityCode.name != null) {
                            if (commodityCode.name.toLowerCase().startsWith(legacyName.substring(0, 4))) {
                                codeRef = commodityCode.getRef();
                                break;
                            }
                        }
                    }
                } else {
                    codeRef = commodityCodes.get(0).getRef();
                }
            } else {
                codeRef = commodityCodes.get(0).getRef();
            }
        }
        if (codeRef == null) {
            throw new ApplicationException(String.format("Commodity code not found for finsys-%s, code-%s, name%s",
                    financialSystemId, commodityCodeRef.code, commodityCodeRef.name));
        }

        return codeRef;
    }

    String overrideCommodityCode(String code, String name, String financialSystemId) {
        String overrideVal = code;
        if (NERP_FINANCIAL_SYSTEM_ID.equals(financialSystemId)) {
            if (code.equalsIgnoreCase("n/a")) {
                switch (name) {
                    case "LABOR, CIVILIAN (IN-HOUSE)":
                        overrideVal = "Z2HA";
                        break;
                    case "LABOR, MILITARY":
                        overrideVal = "Z2HB";
                        break;
                    case "RENT FOR UTILITIES & COMM":
                        overrideVal = "S119";
                        break;
                    default: break;
                }
            }
            switch (code) {
                case "250":
                    overrideVal = "Z2HA";
                    break;
                case "252":
                    overrideVal = "Z2HA";
                    break;
                default: break;
            }
        }
        return overrideVal;
    }

    public FundingNode getFundingNodeByMigrationKey(String migrationKey) {
        return financeDataMigrationDao.getFundingNodeByMigrationKey(migrationKey);
    }

    public FundingNodeRef getExpenseCenterByMigrationId(String migrationKey) {
        FundingNode node = financeDataMigrationDao.getFundingNodeByChildMigrationKey(migrationKey);
        if (node == null) {
            throw new ApplicationException("Funding node child not found with migration key " + migrationKey);
        }
        return getChildNodeByKey(migrationKey, node);
    }

    public FundingNodeRef getChildNodeByKey(String migrationKey, FundingNode parentNode) {
        FundingNodeChild retval = null;
        for (FundingNodeChild child : parentNode.children) {
            if (child.migrationKey.equalsIgnoreCase(migrationKey)) {
                retval = child;
                break;
            }
        }

        // Implemented to address Fortify scan; Cannot be null at this point
        FundingNodeRef retValRef = null;
        if (retval == null) {
            throw new ApplicationException("Funding node child not found with migration key " + migrationKey);
        } else {
            retValRef = retval.getRef();
        }

        return retValRef;
    }

}
