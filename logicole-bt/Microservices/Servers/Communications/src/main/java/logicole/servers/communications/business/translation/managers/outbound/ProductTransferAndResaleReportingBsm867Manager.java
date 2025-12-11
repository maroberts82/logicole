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
import logicole.servers.communications.business.translation.datamodel.ProductTransferAndResaleReportingBsm867Info;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class ProductTransferAndResaleReportingBsm867Manager extends BaseManager {

    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;


    public LowLevelOutboundTranslationResponse translateBsm867ProductTransferResaleReporting(String dataElementSeparator,
                                                                                             String componentElementSeparator,
                                                                                             String segmentTerminator,
                                                                                             ProductTransferAndResaleReportingBsm867Info translationInfo) {

        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_867,
                segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        String rec100;
        String myDic;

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
            ediEnvelopeManager.fillGsSegment(doc, "PT", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_867);

            myDic = translationInfo.record125.documentIdentifierCode;
            this.fillBptSegment(doc, myDic, errorUtility);
            this.fillN1Segment(doc, translationInfo.record125, errorUtility);
            this.fillLinSegments(doc, translationInfo, errorUtility, myDic);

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


    private void fillBptSegment(X12Document doc, String myDic, TranslationErrorUtility errorUtility) {

        String bpt07 = "";

        if (myDic.equalsIgnoreCase("DZK")) {
            bpt07 = "W1";
        }

        X12Segment bptSegment = x12DocumentManager.createSegment(EdiConstants.BPT_SEGMENT);
        bptSegment.setElementValue(1, "00");
        bptSegment.setElementValue(2, "");
        bptSegment.setElementValue(3, x12DateProcessor.getEightDigitX12DateValue());
        bptSegment.setElementValue(4, "01");
        bptSegment.setElementValue(5, "");
        bptSegment.setElementValue(6, "");
        bptSegment.setElementValue(7, bpt07);

        bptSegment.removeTrailingEmptyDataElements();
        doc.addSegment(bptSegment);
        ediValidationManager.validateBptSegment(bptSegment, errorUtility);

    }

    private void fillN1Segment(X12Document doc, Record125 record125, TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, "SB");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "M4");
        n1Segment.setElementValue(4, record125.routingIdentifierCode);
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, "FR");

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility); // ??

    }

    private void fillLinSegments(X12Document doc, ProductTransferAndResaleReportingBsm867Info translationInfo,
                                 TranslationErrorUtility errorUtility, String myDic) {

        String my100Tpcd = translationInfo.record100.tradingPartnerCode.substring(8,11);
        String my100MsId = translationInfo.record100.militaryServiceId;

        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record225 lineItem = translationInfo.lineItems.get(i);
            this.fillPtdSegment(doc, lineItem, errorUtility);
            this.fillDtmSegment(doc, lineItem, errorUtility);
            this.fillRefSegment(doc, lineItem, errorUtility);
            this.fillInnerN1Segment(doc, errorUtility);
            this.fillQtySegment(doc, lineItem);
            this.fillAmtSegment(doc, lineItem, errorUtility);
            this.fillLmSegment(doc);
            this.fillLqSegment(doc, myDic, errorUtility);
            this.fillLq2Segment(doc, lineItem, errorUtility);
            this.fillLq3Segment(doc, lineItem, errorUtility);
            this.fillLq4Segment(doc, lineItem, errorUtility);
            this.fillLq5Segment(doc, lineItem, errorUtility);
            this.fillLq6Segment(doc, lineItem, errorUtility);
            this.fillLq7Segment(doc, lineItem, errorUtility);
            this.fillLq8Segment(doc, lineItem, errorUtility);
            this.fillLq9Segment(doc, lineItem,  my100Tpcd, errorUtility);
            this.fillLq10Segment(doc, lineItem, errorUtility);
            this.fillFa1Segment(doc, my100MsId, errorUtility);
            this.fillFa2Segment(doc, lineItem, errorUtility);



        }
    }

    private void fillPtdSegment(X12Document doc,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        X12Segment ptdSegment = x12DocumentManager.createSegment(EdiConstants.PTD_SEGMENT);
        ptdSegment.setElementValue(1, this.convertDocumentIdentifierCode(record225.documentIdentifierCode));
        ptdSegment.removeTrailingEmptyDataElements();
        doc.addSegment(ptdSegment);
        ediValidationManager.validatePtdSegment(ptdSegment, errorUtility);



    }

    private void fillDtmSegment(X12Document doc,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {
        X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
        dtmSegment.setElementValue(1, "140");
        dtmSegment.setElementValue(2, record225.dateCreated);

        dtmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(dtmSegment);
        ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
    }

    private void fillRefSegment(X12Document doc,
                                Record225 record225,
                                TranslationErrorUtility errorUtility) {

        String refComponent = "";
        String ref01 = "";
        String ref02 = "";
        String ref03 = "";
        String refComponent04c01 = "";
        String refComponent04c02 = "";

        if (!StringUtil.isEmptyOrNull(record225.itemIdentifierCode)
                && StringUtil.isEmptyOrNull(record225.nationalStockNumber)) {
            ref01 = "WF";
            ref03 = record225.itemIdentifierCode;

            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refComponent = this.setRefEdiComponent(doc, refSegment, refComponent04c01, refComponent04c02);
            refSegment.setElementValue(1, ref01);
            refSegment.setElementValue(2, ref02);
            refSegment.setElementValue(3, ref03);
            refSegment.setElementValue(4, refComponent);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);


        }
        if (StringUtil.isEmptyOrNull(record225.itemIdentifierCode)
                && !StringUtil.isEmptyOrNull(record225.nationalStockNumber)) {
            ref01 = "NS";
            ref02 = record225.nationalStockNumber;
            ref03 = "";

            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refComponent = this.setRefEdiComponent(doc, refSegment, refComponent04c01, refComponent04c02);
            refSegment.setElementValue(1, ref01);
            refSegment.setElementValue(2, ref02);
            refSegment.setElementValue(3, ref03);
            refSegment.setElementValue(4, refComponent);

            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);

        }

        ref01 = "TN";
        ref02 = record225.documentNumber;
        ref03 = "";
        refComponent04c02 = record225.suffixCode;
        if (!StringUtil.isEmptyOrNull(record225.documentNumber)) {
            refComponent04c01 = "";
        }
        if (!StringUtil.isEmptyOrNull(record225.suffixCode)) {
            refComponent04c01 = "W8";
        }
        X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
        refComponent = this.setRefEdiComponent(doc, refSegment, refComponent04c01, refComponent04c02);
        refSegment.setElementValue(1, ref01);
        refSegment.setElementValue(2, ref02);
        refSegment.setElementValue(3, ref03);
        refSegment.setElementValue(4, refComponent);

        refSegment.removeTrailingEmptyDataElements();
        doc.addSegment(refSegment);
        ediValidationManager.validateRefSegment(refSegment, errorUtility);


    }

    private void fillInnerN1Segment(X12Document doc,
                                    TranslationErrorUtility errorUtility) {
        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
        n1Segment.setElementValue(1, "Z4");
        n1Segment.setElementValue(2, "");
        n1Segment.setElementValue(3, "M4");
        n1Segment.setElementValue(4, "SMS");
        n1Segment.setElementValue(5, "");
        n1Segment.setElementValue(6, "TO");

        n1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n1Segment);
        ediValidationManager.validateN1Segment(n1Segment, errorUtility);


    }

    private void fillQtySegment(X12Document doc,
                                Record225 record225) {

        String unitOfMeasure = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(record225.unitOfSaleCode);
        String quantity = record225.quantity;

        X12Segment qtySegment = x12DocumentManager.createSegment(EdiConstants.QTY_SEGMENT);
        qtySegment.setElementValue(1, "V3");
        qtySegment.setElementValue(2, quantity);
        qtySegment.setElementValue(3, qtySegment.constructElementAsComponent(unitOfMeasure, doc.getComponentElementSeparator(), ""));

        qtySegment.removeTrailingEmptyDataElements();
        doc.addSegment(qtySegment);


    }

    private void fillAmtSegment(X12Document doc, Record225 record225,
                                TranslationErrorUtility errorUtility) {
        String amt01 = "JJ";
        String amt02 = record225.totalAmount;

        X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
        amtSegment.setElementValue(1, amt01);
        amtSegment.setElementValue(2, amt02);

        amtSegment.removeTrailingEmptyDataElements();
        doc.addSegment(amtSegment);
        ediValidationManager.validateAmtSegment(amtSegment, errorUtility);
    }

    private void fillLmSegment(X12Document doc) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);
    }

    private void fillLqSegment(X12Document doc, String myDic, TranslationErrorUtility errorUtility) {

        if (myDic.equalsIgnoreCase("DZK")) {
            String lq01 = "0";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, myDic);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq2Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.documentIdentifierCode)) {
            String lq01 = "0";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.documentIdentifierCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq3Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.projectCode)) {
            String lq01 = "78";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.projectCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq4Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.priorityCode)) {
            String lq01 = "79";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.priorityCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq5Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.conditionCodeFrom)) {
            String lq01 = "83";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.conditionCodeFrom);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq6Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.purposeCode)) {
            String lq01 = "99";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.purposeCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq7Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.supplementalAddress)) {
            String lq01 = "A9";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.supplementalAddress);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq8Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.distributionCode)) {
            String lq01 = "AK";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.distributionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq10Segment(X12Document doc, Record225 record225, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.routingIdentifierCode)) {
            String lq01 = "DF";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.mediaStatusCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq9Segment(X12Document doc, Record225 record225, String my100tpcd, TranslationErrorUtility errorUtility) {

        if (!StringUtil.isEmptyOrNull(record225.signalCode) && !my100tpcd.equalsIgnoreCase("527V")) {
            String lq01 = "DE";
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, lq01);
            lqSegment.setElementValue(2, record225.signalCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillFa1Segment(X12Document doc, String my100msId, TranslationErrorUtility errorUtility) {

        String fa101 = my100msId;

        if (my100msId.equalsIgnoreCase("DA")) {
            fa101 = "DZ";
        }
        X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
        fa1Segment.setElementValue(1, fa101);
        fa1Segment.setElementValue(2, "D340");

        fa1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa1Segment);
        ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);

    }

    private void fillFa2Segment(X12Document doc, Record225 record225,
                                TranslationErrorUtility errorUtility) {
        if (!StringUtil.isEmptyOrNull(record225.fundCode)) {
            X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
            fa2Segment.setElementValue(1, "B5");
            fa2Segment.setElementValue(2, record225.fundCode);

            fa2Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa2Segment);
            ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
        }
    }



    private String setRefEdiComponent(X12Document doc, X12Segment refSegment, String refComponent04c01, String refComponent04c02) {
        return refSegment.constructElementAsComponent(
                refComponent04c01,
                doc.getComponentElementSeparator(),
                refComponent04c02);
    }


    private String convertDocumentIdentifierCode(String code) {
        // D7A|SS,D7B|BD,D7K|BJ,D7J|BI
        String ansiCode = code;
        switch (code) {
            case "D7A":
                ansiCode = "SS";
                break;
            case "D7B":
                ansiCode = "BD";
                break;
            case "D7K":
                ansiCode = "BJ";
                break;
            case "D7J":
                ansiCode = "BI";
                break;
            default:
                break;
        }

        return ansiCode;

    }








}
