package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceEdi846FTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class InventoryInquiryAdviceEdi846FManager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateEdi846(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               InventoryInquiryAdviceEdi846FTranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_846,
            segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;

        try {
            rec100 = jsonUtil.serialize(translationInfo.record100);
        } catch (IOException e) {
            rec100 = null;
        }

        if (StringUtil.isEmptyOrNull(translationInfo.record100.tradingPartnerCode)) {
            errorUtility.addTranslationError("The trading partner code is missing",
                "Record 100",
                "Trading Partner Code",
                rec100);
        } else {
            ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
            ediEnvelopeManager.fillGsSegment(doc, "IB", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_846);

            fillBiaSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillRefSegment(doc, translationInfo, errorUtility);
            fillLinSegment(doc, translationInfo, errorUtility);

            ediEnvelopeManager.fillSESegment(doc);
            ediEnvelopeManager.fillGESegment(doc, translationInfo);
            ediEnvelopeManager.fillIEASegment(doc, translationInfo);
        }

        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());

        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void fillBiaSegment(X12Document doc,
                                InventoryInquiryAdviceEdi846FTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.transactionDate)) {
            X12Segment biaSegment = x12DocumentManager.createSegment(EdiConstants.BIA_SEGMENT);
            biaSegment.setElementValue(1, "00");
            biaSegment.setElementValue(2, "TJ");
            biaSegment.setElementValue(3, "Z");
            biaSegment.setElementValue(4, translationInfo.record110.transactionDate);

            biaSegment.removeTrailingEmptyDataElements();
            doc.addSegment(biaSegment);
            ediValidationManager.validateBiaSegment(biaSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document doc,
                               InventoryInquiryAdviceEdi846FTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.organizationId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "1Q");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record110.organizationId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillRefSegment(X12Document doc,
                                InventoryInquiryAdviceEdi846FTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.blockNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "SJ");
            refSegment.setElementValue(2, translationInfo.record110.blockNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillLinSegment(X12Document doc,
                                InventoryInquiryAdviceEdi846FTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        int linCount = 0;

        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i);

            if (!StringUtil.isBlankOrNull(record200.typeItemId)) {
                X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
                linSegment.setElementValue(1, Integer.toString(++linCount));
                linSegment.setElementValue(2, "FS");
                linSegment.setElementValue(3, record200.typeItemId);

                linSegment.removeTrailingEmptyDataElements();
                doc.addSegment(linSegment);
                ediValidationManager.validateLinSegment(linSegment, errorUtility);

                fillDtmSegment(doc, record200, errorUtility);
                fillCtpSegment(doc, record200, errorUtility);
                fillN1Segment(doc, record200, errorUtility);
                fillRefSegment1(doc, record200, errorUtility);
                fillRefSegment2(doc, record200, errorUtility);
            }
        }
    }

    private void fillDtmSegment(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "600");
            dtmSegment.setElementValue(2, record200.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillCtpSegment(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        String ctp03 = record200.totalPrice;        // should already be converted to edi currency by convertEdiCurrency method
        String ctp04 = record200.dueInQuantity;     // should already be converted to edi quantity by convertEdiQuantity method
        String ctp05 = record200.oldUnitOfSaleCode;

        X12Segment firstCtpSegment = x12DocumentManager.createSegment(EdiConstants.CTP_SEGMENT);
        firstCtpSegment.setElementValue(1, "GV");
        firstCtpSegment.setElementValue(2, "ACT");
        firstCtpSegment.setElementValue(3, ctp03);
        firstCtpSegment.setElementValue(4, ctp04);
        firstCtpSegment.setElementValue(5, record200.unitOfPurchaseCode);

        firstCtpSegment.removeTrailingEmptyDataElements();
        doc.addSegment(firstCtpSegment);
        ediValidationManager.validateCtpSegment(firstCtpSegment, errorUtility);

        X12Segment secondCtpSegment = x12DocumentManager.createSegment(EdiConstants.CTP_SEGMENT);
        ctp03 = record200.oldUnitPrice;
        ctp04 = record200.oldQuantity;

        if (StringUtil.isBlankOrNull(ctp05)) {
            ctp05 = "ZZ";
        }

        secondCtpSegment.setElementValue(1, "GV");
        secondCtpSegment.setElementValue(2, "UCP");
        secondCtpSegment.setElementValue(3, ctp03);
        secondCtpSegment.setElementValue(4, ctp04);
        secondCtpSegment.setElementValue(5, ctp05);

        secondCtpSegment.removeTrailingEmptyDataElements();
        doc.addSegment(secondCtpSegment);
        ediValidationManager.validateCtpSegment(secondCtpSegment, errorUtility);
    }

    private void fillN1Segment(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.supplementaryAddress)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record200.supplementaryAddress);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillRefSegment1(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.transactionCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "DD");
            refSegment.setElementValue(2, record200.transactionCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.sourceOfSupplyTypeCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VE");
            refSegment.setElementValue(2, record200.sourceOfSupplyTypeCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.materialCatalogCode)) {
            String ref02 = record200.materialCatalogCode;
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);

            ref02 = ref02.length() >= 2 ? ref02.substring(0, 2) : ref02;
            refSegment.setElementValue(1, "9X");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.suffixCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "WB");
            refSegment.setElementValue(2, record200.suffixCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.adviceCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ACC");
            refSegment.setElementValue(2, record200.adviceCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.elementOfResourceCode)
            && !StringUtil.isBlankOrNull(record200.oldElementOfResource)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.elementOfResourceCode + record200.oldElementOfResource;
            refSegment.setElementValue(1, "91");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.elementOfResourceCode)
            && StringUtil.isBlankOrNull(record200.oldElementOfResource)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "91");
            refSegment.setElementValue(2, record200.elementOfResourceCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "RQ");
            refSegment.setElementValue(2, record200.documentNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.accountingRequirementsCode)
            && !StringUtil.isBlankOrNull(record200.oldAccountingRequirementsCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.accountingRequirementsCode + record200.oldAccountingRequirementsCode;
            refSegment.setElementValue(1, "AT");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillRefSegment2(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isBlankOrNull(record200.accountingRequirementsCode)
            && StringUtil.isBlankOrNull(record200.oldAccountingRequirementsCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AT");
            refSegment.setElementValue(2, record200.accountingRequirementsCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.expenseCenter)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "88");
            refSegment.setElementValue(2, record200.expenseCenter);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.customerReversalIndicator)
            && !StringUtil.isBlankOrNull(record200.debitCreditIndicator)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.customerReversalIndicator + record200.debitCreditIndicator;
            refSegment.setElementValue(1, "AM");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.stratTypeCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "EH");
            refSegment.setElementValue(2, record200.stratTypeCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.wrmCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "M1");
            refSegment.setElementValue(2, record200.wrmCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.equipmentId)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "6Y");
            refSegment.setElementValue(2, record200.equipmentId);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.refundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "8V");
            refSegment.setElementValue(2, record200.refundCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.financialCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "1Z");
            refSegment.setElementValue(2, record200.financialCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.materialManagementServiceFundCode)
            && !StringUtil.isBlankOrNull(record200.customerFundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = record200.materialManagementServiceFundCode + record200.customerFundCode;
            refSegment.setElementValue(1, "FU");
            refSegment.setElementValue(2, ref02);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.signalCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "I1");
            refSegment.setElementValue(2, record200.signalCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }
}
