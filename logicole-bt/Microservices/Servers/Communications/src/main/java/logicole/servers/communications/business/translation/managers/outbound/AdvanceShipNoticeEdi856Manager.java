package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.AdvanceShipNoticeEdi856TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.ModeOfShipmentManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AdvanceShipNoticeEdi856Manager extends BaseManager {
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
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private ModeOfShipmentManager modeOfShipmentManager;

    public LowLevelOutboundTranslationResponse translateEdi856AdvanceShipNotice(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        AdvanceShipNoticeEdi856TranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_856,
            segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;

        try {
            rec100 = jsonUtil.serialize(translationInfo.record100);
        } catch (IOException e) {
            rec100 = null;
        }

        if (StringUtil.isBlankOrNull(translationInfo.record100.tradingPartnerCode)) {
            errorUtility.addTranslationError("The trading partner code is missing",
                "Record 100",
                "Trading Partner Code",
                rec100);
        } else {
            ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
            ediEnvelopeManager.fillGsSegment(doc, "SH", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_856);

            fillBsnSegment(doc, translationInfo, errorUtility);
            int hlCount = fillHeaderHlSegment(doc, translationInfo, errorUtility);
            fillHlSegment(doc, translationInfo, hlCount, errorUtility);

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

    private void fillBsnSegment(X12Document doc,
                                AdvanceShipNoticeEdi856TranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String dic1To2 = translationInfo.record125.documentIdentifierCode.substring(0, 2);

        if (StringUtil.safeEquals(dic1To2, "AS")) {
            X12Segment bsnSegment = x12DocumentManager.createSegment(EdiConstants.BSN_SEGMENT);
            bsnSegment.setElementValue(1, translationInfo.record125.transactionPurposeCode);
            bsnSegment.setElementValue(2, "ZZ");
            bsnSegment.setElementValue(3, x12DateProcessor.getEightDigitX12DateValue());
            bsnSegment.setElementValue(4, x12DateProcessor.getFourDigitX12TimeFormat());
            bsnSegment.setElementValue(5, "");
            bsnSegment.setElementValue(6, dic1To2);

            bsnSegment.removeTrailingEmptyDataElements();
            doc.addSegment(bsnSegment);
            ediValidationManager.validateBsnSegment(bsnSegment, errorUtility);
        }
    }

    private int fillHeaderHlSegment(X12Document doc,
                                     AdvanceShipNoticeEdi856TranslationInfo translationInfo,
                                     TranslationErrorUtility errorUtility) {
        int hlCount = 0;
        if (!StringUtil.isBlankOrNull(translationInfo.record125.routingIdentifierCode)) {
            X12Segment hlSegment = x12DocumentManager.createSegment(EdiConstants.HL_SEGMENT);
            hlSegment.setElementValue(1, Integer.toString(++hlCount));
            hlSegment.setElementValue(2, "");
            hlSegment.setElementValue(3, "V");

            hlSegment.removeTrailingEmptyDataElements();
            doc.addSegment(hlSegment);
            ediValidationManager.validateHlSegment(hlSegment, errorUtility);

            fillHeaderHlN1Segment(doc, translationInfo, errorUtility);
        }

        return hlCount;
    }

    private void fillHeaderHlN1Segment(X12Document doc,
                                       AdvanceShipNoticeEdi856TranslationInfo translationInfo,
                                       TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, "Z4");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "M4");
        n1Segment.setElementValue(4, translationInfo.record125.routingIdentifierCode);
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, "FR");

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);
    }

    private void fillHlSegment(X12Document doc,
                               AdvanceShipNoticeEdi856TranslationInfo translationInfo,
                               int hlCount,
                               TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 record225 = translationInfo.lineItems.get(i).record225;
            Record235 record235 = translationInfo.lineItems.get(i).record235;

            X12Segment hlSegment = x12DocumentManager.createSegment(EdiConstants.HL_SEGMENT);
            hlSegment.setElementValue(1, Integer.toString(++hlCount));
            hlSegment.setElementValue(2, "1");
            hlSegment.setElementValue(3, "W");

            hlSegment.removeTrailingEmptyDataElements();
            doc.addSegment(hlSegment);
            ediValidationManager.validateHlSegment(hlSegment, errorUtility);

            fillLinSegment(doc, record225, errorUtility);
            fillSn1Segment(doc, record225);
            fillTd5Segment(doc, record235, errorUtility);
            fillRefSegments(doc, record225, record235, errorUtility);
            fillDtmSegment(doc, record225, errorUtility);
            fillN1Segment(doc, translationInfo.record125, record225, errorUtility);
            fillLmSegment(doc, record225, errorUtility);
        }
    }

    private void fillLinSegment(X12Document doc,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        String itemId = record225.itemIdentifierCode.length() >= 13
            ? record225.itemIdentifierCode.substring(0, 13)
            : record225.itemIdentifierCode;

        if (!StringUtil.isBlankOrNull(itemId)) {
            X12Segment linSegment = x12DocumentManager.createSegment(EdiConstants.LIN_SEGMENT);
            linSegment.setElementValue(1, "");
            linSegment.setElementValue(2, "FS");
            linSegment.setElementValue(3, itemId);

            linSegment.removeTrailingEmptyDataElements();
            doc.addSegment(linSegment);
            ediValidationManager.validateLinSegment(linSegment, errorUtility);
        }
    }

    private void fillSn1Segment(X12Document doc,
                                Record225 record225) {
        String sn102 = "";
        String sn103 = "";

        if (!StringUtil.isBlankOrNull(record225.unitOfSaleCode)) {
            sn103 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(record225.unitOfSaleCode);
        }

        if (!StringUtil.isBlankOrNull(record225.quantity)) {
            sn102 = record225.quantity;
            X12Segment sn1Segment = x12DocumentManager.createSegment(EdiConstants.SN1_SEGMENT);
            sn1Segment.setElementValue(1, "");
            sn1Segment.setElementValue(2, sn102);
            sn1Segment.setElementValue(3, sn103);

            sn1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(sn1Segment);
        }
    }

    private void fillTd5Segment(X12Document doc, Record235 record235, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record235.shipmentMode)) {
            String td504 = modeOfShipmentManager.convertModeOfShipment(record235.shipmentMode);
            X12Segment td5Segment = x12DocumentManager.createSegment(EdiConstants.TD5_SEGMENT);
            td5Segment.setElementValue(1, "");
            td5Segment.setElementValue(2, "");
            td5Segment.setElementValue(3, "");
            td5Segment.setElementValue(4, td504);

            td5Segment.removeTrailingEmptyDataElements();
            doc.addSegment(td5Segment);
            ediValidationManager.validateTd5Segment(td5Segment, errorUtility);
        }
    }

    private void fillRefSegments(X12Document doc, Record225 record225, Record235 record235, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.fundCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "FG");
            refSegment.setElementValue(2, "FC");
            refSegment.setElementValue(3, "");
            refSegment.setElementValue(4, refSegment.constructElementAsComponent(
                "FU", doc.getComponentElementSeparator(), record225.fundCode));

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if(!StringUtil.isBlankOrNull(record225.unitPrice)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "PA");
            refSegment.setElementValue(2, record225.unitPrice);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.documentNumber)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "TN");
            refSegment.setElementValue(2, record225.documentNumber);

            if (!StringUtil.isBlankOrNull(record225.suffixCode)) {
                refSegment.setElementValue(3, "");
                refSegment.setElementValue(4, refSegment.constructElementAsComponent(
                    "W8", doc.getComponentElementSeparator(), record225.suffixCode));
            }

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record235.tcnGbl)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "TG");
            refSegment.setElementValue(2, record235.tcnGbl);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.shippingDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "011");
            dtmSegment.setElementValue(2, record225.shippingDate);

            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document doc,
                               Record125 record125,
                               Record225 record225,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record125.organizationId)
            && !StringUtil.isBlankOrNull(record225.documentNumber)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z1");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, record125.organizationId);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillLmSegment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);

        fillLqSegments(doc, record225, errorUtility);
    }

    private void fillLqSegments(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(record225.documentIdentifierCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, record225.documentIdentifierCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.mediaStatusCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DF");
            lqSegment.setElementValue(2, record225.mediaStatusCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.supplementalAddress)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "A9");
            lqSegment.setElementValue(2, record225.supplementalAddress);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.priorityCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "79");
            lqSegment.setElementValue(2, record225.priorityCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.distributionCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "AK");
            lqSegment.setElementValue(2, record225.distributionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }

        if (!StringUtil.isBlankOrNull(record225.cognizanceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "COG");
            lqSegment.setElementValue(2, record225.cognizanceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }
}
