package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.WarehouseShippingOrderInfo;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.MilitaryServiceManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;

@ApplicationScoped
public class WarehouseShippingOrderEdi940Manager extends BaseManager {

    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private MilitaryServiceManager militaryServiceManager;

    public LowLevelOutboundTranslationResponse translateWarehouseShippingOrder(String dataElementSeparator,
                                                                               String componentElementSeparator,
                                                                               String segmentTerminator,
                                                                               WarehouseShippingOrderInfo translationInfo) {

        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_940,
                segmentTerminator, dataElementSeparator, componentElementSeparator);
        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        ediEnvelopeManager.fillIsaSegment(doc, translationInfo);
        ediEnvelopeManager.fillGsSegment(doc, "OW", translationInfo);
        ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_940);

        this.fillW05Segment(doc, translationInfo, errorUtility);
        this.fillN1Segment(doc, translationInfo, errorUtility);
        this.fillN9Segment(doc, translationInfo, errorUtility);
        this.fillN9TwoSegment(doc, translationInfo, errorUtility);
        this.fillLxSegment(doc);
        this.fillLineSegments(doc, translationInfo, errorUtility);

        ediEnvelopeManager.fillSESegment(doc);
        ediEnvelopeManager.fillGESegment(doc, translationInfo);
        ediEnvelopeManager.fillIEASegment(doc, translationInfo);

        ediValidationManager.validateEdiDocument(doc, errorUtility.getTranslationErrors());
        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();

        return response;
    }

    private void fillW05Segment(X12Document doc,
                                WarehouseShippingOrderInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String transactionTypeCode = translationInfo.record110.transactionTypeCode;
        String actionCode = translationInfo.record110.actionCode;

        X12Segment w05Segment = x12DocumentManager.createSegment(EdiConstants.W05_SEGMENT);
        w05Segment.setElementValue(1, "N");
        w05Segment.setElementValue(2, "Z");
        w05Segment.setElementValue(3, "");
        w05Segment.setElementValue(4, "");
        w05Segment.setElementValue(5, "");
        w05Segment.setElementValue(6, transactionTypeCode);
        w05Segment.setElementValue(7, actionCode);

        w05Segment.removeTrailingEmptyDataElements();
        doc.addSegment(w05Segment);
        ediValidationManager.validateW05Segment(w05Segment, errorUtility);
    }

    private void fillN1Segment(X12Document doc,
                               WarehouseShippingOrderInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (!StringUtil.isEmptyOrNull(translationInfo.record110.fromRIC)) {

            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, translationInfo.record110.fromRIC);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "FR");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);

        }
    }

    private void fillN9Segment(X12Document doc,
                               WarehouseShippingOrderInfo translationInfo,
                               TranslationErrorUtility errorUtility) {

        String dfasDocumentNumber = translationInfo.record110.dfasDocumentNumber;
        String suffixCode = translationInfo.record110.suffixCode;
        String documentNumber = String.format("%s%s", dfasDocumentNumber, suffixCode);
        if (!StringUtil.isEmptyOrNull(documentNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "TN");
            n9Segment.setElementValue(2, documentNumber);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

    }

    private void fillN9TwoSegment(X12Document doc,
                                  WarehouseShippingOrderInfo translationInfo,
                                  TranslationErrorUtility errorUtility) {

        String ain = translationInfo.record110.ain;
        if (!StringUtil.isEmptyOrNull(ain)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "WF");
            n9Segment.setElementValue(2, ain);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

    }

    private void fillLxSegment(X12Document doc) {
        X12Segment lxSegment = x12DocumentManager.createSegment(EdiConstants.LX_SEGMENT);
        lxSegment.setElementValue(1, "1");

        lxSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lxSegment);
    }

    private void fillLineSegments(X12Document doc,
                                  WarehouseShippingOrderInfo translationInfo,
                                  TranslationErrorUtility errorUtility) {

        int segmentCount = 0;
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            Record200 record200 = translationInfo.lineItems.get(i);

            this.fillW01Segment(doc, record200, errorUtility);
            this.fillN9ThreeSegment(doc, record200, errorUtility);
            this.fillAmtSegment(doc, record200, errorUtility);
            this.fillG62Segment(doc, record200, errorUtility);
            this.fillInnerN1Segment(doc, record200, errorUtility);
            this.fillInnerN12Segment(doc, translationInfo, errorUtility);
            this.fillInnerN13Segment(doc, translationInfo, errorUtility);
            this.fillInnerN124Segments(doc, translationInfo, errorUtility);
            this.fillLmSegment(doc);
            this.fillLqSegment(doc, translationInfo, errorUtility);
            this.fillLq2Segment(doc, record200, errorUtility);
            this.fillLq3Segment(doc, record200, errorUtility);
            this.fillLq4Segment(doc, record200, errorUtility);
            this.fillLq5Segment(doc, record200, errorUtility);
            this.fillLq6Segment(doc, record200, errorUtility);
            this.fillLq7Segment(doc, record200, errorUtility);
            this.fillLq8Segment(doc, record200, errorUtility);
            this.fillLq9Segment(doc, record200, errorUtility);
            this.fillLq10Segment(doc, record200, errorUtility);
            this.fillLq11Segment(doc, record200, errorUtility);
            this.fillLq13Segment(doc, record200, errorUtility);
            this.fillLq12Segment(doc, record200, errorUtility);
            if (this.fillLsLxSegments(doc, record200, segmentCount)) {
                segmentCount++;
            }
            this.fillN9FourSegment(doc, record200, errorUtility);
            this.fillN92Segment(doc, record200, errorUtility);
            this.fillLeSegment(doc, record200);
            this.fillFa1Fa2Segment(doc, record200, translationInfo, errorUtility);
        }
    }

    private void fillW01Segment(X12Document doc, Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String w0101 = record200.dueInQuantity;
        String w0102 = "";
        String w0104 = "";
        String w0105 = "";

        String upCode = record200.unitOfPurchaseCode;
        if (!StringUtil.isEmptyOrNull(upCode)) {
            w0102 = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(upCode);
        }

        if (!StringUtil.isEmptyOrNull(record200.vendorItemNumber)
                && !StringUtil.isEmptyOrNull(record200.typeItemId)) {
            w0104 = record200.typeItemId;
            w0105 = record200.vendorItemNumber;
        }

        String manufacturerCatalogNumber = record200.manufacturerCatalogNumber;
        String fundCenter = record200.fundCenter;
        if ((StringUtil.safeEquals(manufacturerCatalogNumber, "NB") ||
                StringUtil.safeEquals(manufacturerCatalogNumber, "NF") ||
                StringUtil.safeEquals(manufacturerCatalogNumber, "ND") ||
                StringUtil.safeEquals(manufacturerCatalogNumber, "NG")) &&
                (StringUtil.safeEquals(fundCenter, "ME") ||
                        StringUtil.safeEquals(fundCenter, "CN"))) {
            w0101 = "1";
            w0102 = "MX";
            w0104 = "ZZ";
            w0105 = "MIXED";
        }

        X12Segment w01Segment = x12DocumentManager.createSegment(EdiConstants.W01_SEGMENT);
        w01Segment.setElementValue(1, w0101);
        w01Segment.setElementValue(2, w0102);
        w01Segment.setElementValue(3, "");
        w01Segment.setElementValue(4, w0104);
        w01Segment.setElementValue(5, w0105);

        w01Segment.removeTrailingEmptyDataElements();
        doc.addSegment(w01Segment);
        ediValidationManager.validateW01Segment(w01Segment, errorUtility);
    }

    private void fillN9ThreeSegment(X12Document doc, Record200 record200,
                                    TranslationErrorUtility errorUtility) {
        String n901 = "";
        String n907Component01 = "";
        String documentNumber = "";
        String suffixCode = "";

        if (!StringUtil.isEmptyOrNull(record200.documentNumber)) {
            n901 = "TN";
            documentNumber = record200.documentNumber;
        }

        if (!StringUtil.isEmptyOrNull(record200.suffixCode)) {
            n907Component01 = "W8";
            suffixCode = record200.suffixCode;
        }
        X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
        n9Segment.setElementValue(1, n901);
        n9Segment.setElementValue(2, documentNumber);
        n9Segment.setElementValue(3, "");
        n9Segment.setElementValue(4, "");
        n9Segment.setElementValue(5, "");
        n9Segment.setElementValue(6, "");

        if (!StringUtil.isEmptyOrNull(n907Component01)) {
            String elementSevenComponent = n9Segment.constructElementAsComponent(
                    n907Component01,
                    doc.getComponentElementSeparator(),
                    suffixCode);
            n9Segment.setElementValue(7, elementSevenComponent);
        }

        n9Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n9Segment);
        ediValidationManager.validateN9Segment(n9Segment, errorUtility);
    }


    private void fillAmtSegment(X12Document doc, Record200 record200,
                                TranslationErrorUtility errorUtility) {
        String amt01 = "LI";
        String amt02 = record200.unitOfPurchasePrice;

        X12Segment amtSegment = x12DocumentManager.createSegment(EdiConstants.AMT_SEGMENT);
        amtSegment.setElementValue(1, amt01);
        amtSegment.setElementValue(2, amt02);

        amtSegment.removeTrailingEmptyDataElements();
        doc.addSegment(amtSegment);
        ediValidationManager.validateAmtSegment(amtSegment, errorUtility);
    }

    private void fillG62Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String g6201 = "BD";
        String g6202 = "";
        if (!StringUtil.isEmptyOrNull(record200.requiredDeliveryDate)) {
            g6202 = record200.requiredDeliveryDate;
        }

        X12Segment g62Segment = x12DocumentManager.createSegment(EdiConstants.G62_SEGMENT);
        g62Segment.setElementValue(1, g6201);
        g62Segment.setElementValue(2, g6202);

        g62Segment.removeTrailingEmptyDataElements();
        doc.addSegment(g62Segment);
        ediValidationManager.validateG62Segment(g62Segment, errorUtility);
    }

    private void fillInnerN1Segment(X12Document doc,
                                    Record200 record200,
                                    TranslationErrorUtility errorUtility) {
        String projectCode = record200.projectCode;

        if (!StringUtil.isEmptyOrNull(projectCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "SB");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, projectCode);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillInnerN12Segment(X12Document doc,
                                     WarehouseShippingOrderInfo translationInfo,
                                     TranslationErrorUtility errorUtility) {
        String customerOrgId = translationInfo.record100.customerOrgId;

        if (!StringUtil.isEmptyOrNull(customerOrgId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "BS");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "10");
            n1Segment.setElementValue(4, customerOrgId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

    }

    private void fillInnerN13Segment(X12Document doc,
                                     WarehouseShippingOrderInfo translationInfo,
                                     TranslationErrorUtility errorUtility) {
        if (!Objects.isNull(translationInfo.record150)) {

            String shipToName = translationInfo.record150.shipToName;

            if (!StringUtil.isEmptyOrNull(shipToName)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "DA");
                n1Segment.setElementValue(2, shipToName);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        }
    }

    private void fillInnerN124Segments(X12Document doc,
                                       WarehouseShippingOrderInfo translationInfo,
                                       TranslationErrorUtility errorUtility) {

        if (!Objects.isNull(translationInfo.record150)) {

            String shipAddress1 = translationInfo.record150.shipToAddressLine1;
            String shipAddress2 = translationInfo.record150.shipToAddressLine2;

            if (!StringUtil.isEmptyOrNull(shipAddress1)) {
                X12Segment n2Segment = x12DocumentManager.createSegment(EdiConstants.N2_SEGMENT);
                n2Segment.setElementValue(1, shipAddress1);

                n2Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n2Segment);
                ediValidationManager.validateN1Segment(n2Segment, errorUtility);
            }

            if (!StringUtil.isEmptyOrNull(shipAddress2)) {
                X12Segment n3Segment = x12DocumentManager.createSegment(EdiConstants.N3_SEGMENT);
                n3Segment.setElementValue(1, shipAddress2);

                n3Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n3Segment);
                ediValidationManager.validateN1Segment(n3Segment, errorUtility);
            }

            X12Segment n4Segment = x12DocumentManager.createSegment(EdiConstants.N4_SEGMENT);
            n4Segment.setElementValue(1, translationInfo.record150.shipToCity);
            n4Segment.setElementValue(2, translationInfo.record150.shipToState);
            n4Segment.setElementValue(3, translationInfo.record150.shipToZipCode);
            n4Segment.setElementValue(4, translationInfo.record150.shipToCountry);

            n4Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n4Segment);
            ediValidationManager.validateN4Segment(n4Segment, errorUtility);
        }
    }

    private void fillLmSegment(X12Document doc) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);
    }

    private void fillLqSegment(X12Document doc,
                               WarehouseShippingOrderInfo translationInfo,
                               TranslationErrorUtility errorUtility) {

        String supplyDic = translationInfo.record110.supplyDic;

        if (!StringUtil.isEmptyOrNull(supplyDic)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, supplyDic);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq2Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String controlledItemCode = record200.catalogControlledItemCode;
        if (!StringUtil.isEmptyOrNull(controlledItemCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "EQ");
            lqSegment.setElementValue(2, controlledItemCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq3Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String mediaStatusCode = record200.mediaStatusCode;
        if (!StringUtil.isEmptyOrNull(mediaStatusCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DF");
            lqSegment.setElementValue(2, mediaStatusCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq4Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String demilCode = record200.demilCode;
        if (!StringUtil.isEmptyOrNull(demilCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "FD");
            lqSegment.setElementValue(2, demilCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq5Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String conditionCode = record200.conditionCode;
        if (!StringUtil.isEmptyOrNull(conditionCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "83");
            lqSegment.setElementValue(2, conditionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq6Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String adpe = record200.adpe;
        if (!StringUtil.isEmptyOrNull(adpe)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "91");
            lqSegment.setElementValue(2, adpe);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq7Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String dispAuthCode = record200.dispAuthCode;
        if (!StringUtil.isEmptyOrNull(dispAuthCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "88");
            lqSegment.setElementValue(2, dispAuthCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq8Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String preciousMetals = record200.preciousMetalsCode;
        if (!StringUtil.isEmptyOrNull(preciousMetals)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "90");
            lqSegment.setElementValue(2, preciousMetals);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq9Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String nmfc = record200.nmfcCode;
        if (!StringUtil.isEmptyOrNull(nmfc)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "NK");
            lqSegment.setElementValue(2, nmfc);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq10Segment(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {

        String signalCode = record200.signalCode;
        if (!StringUtil.isEmptyOrNull(signalCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DE");
            lqSegment.setElementValue(2, signalCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq11Segment(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {

        String distributionCode = record200.distributionCode;
        if (!StringUtil.isEmptyOrNull(distributionCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "AK");
            lqSegment.setElementValue(2, distributionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq13Segment(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {

        String adviceCode = record200.adviceCode;
        if (!StringUtil.isEmptyOrNull(adviceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "80");
            lqSegment.setElementValue(2, adviceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillLq12Segment(X12Document doc,
                                 Record200 record200,
                                 TranslationErrorUtility errorUtility) {

        String priority = record200.priorityCode;
        if (!StringUtil.isEmptyOrNull(priority)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "79");
            lqSegment.setElementValue(2, priority);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private boolean fillLsLxSegments(X12Document doc,
                                     Record200 record200,
                                     int segmentCount) {
        boolean segmentWritten = false;

        String serialNumber = record200.serialNumber;
        String uii = record200.uii;

        if (!StringUtil.isEmptyOrNull(serialNumber) || !StringUtil.isEmptyOrNull(uii)) {
            X12Segment lsSegment = x12DocumentManager.createSegment(EdiConstants.LS_SEGMENT);
            lsSegment.setElementValue(1, "0330");

            lsSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lsSegment);


            X12Segment lxSegment = x12DocumentManager.createSegment(EdiConstants.LX_SEGMENT);
            int lxCount = segmentCount + 1;
            lxSegment.setElementValue(1, String.valueOf(lxCount));

            lxSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lxSegment);

            segmentWritten = true;

        }

        return segmentWritten;

    }

    private void fillN9FourSegment(X12Document doc,
                                   Record200 record200,
                                   TranslationErrorUtility errorUtility) {

        String serialNumber = record200.serialNumber;
        if (!StringUtil.isEmptyOrNull(serialNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "SE");
            n9Segment.setElementValue(2, serialNumber);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillN92Segment(X12Document doc,
                                Record200 record200,
                                TranslationErrorUtility errorUtility) {

        String uui = record200.uii;

        if (!StringUtil.isEmptyOrNull(uui)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "U3");
            n9Segment.setElementValue(2, uui);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillLeSegment(X12Document doc,
                               Record200 record200) {

        String uui = record200.uii;
        String serialNumber = record200.serialNumber;

        if (!StringUtil.isEmptyOrNull(uui) || !StringUtil.isEmptyOrNull(serialNumber)) {
            X12Segment leSegment = x12DocumentManager.createSegment(EdiConstants.LE_SEGMENT);
            leSegment.setElementValue(1, "0330");

            leSegment.removeTrailingEmptyDataElements();
            doc.addSegment(leSegment);
        }
    }

    private void fillFa1Fa2Segment(X12Document doc,
                                   Record200 record200,
                                   WarehouseShippingOrderInfo translationInfo,
                                   TranslationErrorUtility errorUtility) {

        String fa101;
        String fa102;
        String fa201;
        String fa202;

        String milServiceId = translationInfo.record100.militaryServiceId;
        String fundCode = record200.fundCode;

        if (!StringUtil.isEmptyOrNull(milServiceId) || !StringUtil.isEmptyOrNull(fundCode)) {
            if (StringUtil.safeEqualsIgnoreCase(milServiceId, "DA") && Boolean.TRUE.equals(translationInfo.isSap)) {
                milServiceId = "DF";
            }

            fa101 = militaryServiceManager.convertMilitaryServiceCode(milServiceId);
            fa102 = "D340";

            fa201 = "B5";
            fa202 = fundCode;

            X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
            fa1Segment.setElementValue(1, fa101);
            fa1Segment.setElementValue(2, fa102);

            fa1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa1Segment);
            ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);

            X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
            fa2Segment.setElementValue(1, fa201);
            fa2Segment.setElementValue(2, fa202);

            fa2Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa2Segment);
            ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
        }
    }
}

