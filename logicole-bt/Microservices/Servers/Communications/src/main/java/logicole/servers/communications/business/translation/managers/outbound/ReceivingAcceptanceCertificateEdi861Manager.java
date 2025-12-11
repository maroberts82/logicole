package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateEdi861TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class ReceivingAcceptanceCertificateEdi861Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private JSONUtil jsonUtil;


    public LowLevelOutboundTranslationResponse translateEdi861(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_861,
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
            ediEnvelopeManager.fillGsSegment(doc, "RC", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_861);

            fillBraSegment(doc, errorUtility);
            fillRefSegments(doc, translationInfo, errorUtility);
            fillDtmSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo.record110, errorUtility);
            fillRcdSegment(doc, translationInfo, errorUtility);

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

    private void fillBraSegment(X12Document doc,
                                TranslationErrorUtility errorUtility) {
        X12Segment braSegment = x12DocumentManager.createSegment(EdiConstants.BRA_SEGMENT);
        braSegment.setElementValue(1, "Z");
        braSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());
        braSegment.setElementValue(3, "00");
        braSegment.setElementValue(4, "8");
        braSegment.setElementValue(5, x12DateProcessor.getFourDigitX12TimeFormat());

        braSegment.removeTrailingEmptyDataElements();
        doc.addSegment(braSegment);
        ediValidationManager.validateBraSegment(braSegment, errorUtility);
    }

    private void fillRefSegments(X12Document doc,
                                 ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.fundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "FU");
            refSegment.setElementValue(2, translationInfo.record110.fundCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record110.blockNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "SJ");
            refSegment.setElementValue(2, translationInfo.record110.blockNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record110.routingIdentifierCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VE");
            refSegment.setElementValue(2, translationInfo.record110.routingIdentifierCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document document, Record110 record110, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record110.supplementalAddress)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record110.supplementalAddress);

            n1Segment.removeTrailingEmptyDataElements();
            document.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc,
                                ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record110.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "050");
            dtmSegment.setElementValue(2, translationInfo.record110.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillRcdSegment(X12Document doc,
                                ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i);

            if (!StringUtil.isBlankOrNull(record200.receivedQuantity)
                && !StringUtil.isBlankOrNull(record200.unitOfPurchaseCode)) {
                X12Segment rcdSegment = x12DocumentManager.createSegment(EdiConstants.RCD_SEGMENT);
                rcdSegment.setElementValue(1, Integer.toString(i + 1));
                rcdSegment.setElementValue(2, record200.receivedQuantity);
                rcdSegment.setElementValue(3, rcdSegment.constructElementAsComponent(
                    record200.unitOfPurchaseCode, doc.getComponentElementSeparator(), ""));

                rcdSegment.removeTrailingEmptyDataElements();
                doc.addSegment(rcdSegment);
                ediValidationManager.validateRcdSegment(rcdSegment, errorUtility);
            }

            fillDtmSegments(doc, record200, errorUtility);
            fillSlnSegment(doc, record200, (i + 1));
            fillN1Segment(doc, record200, errorUtility);
            fillRefSegments1(doc, record200, errorUtility);
            fillRefSegments2(doc, record200, errorUtility);
            fillRefSegments3(doc, record200, errorUtility);
        }
    }

    private void fillDtmSegments(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.transactionDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "050");
            dtmSegment.setElementValue(2, record200.transactionDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.fiscalYearObligation)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "201");
            dtmSegment.setElementValue(2, record200.fiscalYearObligation);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillSlnSegment(X12Document doc,
                                Record200 record200,
                                int slnCount) {
        if (!StringUtil.isBlankOrNull(record200.debitCreditIndicator)) {
            String sln03 =
                StringUtil.safeEquals(record200.debitCreditIndicator, "C") ? "A" : record200.debitCreditIndicator;
            String sln04 = record200.dueInQuantity;
            String sln05 = "";
            String sln06 = record200.totalPrice;

            if (!StringUtil.isBlankOrNull(record200.dueInQuantity) && !StringUtil.isBlankOrNull(record200.unitOfPurchaseCode)) {
                sln05 = record200.unitOfPurchaseCode;
            }

            X12Segment slnSegment = x12DocumentManager.createSegment(EdiConstants.SLN_SEGMENT);
            slnSegment.setElementValue(1, Integer.toString(slnCount));
            slnSegment.setElementValue(2, "");
            slnSegment.setElementValue(3, sln03);
            slnSegment.setElementValue(4, sln04);
            slnSegment.setElementValue(5, slnSegment.constructElementAsComponent(sln05, doc.getComponentElementSeparator(), ""));
            slnSegment.setElementValue(6, sln06);

            slnSegment.removeTrailingEmptyDataElements();
            doc.addSegment(slnSegment);
        }
    }

    private void fillN1Segment(X12Document document, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.organizationId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "1Q");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record200.organizationId);

            n1Segment.removeTrailingEmptyDataElements();
            document.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillRefSegments1(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.typeItemId) || !StringUtil.isBlankOrNull(record200.longItemDescription)) {
            String itemId =
                (!StringUtil.isBlankOrNull(record200.typeItemId)
                    && record200.typeItemId.length() >= 30)
                    ? record200.typeItemId.substring(0, 30) : record200.typeItemId;
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "IX");
            refSegment.setElementValue(2, itemId);
            refSegment.setElementValue(3, record200.longItemDescription);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.transactionCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "DD");
            refSegment.setElementValue(2, record200.transactionCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.sourceOfSupplyTypeCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VE");
            refSegment.setElementValue(2, record200.sourceOfSupplyTypeCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.materialCatalogCode)) {
            String matCatCode = record200.materialCatalogCode.substring(0, 2);
            if (!StringUtil.isBlankOrNull(record200.materialManagementServiceFundCode)) {
                String ref02 = matCatCode + record200.materialManagementServiceFundCode;
                X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
                refSegment.setElementValue(1, "9X");
                refSegment.setElementValue(2, ref02);

                addAndValidateRefSegment(doc, refSegment, errorUtility);
            } else {
                String ref02 = StringUtils.leftPad(matCatCode, 3, " ");
                X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
                refSegment.setElementValue(1, "9X");
                refSegment.setElementValue(2, ref02);

                addAndValidateRefSegment(doc, refSegment, errorUtility);
            }
        } else {
            if (!StringUtil.isBlankOrNull(record200.materialManagementServiceFundCode)) {
                String ref02 = StringUtils.leftPad(record200.materialManagementServiceFundCode, 3, " ");
                X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
                refSegment.setElementValue(1, "9X");
                refSegment.setElementValue(2, ref02);

                addAndValidateRefSegment(doc, refSegment, errorUtility);
            }
        }

        if (!StringUtil.isBlankOrNull(record200.opCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "I1");
            refSegment.setElementValue(2, record200.opCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

    }

    private void fillRefSegments2(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.suffixCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "W8");
            refSegment.setElementValue(2, record200.suffixCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.documentType)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ZA");
            refSegment.setElementValue(2, record200.documentType);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.elementOfResourceCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "91");
            refSegment.setElementValue(2, record200.elementOfResourceCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "RQ");
            refSegment.setElementValue(2, record200.documentNumber);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.contractNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String contractNumber = record200.contractNumber.length() >= 13
                ? record200.contractNumber.substring(0, 13) : record200.contractNumber;
            refSegment.setElementValue(1, "CT");
            refSegment.setElementValue(2, contractNumber);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.longCallNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "DO");
            refSegment.setElementValue(2, record200.longCallNumber);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.accountingRequirementsCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AT");
            refSegment.setElementValue(2, record200.accountingRequirementsCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.piinAcrn)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AX");
            refSegment.setElementValue(2, record200.piinAcrn);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.financialCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String financialCode = record200.financialCode.substring(0, 2);
            refSegment.setElementValue(1, "1Z");
            refSegment.setElementValue(2, financialCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.expenseCenter)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "88");
            refSegment.setElementValue(2, record200.expenseCenter);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }
    }

    private void fillRefSegments3(X12Document doc, Record200 record200, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record200.customerReversalIndicator)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            String ref02 = "";

            if (StringUtil.safeEquals(record200.customerReversalIndicator, "N")) {
                ref02 = "D";
            }

            if (StringUtil.safeEquals(record200.customerReversalIndicator, "R")) {
                ref02 = "C";
            }

            refSegment.setElementValue(1, "AM");
            refSegment.setElementValue(2, ref02);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.stratTypeCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "EH");
            refSegment.setElementValue(2, record200.stratTypeCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.wrmCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "M1");
            refSegment.setElementValue(2, record200.wrmCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.sourceOfSupplyCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "VR");
            refSegment.setElementValue(2, record200.sourceOfSupplyCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.refundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "8V");
            refSegment.setElementValue(2, record200.refundCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.adviceCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ACC");
            refSegment.setElementValue(2, record200.adviceCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.commodityClassName)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ACD");
            refSegment.setElementValue(2, record200.commodityClassName);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.premiumTransportationCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "ET");
            refSegment.setElementValue(2, record200.premiumTransportationCode);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.purchaseOrderNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "PO");
            refSegment.setElementValue(2, record200.purchaseOrderNumber);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.expenseCenter)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "88");
            refSegment.setElementValue(2, record200.expenseCenter);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record200.fastdataSosRic)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "0L");
            refSegment.setElementValue(2, record200.fastdataSosRic);

            addAndValidateRefSegment(doc, refSegment, errorUtility);
        }
    }

    private void addAndValidateRefSegment(X12Document doc, X12Segment refSegment, TranslationErrorUtility errorUtility) {
        refSegment.removeTrailingEmptyDataElements();
        doc.addSegment(refSegment);
        ediValidationManager.validateRefSegment(refSegment, errorUtility);
    }
}
