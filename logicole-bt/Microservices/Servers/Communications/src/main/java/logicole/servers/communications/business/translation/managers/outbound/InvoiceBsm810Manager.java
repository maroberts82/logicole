package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.InvoiceBsm810TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class InvoiceBsm810Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;

    public LowLevelOutboundTranslationResponse translateBsm810(String dataElementSeparator,
                                                               String componentElementSeparator,
                                                               String segmentTerminator,
                                                               InvoiceBsm810TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_810,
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
            ediEnvelopeManager.fillGsSegment(doc, "IN", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_810);

            fillBigSegment(doc, translationInfo, errorUtility);
            fillPerSegment(doc, translationInfo, errorUtility);
            fillN1SegmentOrgId(doc, translationInfo, errorUtility);
            fillN1SegmentPurchaseCardVendor(doc, translationInfo, errorUtility);
            fillDtmSegment(doc, errorUtility);
            fillFa1Segment(doc, translationInfo, errorUtility);
            fillIT1Segment(doc, translationInfo, errorUtility);
            fillTdsSegment(doc, translationInfo);
            fillCTTSegment(doc);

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

    private void fillBigSegment(X12Document doc,
                                InvoiceBsm810TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record100.serialNumber)
            && !StringUtil.isBlankOrNull(translationInfo.record125.transactionPurposeCode)) {
            X12Segment bigSegment = x12DocumentManager.createSegment(EdiConstants.BIG_SEGMENT);
            bigSegment.setElementValue(1, x12DateProcessor.getEightDigitX12DateValue());
            bigSegment.setElementValue(2, translationInfo.record100.serialNumber);
            bigSegment.setElementValue(3, "");
            bigSegment.setElementValue(4, "");
            bigSegment.setElementValue(5, "");
            bigSegment.setElementValue(6, "");
            bigSegment.setElementValue(7, "N4");
            bigSegment.setElementValue(8, translationInfo.record125.transactionPurposeCode);
            bigSegment.setElementValue(9, "F");

            bigSegment.removeTrailingEmptyDataElements();
            doc.addSegment(bigSegment);
            ediValidationManager.validateBigSegment(bigSegment, errorUtility);
        }
    }

    private void fillPerSegment(X12Document doc,
                                InvoiceBsm810TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment perSegment = x12DocumentManager.createSegment(EdiConstants.PER_SEGMENT);
        String per01 = "";
        String per02 = "";
        String per03 = "";
        String per04 = "";

        if (!StringUtil.isBlankOrNull(translationInfo.record125.aoName)) {
            per01 = "IC";
            per02 = translationInfo.record125.aoName;
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.aoPhone)) {
            per03 = "TE";
            per04 = translationInfo.record125.aoPhone;
        }

        perSegment.setElementValue(1, per01);
        perSegment.setElementValue(2, per02);
        perSegment.setElementValue(3, per03);
        perSegment.setElementValue(4, per04);

        perSegment.removeTrailingEmptyDataElements();
        doc.addSegment(perSegment);
        ediValidationManager.validatePerSegment(perSegment, errorUtility);
    }

    private void fillN1SegmentOrgId(X12Document doc,
                                    InvoiceBsm810TranslationInfo translationInfo,
                                    TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.organizationId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "II");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, translationInfo.record125.organizationId);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "FR");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillN1SegmentPurchaseCardVendor(X12Document doc,
                                                 InvoiceBsm810TranslationInfo translationInfo,
                                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.purchaseCardVendor)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "PB");
            n1Segment.setElementValue(2, translationInfo.record125.purchaseCardVendor);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc, TranslationErrorUtility errorUtility) {
        X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
        dtmSegment.setElementValue(1, "097");
        dtmSegment.setElementValue(2, x12DateProcessor.getEightDigitX12DateValue());

        dtmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(dtmSegment);
        ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
    }

    private void fillFa1Segment(X12Document doc,
                                InvoiceBsm810TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.purchaseCardNumber)
            || !StringUtil.isBlankOrNull(translationInfo.record125.billingOfficeAccountingNumber)) {
            X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
            fa1Segment.setElementValue(1, "DL");

            fa1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa1Segment);
            ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);

            fillFa2Segment(doc, translationInfo, errorUtility);
        }
    }

    private void fillFa2Segment(X12Document doc,
                                InvoiceBsm810TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(translationInfo.record125.purchaseCardNumber)) {
            X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
            fa2Segment.setElementValue(1, "BL");
            fa2Segment.setElementValue(2, translationInfo.record125.purchaseCardNumber);

            fa2Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa2Segment);
            ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(translationInfo.record125.billingOfficeAccountingNumber)) {
            X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
            fa2Segment.setElementValue(1, "18");
            fa2Segment.setElementValue(2, translationInfo.record125.billingOfficeAccountingNumber);

            fa2Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa2Segment);
            ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
        }
    }

    private void fillIT1Segment(X12Document doc,
                                InvoiceBsm810TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        int it1Counter = 0;
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            X12Segment it1Segment = x12DocumentManager.createSegment(EdiConstants.IT1_SEGMENT);
            Record225 lineItem = translationInfo.lineItems.get(i);
            it1Segment.setElementValue(1, Integer.toString(++it1Counter));
            it1Segment.setElementValue(2, "1");
            it1Segment.setElementValue(3, "UL");
            it1Segment.setElementValue(4, lineItem.totalAmount);
            it1Segment.setElementValue(5, "ST");

            it1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(it1Segment);

            fillRefSegments(doc, lineItem, errorUtility);
        }
    }

    private void fillRefSegments(X12Document doc,
                                Record225 lineItem,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.purchaseCardExpenseCenter)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "88");
            refSegment.setElementValue(2, lineItem.purchaseCardExpenseCenter);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.sourceOfSupplyCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "AS");
            refSegment.setElementValue(2, lineItem.sourceOfSupplyCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.callNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "CR");
            refSegment.setElementValue(2, lineItem.callNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.fundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "FU");
            refSegment.setElementValue(2, lineItem.fundCode);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.vendorReferenceNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "IK");
            refSegment.setElementValue(2, lineItem.vendorReferenceNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.purchaseCardCallNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "RE");
            refSegment.setElementValue(2, lineItem.purchaseCardCallNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(lineItem.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "TN");
            refSegment.setElementValue(2, lineItem.documentNumber);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillTdsSegment(X12Document doc, InvoiceBsm810TranslationInfo translationInfo) {
        X12Segment tdsSegment = x12DocumentManager.createSegment(EdiConstants.TDS_SEGMENT);
        String tds01 = translationInfo.record235.totalAmount.replace(".", "");

        tdsSegment.setElementValue(1, tds01);

        tdsSegment.removeTrailingEmptyDataElements();
        doc.addSegment(tdsSegment);
    }

    private void fillCTTSegment(X12Document doc) {
        String numLinSegments = Integer.toString(doc.findSegmentsBySegmentId(EdiConstants.IT1_SEGMENT).size());
        X12Segment cttSegment = x12DocumentManager.createSegment(EdiConstants.CTT_SEGMENT);
        cttSegment.setElementValue(1, numLinSegments);

        cttSegment.removeTrailingEmptyDataElements();
        doc.addSegment(cttSegment);
    }
}
