package logicole.servers.communications.business;

import logicole.common.datamodels.communications.finance.FinanceObject;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.servers.communications.business.translation.datamodel.*;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Objects;

@ApplicationScoped
public class FinanceObjectManager extends BaseManager {
    @Inject
    private X12DateProcessor x12DateProcessor;

    public FinancialInformationReporting821TranslationInfo convertTo821TranslationInfo(FinanceObject financeObject) {
        FinancialInformationReporting821TranslationInfo obligation821Info = new FinancialInformationReporting821TranslationInfo();

        String tradingPartnerPrefix = setTradingParnerPrefix(financeObject);
        obligation821Info.isSap = financeObject.isSap;

        obligation821Info.record100 = getRecord100(financeObject, tradingPartnerPrefix);
        obligation821Info.record112 = getRecord112(financeObject);

        obligation821Info.record110 = new Record110();

        obligation821Info.record110.transactionDate =
                x12DateProcessor.getEightDigitX12DateValue(financeObject.transactionDate);
        obligation821Info.record110.currentFiscalYear =
                x12DateProcessor.getEightDigitX12DateValue(financeObject.currentFiscalYear);
        obligation821Info.record110.supplementalAddress = financeObject.supplementalAddress;
        obligation821Info.record110.blockNumber = financeObject.blockNumber;
        obligation821Info.record110.recordCount = StringUtil.safeLeftPad(financeObject.recordCount, 6, "0");

        obligation821Info.lineItems = new ArrayList<>();

        financeObject.financeObjectLineItems.forEach(lineItem -> {
            FinancialInformationReporting821LineItem fi812li = new FinancialInformationReporting821LineItem();

            fi812li.record200 = new Record200();
            fi812li.record200.totalPrice = lineItem.totalPrice.toString();
            fi812li.record200.customerReversalIndicator = lineItem.customerReversalIndicator;
            fi812li.record200.transactionDate = x12DateProcessor.getEightDigitX12DateValue(lineItem.transactionDate);
            fi812li.record200.vendorItemNumber = lineItem.vendorItemNumber;
            fi812li.record200.longItemDescription = lineItem.longItemDescription;
            fi812li.record200.documentNumber = lineItem.documentNumber;
            fi812li.record200.organizationId = lineItem.organizationId;
            fi812li.record200.contractNumber = lineItem.contractNumber;
            fi812li.record200.longCallNumber = lineItem.longCallNumber;
            fi812li.record200.sourceOfSupplyTypeCode = lineItem.sourceOfSupplyTypeCode;
            fi812li.record200.transactionCode = lineItem.transactionCode;
            fi812li.record200.elementOfResourceCode = lineItem.elementOfResourceCode;
            fi812li.record200.expenseCenter = lineItem.expenseCenter;
            fi812li.record200.accountingRequirementsCode = lineItem.accountingRequirementsCode;
            fi812li.record200.financialCode = lineItem.financialCode;
            fi812li.record200.wrmCode = lineItem.wrmCode;
            fi812li.record200.sourceOfSupplyCode = lineItem.sourceOfSupplyCode;
            fi812li.record200.refundCode = lineItem.refundCode;
            fi812li.record200.suffixCode = lineItem.suffixCode;
            fi812li.record200.stratTypeCode = lineItem.stratTypeCode;
            fi812li.record200.projectCenter = lineItem.projectCenter;
            fi812li.record200.adviceCode = lineItem.adviceCode;
            fi812li.record200.commodityClassName = lineItem.commodityClassName;
            fi812li.record200.premiumTransportationCode = lineItem.premiumTransportationCode;
            fi812li.record200.purchaseOrderNumber = lineItem.purchaseOrderNumber;
            fi812li.record200.amFundField = lineItem.amFundField;
            fi812li.record200.oldUnitPrice = lineItem.oldUnitPrice.toString();
            fi812li.record200.dueInQuantity = Integer.toString(lineItem.dueInQuantity);
            fi812li.record200.unitOfPurchaseCode = lineItem.unitOfPurchaseCode;

            obligation821Info.lineItems.add(fi812li);
        });

        return obligation821Info;
    }

    public String setTradingParnerPrefix(FinanceObject financeObject) {
        String tradingPartnerPrefix;

        if (Boolean.TRUE.equals(financeObject.isBsm)) {
            tradingPartnerPrefix = "BSM";
        } else {
            tradingPartnerPrefix = "";
        }

        return tradingPartnerPrefix;
    }

    public Record100 getRecord100(FinanceObject financeObject, String tradingPartnerPrefix) {
        Record100 record100 = new Record100();
        if (StringUtil.safeEqualsIgnoreCase(financeObject.systemId, "SMAS")) {
            financeObject.systemId = "DFS";
        }

        if (StringUtil.safeEqualsIgnoreCase(financeObject.docType, "OBG")) {
            financeObject.docType = "821";
        }

        record100.tradingPartnerCode = tradingPartnerPrefix
                + setStringValue(financeObject.systemId)
                + setStringValue(financeObject.docType);
        record100.militaryServiceId = setStringValue(financeObject.milServiceId);

        return record100;
    }

    public Record112 getRecord112(FinanceObject financeObject) {
        Record112 record112 = new Record112();
        record112.dmlssTypeId = setStringValue(financeObject.senderTypeId);
        record112.dmlssId = setStringValue(financeObject.senderId);
        record112.partnerTypeId = setStringValue(financeObject.partnerTypeId);
        record112.partnerId = setStringValue(financeObject.partnerId);

        if (Objects.nonNull(financeObject.controlNumber)) {
            record112.controlNumber = setStringValue(financeObject.controlNumber.toString());
        }

        record112.testIndicator = setStringValue(financeObject.testIndicator);
        record112.dmlssAppId = setStringValue(financeObject.senderAppId);
        record112.partnerAppId = setStringValue(financeObject.partnerAppId);

        return record112;
    }

    public String setStringValue(String inputValue) {
        return (!StringUtil.isBlankOrNull(inputValue) ? inputValue : "").trim();
    }
}
