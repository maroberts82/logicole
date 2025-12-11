package logicole.servers.finance.business.utils;

import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceFieldName;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.finance.business.datagenerator.IFundingNodeDataGenerator;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class FundingNodeUtils {

    @Inject
    CdiUtil cdiUtil;
    @Inject
    private FinanceCommonUtil financeCommonUtil;

    private static final String AMPERSAND = "&";

    public enum EFundingNodeNameField {
        FINANCIALSYSTEM,
        FISCALYEAR,
        FUNDINGSUBTYPE,
        ORGID,
        ORGNAME,
        PROJECTIDENTIFIER,
        WBSDESCRIPTION,
        MAC,
        FUNDCODE,
        UID,
        AAID,
    }

    public void applyBalanceChanges(Balances persistedBalances, Balances diffBalances) {
        persistedBalances.commitments = persistedBalances.commitments.add(diffBalances.commitments);
        persistedBalances.obligations = persistedBalances.obligations.add(diffBalances.obligations);
        persistedBalances.nSales = persistedBalances.nSales.add(diffBalances.nSales);
        persistedBalances.expenses = persistedBalances.expenses.add(diffBalances.expenses);
        persistedBalances.credits = persistedBalances.credits.add(diffBalances.credits);
        persistedBalances.nonContractCommitments = persistedBalances.nonContractCommitments.add(diffBalances.nonContractCommitments);
        persistedBalances.rSales = persistedBalances.rSales.add(diffBalances.rSales);
        persistedBalances.surcharges = persistedBalances.surcharges.add(diffBalances.surcharges);
    }

    public List<FundingCategory> applyCommodityBalanceChanges(List<FundingCategory> persistedCategories,
                                                       List<FundingCategory> differenceCategories) {
        List<FundingCategory> persistedCats = new ArrayList<>();
        if (persistedCategories != null && differenceCategories != null) {
            for (FundingCategory differenceCategory : differenceCategories) {
                persistedCats = applyCommodityBalanceChanges(persistedCategories,
                        differenceCategory.balances,
                        differenceCategory.commodityCodeRef);
            }
        }
        return persistedCats;
    }

    public List<FundingCategory> applyCommodityBalanceChanges(List<FundingCategory> categories,
                                                              Balances balances,
                                                              CommodityCodeRef commodityCodeRef) {
        List<FundingCategory> persistedCats = new ArrayList<>();
        FundingCategory found = null;
        if (commodityCodeRef == null || commodityCodeRef.id == null) {
            throw new ApplicationException("The commodity data is invalid for the item.");
        }
        if (categories == null) {
            persistedCats.add(new FundingCategory(commodityCodeRef, balances));
        } else {
            for (FundingCategory cat : categories) {
                if (cat.commodityCodeRef.id != null) {
                    if (cat.commodityCodeRef.id.equals(commodityCodeRef.id)) {
                        found = cat;
                    } else {
                        persistedCats.add(cat);
                    }
                }
            }
            if (found == null) {
                persistedCats.add(new FundingCategory(commodityCodeRef, balances));
            } else {
                applyBalanceChanges(found.balances, balances);
                persistedCats.add(found);
                found.isUtilized = true;
            }
        }
        return persistedCats;
    }

    public String getParentName(FundingNodeConfigChild childConfig, FundingSource fundingSource) {
        String name;
        if (StringUtils.isNotBlank(childConfig.defaultNameFormat)) {
            name = getFundingChildName(fundingSource.owningOrg, fundingSource, childConfig);
        } else if (!StringUtil.isBlankOrNull(fundingSource.sloa.projectIdentifier)) {
            name = fundingSource.sloa.projectIdentifier;
        } else {
            String id = (new ObjectId()).toHexString();
            name =
                    StringUtils.join(
                            Arrays.asList(
                                    fundingSource.startFiscalYear,
                                    fundingSource.sloa.mainAccountCode,
                                    fundingSource.sloa.fundCode,
                                    id.substring(id.length() - 4)
                            ), " - ");
        }
        return name;
    }

    public String getParentDesciption(FundingNodeConfigChild childConfig, FundingSource fundingSource) {
        String description;
        if (StringUtils.isNotBlank(childConfig.defaultDescriptionFormat)) {
            description = getFundingChildDescription(fundingSource.owningOrg, fundingSource, childConfig);
        } else if (!StringUtil.isBlankOrNull(fundingSource.sloa.projectIdentifier)) {
            description = fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.PROJECT_DESCRIPTION);
        } else {
            description = fundingSource.sloa.projectIdentifier;
        }
        return description;
    }

    public String getChildName(FundingNodeChild childNode, FundingSource fundingSource, String nameIn, FundingNodeConfigChild grandChildConfig) {
        String name;

        if (grandChildConfig.autoGenerateName) {
            if (grandChildConfig.nameGenerator == null) {
                if (StringUtils.isNotBlank(grandChildConfig.defaultNameFormat)) {
                    name = getFundingChildName(childNode.authorizedOrgs.get(0).nodeRef, fundingSource, grandChildConfig);
                } else {
                    StringBuilder builder = new StringBuilder();
                    if (StringUtils.isNotBlank(grandChildConfig.defaultNamePrefix)) {
                        builder.append(grandChildConfig.defaultNamePrefix + " - ");
                    }
                    builder.append(fundingSource.sloa.mainAccountCode);
                    builder.append(" - " + fundingSource.sloa.fundCode);
                    int len = fundingSource.getId().length();
                    if (len > 2) {
                        builder.append(" - " + fundingSource.getId().substring(len - 3));
                    }
                    name = builder.toString();
                }
            } else {
                IFundingNodeDataGenerator dataGenerator = cdiUtil.getNamedClass(grandChildConfig.nameGenerator, IFundingNodeDataGenerator.class);
                name = dataGenerator.generateChildName(childNode);
            }
        } else {
            name = nameIn;
        }
        return name;
    }

    public String getFundingChildDescription(OrganizationRef orgRef, FundingSource fundingSource, FundingNodeConfigChild configChild) {
        String description = null;
        if (configChild != null && configChild.defaultDescriptionFormat != null) {
            description = getValue(configChild.defaultDescriptionFormat, fundingSource, orgRef);
        }

        return description;
    }

    private String getValue(String format, FundingSource fundingSource, OrganizationRef orgRef) {
        StringBuilder value = new StringBuilder();
        if (format.contains(AMPERSAND)) {
            String[] nameFields = StringUtils.split(format);
            for (String nameField : nameFields) {
                if (nameField.startsWith(AMPERSAND)) {
                    // Enum usage to ensure valid types exist in the config collection
                    EFundingNodeNameField field = EFundingNodeNameField.valueOf(nameField.substring(1));
                    switch (field) {
                        case FINANCIALSYSTEM:
                            value.append(fundingSource.financialSystemRef.name).append(" ");
                            break;
                        case FISCALYEAR:
                            value.append(financeCommonUtil.getCurrentFiscalYear()).append(" ");
                            break;
                        case FUNDINGSUBTYPE:
                            value.append(fundingSource.subType).append(" ");
                            break;
                        case ORGID:
                            value.append(orgRef.nodeIdentifier).append(" ");
                            break;
                        case ORGNAME:
                            value.append(orgRef.name).append(" ");
                            break;
                        case PROJECTIDENTIFIER:
                            value.append(fundingSource.sloa.projectIdentifier).append(" ");
                            break;
                        case WBSDESCRIPTION:
                            value.append(fundingSource.getFinancialSystemFieldValue(EFundingSourceFieldName.PROJECT_DESCRIPTION)).append(" ");
                            break;
                        case MAC:
                            value.append(fundingSource.sloa.mainAccountCode).append(" ");
                            break;
                        case FUNDCODE:
                            value.append(fundingSource.sloa.fundCode).append(" ");
                            break;
                        case UID:
                            value.append(generateUID(fundingSource)).append(" ");
                            break;
                        case AAID:
                            value.append(fundingSource.sloa.agencyAccountingId).append(" ");
                            break;


                        default:
                            // TODO add something here
                    }
                }
                else {
                    value.append(nameField).append(" ");
                }
            }
        }
        else {
            // If no variables (&) just copy the text directly
            value.append(format);
        }

        return value.toString().trim();
    }

    private String generateUID(FundingSource fundingSource) {
        String id = fundingSource.getId();
        return id.substring(id.length() - 4);
    }

    public String getFundingChildName(OrganizationRef orgRef, FundingSource fundingSource, FundingNodeConfigChild configChild) {
        String name = null;
        if (configChild != null) {
            name = getValue(configChild.defaultNameFormat, fundingSource, orgRef);
        }

        return name;
    }
}
