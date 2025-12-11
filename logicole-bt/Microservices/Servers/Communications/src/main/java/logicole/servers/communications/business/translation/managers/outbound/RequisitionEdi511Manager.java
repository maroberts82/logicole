package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationLineItem;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.MilitaryServiceManager;
import logicole.servers.communications.business.translation.utility.TranslationErrorUtility;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class RequisitionEdi511Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private MilitaryServiceManager militaryServiceManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;

    public LowLevelOutboundTranslationResponse translateRequisitionEdi511(
        String dataElementSeparator,
        String componentElementSeparator,
        String segmentTerminator,
        RequisitionTranslationInfo translationInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_511,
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
            ediEnvelopeManager.fillGsSegment(doc, "RN", translationInfo);
            ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_511);

            fillBrSegment(doc, translationInfo, errorUtility);
            fillN1Segment(doc, translationInfo, errorUtility);
            fillLxSegment(doc, translationInfo, errorUtility);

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

    private void fillBrSegment(X12Document doc,
                               RequisitionTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        String dic = translationInfo.record125.documentIdentifierCode;
        String br01 = "";
        String br02 = "";
        String br03 = "";
        String br09 = "";

        if (!StringUtil.isBlankOrNull(dic)
            && !StringUtil.isBlankOrNull(translationInfo.record125.transactionPurposeCode)) {
            br01 = translationInfo.record125.transactionPurposeCode;
            br02 = dic.substring(0, 0 + 2);
            br03 = x12DateProcessor.getEightDigitX12DateValue();
            br09 = x12DateProcessor.getFourDigitX12TimeFormat();

            X12Segment brSegment = x12DocumentManager.createSegment(EdiConstants.BR_SEGMENT);
            brSegment.setElementValue(1, br01);
            brSegment.setElementValue(2, br02);
            brSegment.setElementValue(3, br03);
            brSegment.setElementValue(4, "");
            brSegment.setElementValue(5, "");
            brSegment.setElementValue(6, "");
            brSegment.setElementValue(7, "");
            brSegment.setElementValue(8, "");
            brSegment.setElementValue(9, br09);

            brSegment.removeTrailingEmptyDataElements();
            doc.addSegment(brSegment);
            ediValidationManager.validateBrSegment(brSegment, errorUtility);
        }
    }

    private void fillN1Segment(X12Document doc,
                               RequisitionTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        if (Boolean.FALSE.equals(translationInfo.isSap)) {
            // LC 511 N1^OB logic
            if (!StringUtil.isBlankOrNull(translationInfo.record125.organizationId)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "OB");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, translationInfo.record125.organizationId);
                n1Segment.setElementValue(5, "");
                n1Segment.setElementValue(6, "FR");

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        } else {
            // SAP 511M N1^OB logic
            if (!StringUtil.isBlankOrNull(translationInfo.record125.organizationId)
                    && (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)
                    && translationInfo.record125.documentIdentifierCode.startsWith("AM"))) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "OB");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, translationInfo.record125.organizationId);
                n1Segment.setElementValue(5, "");
                n1Segment.setElementValue(6, "FR");

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }

            // SAP 511M N1^Z4 logic
            if (!StringUtil.isBlankOrNull(translationInfo.record125.routingIdentifierCode)
                    && (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)
                    && translationInfo.record125.documentIdentifierCode.startsWith("AM"))) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "Z4");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "M4");
                n1Segment.setElementValue(4, translationInfo.record125.routingIdentifierCode);
                n1Segment.setElementValue(5, "");
                n1Segment.setElementValue(6, "TO");

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }

            // SAP 511R N1^ZL logic
            if (!StringUtil.isBlankOrNull(translationInfo.record125.routingIdentifierCode)
                    && (StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)
                    || (!StringUtil.isBlankOrNull(translationInfo.record125.documentIdentifierCode)
                    && !translationInfo.record125.documentIdentifierCode.startsWith("AM")))) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "ZL");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "M4");
                n1Segment.setElementValue(4, translationInfo.record125.routingIdentifierCode);
                n1Segment.setElementValue(5, "");
                n1Segment.setElementValue(6, "FR");

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
                ediValidationManager.validateN1Segment(n1Segment, errorUtility);
            }
        }
    }

    private void fillLxSegment(X12Document doc,
                               RequisitionTranslationInfo translationInfo,
                               TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translationInfo.lineItems.size(); i++) {
            X12Segment lxSegment = x12DocumentManager.createSegment(EdiConstants.LX_SEGMENT);
            lxSegment.setElementValue(1, String.valueOf(i + 1));

            lxSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lxSegment);

            RequisitionTranslationLineItem lineItem = translationInfo.lineItems.get(i);
            fillLxN9Segment(doc, lineItem, errorUtility);
            fillLxPo1Segment(doc, translationInfo, lineItem);
            fillLxDdSegment(doc, lineItem);
            fillG62Segment(doc, lineItem, errorUtility);
            fillLxNteSegment(doc, translationInfo, lineItem);
            fillLxLmSegment(doc, translationInfo, lineItem, errorUtility);
        }
    }

    private void fillLxN9Segment(X12Document doc,
                                 RequisitionTranslationLineItem lineItem,
                                 TranslationErrorUtility errorUtility) {
        if (!StringUtil.isBlankOrNull(lineItem.record225.documentNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "TN");
            n9Segment.setElementValue(2, lineItem.record225.documentNumber);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillLxPo1Segment(X12Document doc,
                                  RequisitionTranslationInfo translationInfo,
                                  RequisitionTranslationLineItem lineItem) {
        String dic = translationInfo.record125.documentIdentifierCode;
        String itemId = lineItem.record225.vendorReferenceNumber.substring(0,
            0 + lineItem.record225.vendorReferenceNumber.length() <= 13 ? lineItem.record225.vendorReferenceNumber.length() : 13);
        String uosCode = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(lineItem.record225.unitOfSaleCode);
        String qty = lineItem.record225.quantity;
        String unitPrice = lineItem.record225.unitPrice;
        String po105 = "";

        if (!StringUtil.isBlankOrNull(dic) && dic.substring(0, 0 + 2).equalsIgnoreCase("AM")
            && (lineItem.record225.signalCode.equalsIgnoreCase("D")
                ||lineItem.record225.signalCode.equalsIgnoreCase("M"))) {
            po105 = "ES";
        }

        X12Segment po1Segment = x12DocumentManager.createSegment(EdiConstants.PO1_SEGMENT);
        po1Segment.setElementValue(1, "");
        po1Segment.setElementValue(2, qty);
        po1Segment.setElementValue(3, uosCode);
        po1Segment.setElementValue(4, unitPrice);
        po1Segment.setElementValue(5, po105);
        po1Segment.setElementValue(6, "FS");
        po1Segment.setElementValue(7, itemId);

        po1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(po1Segment);
    }

    private void fillLxDdSegment(X12Document doc,
                                 RequisitionTranslationLineItem lineItem) {
        if (!StringUtil.isBlankOrNull(lineItem.record225.demandCode)) {
            X12Segment ddSegment = x12DocumentManager.createSegment(EdiConstants.DD_SEGMENT);
            ddSegment.setElementValue(1, lineItem.record225.demandCode);
            ddSegment.setElementValue(2, "74");

            ddSegment.removeTrailingEmptyDataElements();
            doc.addSegment(ddSegment);
        }
    }

    private void fillG62Segment(X12Document doc,
                                RequisitionTranslationLineItem lineItem,
                                TranslationErrorUtility errorUtility) {
        String g6201 = "BD";
        String g6202 = "";

        if (!StringUtil.isEmptyOrNull(lineItem.record225.requiredDeliveryDate)) {
            g6202 = lineItem.record225.requiredDeliveryDate;
            X12Segment g62Segment = x12DocumentManager.createSegment(EdiConstants.G62_SEGMENT);
            g62Segment.setElementValue(1, g6201);
            g62Segment.setElementValue(2, g6202);

            g62Segment.removeTrailingEmptyDataElements();
            doc.addSegment(g62Segment);
            ediValidationManager.validateG62Segment(g62Segment, errorUtility);
        }
    }

    private void fillLxNteSegment(X12Document doc,
                                  RequisitionTranslationInfo translationInfo,
                                  RequisitionTranslationLineItem lineItem) {
        if (Boolean.TRUE.equals(translationInfo.isSap) && !StringUtil.isBlankOrNull(lineItem.record225.yrzExceptionData)) {
            String yrzExceptionData = lineItem.record225.yrzExceptionData.trim();
            yrzExceptionData = yrzExceptionData.length() <= 80
                    ? yrzExceptionData
                    : yrzExceptionData.substring(0, 80);

            X12Segment nteSegment = x12DocumentManager.createSegment(EdiConstants.NTE_SEGMENT);
            nteSegment.setElementValue(1, "ORI");
            nteSegment.setElementValue(2, yrzExceptionData);

            nteSegment.removeTrailingEmptyDataElements();
            doc.addSegment(nteSegment);
        }
    }

    private void fillLxLmSegment(X12Document doc,
                                 RequisitionTranslationInfo translationInfo,
                                 RequisitionTranslationLineItem lineItem,
                                 TranslationErrorUtility errorUtility) {
        X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
        lmSegment.setElementValue(1, "DF");

        lmSegment.removeTrailingEmptyDataElements();
        doc.addSegment(lmSegment);

        fillLqSegment(doc, translationInfo, lineItem);
        fillLxN1Segment(doc, translationInfo, lineItem);
        fillFa1Segment(doc, translationInfo, errorUtility);
        fillFa2Segment(doc, lineItem, errorUtility);
    }

    private void fillLqSegment(X12Document doc,
                               RequisitionTranslationInfo translationInfo,
                               RequisitionTranslationLineItem lineItem) {
        String milServiceId = translationInfo.record100.militaryServiceId;
        String dic225 = lineItem.record225.documentIdentifierCode;
        String mediaStatusCode = lineItem.record225.mediaStatusCode;
        String supplementalAddress = lineItem.record225.supplementalAddress;
        String signalCode = lineItem.record225.signalCode;
        String distributionCode = lineItem.record225.distributionCode;
        String cognizanceCode = lineItem.record225.cognizanceCode;
        String projectCode = lineItem.record225.projectCode;
        String priorityCode = lineItem.record225.priorityCode;
        String adviceCode = lineItem.record225.adviceCode;

        if (!StringUtil.isBlankOrNull(dic225)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, dic225);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(dic225)
                && Boolean.TRUE.equals(translationInfo.isSap)
                && !StringUtil.isBlankOrNull(lineItem.record225.yrzExceptionData)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "0");
            lqSegment.setElementValue(2, "YRZ");

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(projectCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "78");
            lqSegment.setElementValue(2, projectCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(priorityCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "79");
            lqSegment.setElementValue(2, priorityCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(adviceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "80");
            lqSegment.setElementValue(2, adviceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(distributionCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "AK");
            lqSegment.setElementValue(2, distributionCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(cognizanceCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "COG");
            lqSegment.setElementValue(2, cognizanceCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(signalCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DE");
            lqSegment.setElementValue(2, signalCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(mediaStatusCode)) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "DF");
            lqSegment.setElementValue(2, mediaStatusCode);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }

        if (!StringUtil.isBlankOrNull(supplementalAddress)
            && ((milServiceId.equalsIgnoreCase("DN") && !signalCode.equalsIgnoreCase("A"))
            || !milServiceId.equalsIgnoreCase("DN"))) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "A9");
            lqSegment.setElementValue(2, supplementalAddress);

            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
        }
    }

    private void fillLxN1Segment(X12Document doc,
                                 RequisitionTranslationInfo translationInfo,
                                 RequisitionTranslationLineItem lineItem) {
        String ric = lineItem.record225.routingIdentifierCode;
        String mediaStatusCode = lineItem.record225.mediaStatusCode;
        String docNumber6 = lineItem.record225.documentNumber.substring(0,
                0 + lineItem.record225.documentNumber.length() <= 6 ? lineItem.record225.documentNumber.length() : 6);
        String supplementalAddress = lineItem.record225.supplementalAddress;
        String signalCode = lineItem.record225.signalCode;

        if (!StringUtil.isBlankOrNull(ric)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "Z4");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "M4");
            n1Segment.setElementValue(4, ric);
            n1Segment.setElementValue(5, "");
            n1Segment.setElementValue(6, "TO");

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
        }

        if (!StringUtil.isBlankOrNull(mediaStatusCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            switch (mediaStatusCode) {
                case "2":
                case "3":
                case "A":
                case "B":
                case "C":
                case "F":
                case "G":
                case "J":
                case "K":
                case "L":
                case "P":
                case "S":
                case "T":
                case "Z":
                    if (!StringUtil.isBlankOrNull(docNumber6)) {
                        n1Segment.setElementValue(1, "Z1");
                        n1Segment.setElementValue(2, "");
                        n1Segment.setElementValue(3, "10");
                        n1Segment.setElementValue(4, docNumber6);
                        if (Boolean.TRUE.equals(translationInfo.isSap)) {
                            n1Segment.setElementValue(5, "");
                            n1Segment.setElementValue(6, "TO");

                        }

                        n1Segment.removeTrailingEmptyDataElements();
                        doc.addSegment(n1Segment);
                    }
                    break;
                case "4":
                case "5":
                case "D":
                case "E":
                case "H":
                case "M":
                case "N":
                case "Q":
                case "U":
                case "V":
                    if (!StringUtil.isBlankOrNull(supplementalAddress)) {
                        n1Segment.setElementValue(1, "Z1");
                        n1Segment.setElementValue(2, "");
                        n1Segment.setElementValue(3, "10");
                        n1Segment.setElementValue(4, supplementalAddress);
                        if (Boolean.TRUE.equals(translationInfo.isSap)) {
                            n1Segment.setElementValue(5, "");
                            n1Segment.setElementValue(6, "TO");

                        }

                        n1Segment.removeTrailingEmptyDataElements();
                        doc.addSegment(n1Segment);
                    }
                    break;
                default:
                    break;
            }
        }

        fillLxN1SignalCodeLogicPart1(doc, signalCode, supplementalAddress, docNumber6, translationInfo.isSap);

        fillLxN1SignalCodeLogicPart2(doc, signalCode, docNumber6, supplementalAddress, translationInfo.isSap);

        fillLxN1MedaiStatusCodeFGPZ(doc, mediaStatusCode, supplementalAddress, translationInfo.isSap);
    }

    private void fillLxN1SignalCodeLogicPart1(X12Document doc,
                                              String signalCode,
                                              String supplementalAddress,
                                              String docNumber6,
                                              boolean isSap) {

        if (!StringUtil.isBlankOrNull(signalCode)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            switch (signalCode) {
                case "B":
                case "C":
                case "D":
                    if (!StringUtil.isBlankOrNull(docNumber6)) {
                        n1Segment.setElementValue(1, "ST");
                        n1Segment.setElementValue(2, "");
                        n1Segment.setElementValue(3, "10");
                        n1Segment.setElementValue(4, docNumber6);
                        if (Boolean.TRUE.equals(isSap)) {
                            n1Segment.setElementValue(5, "");
                            n1Segment.setElementValue(6, "TO");

                        }

                        n1Segment.removeTrailingEmptyDataElements();
                        doc.addSegment(n1Segment);
                    }
                    break;
                case "L":
                case "M":
                case "J":
                case "K":
                    if (!StringUtil.isBlankOrNull(supplementalAddress)) {
                        n1Segment.setElementValue(1, "ST");
                        n1Segment.setElementValue(2, "");
                        n1Segment.setElementValue(3, "10");
                        n1Segment.setElementValue(4, supplementalAddress);
                        if (Boolean.TRUE.equals(isSap)) {
                            n1Segment.setElementValue(5, "");
                            n1Segment.setElementValue(6, "TO");

                        }

                        n1Segment.removeTrailingEmptyDataElements();
                        doc.addSegment(n1Segment);
                    }
                    break;
                default:
                    break;
            }

            if (signalCode.equalsIgnoreCase("J") && !StringUtil.isBlankOrNull(docNumber6)) {
                n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "BT");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, docNumber6);
                if (Boolean.TRUE.equals(isSap)) {
                    n1Segment.setElementValue(5, "");
                    n1Segment.setElementValue(6, "TO");

                }

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
            } else if (signalCode.equalsIgnoreCase("B") && !StringUtil.isBlankOrNull(supplementalAddress)) {
                n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "BT");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, supplementalAddress);
                if (Boolean.TRUE.equals(isSap)) {
                    n1Segment.setElementValue(5, "");
                    n1Segment.setElementValue(6, "TO");

                }

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
            }
        }
    }

    private void fillLxN1SignalCodeLogicPart2(X12Document doc,
                                              String signalCode,
                                              String docNumber6,
                                              String supplementalAddress,
                                              boolean isSap) {
        if (!StringUtil.isBlankOrNull(signalCode)) {
            if (signalCode.equalsIgnoreCase("A") && Boolean.FALSE.equals(isSap)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "BS");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, docNumber6);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
            } else if (signalCode.equalsIgnoreCase("K") && Boolean.FALSE.equals(isSap)) {
                X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                n1Segment.setElementValue(1, "BS");
                n1Segment.setElementValue(2, "");
                n1Segment.setElementValue(3, "10");
                n1Segment.setElementValue(4, supplementalAddress);

                n1Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n1Segment);
            }
        }
    }

    private void fillLxN1MedaiStatusCodeFGPZ(X12Document doc,
                                             String mediaStatusCode,
                                             String supplementalAddress,
                                             boolean isSap) {
        if (!StringUtil.isBlankOrNull(mediaStatusCode)) {
            switch (mediaStatusCode) {
                case "F":
                case "G":
                case "P":
                case "Z":
                    if (!StringUtil.isBlankOrNull(supplementalAddress)) {
                        X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
                        n1Segment.setElementValue(1, "Z1");
                        n1Segment.setElementValue(2, "");
                        n1Segment.setElementValue(3, "10");
                        n1Segment.setElementValue(4, supplementalAddress);
                        if (Boolean.TRUE.equals(isSap)) {
                            n1Segment.setElementValue(5, "");
                            n1Segment.setElementValue(6, "TO");

                        }

                        n1Segment.removeTrailingEmptyDataElements();
                        doc.addSegment(n1Segment);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void fillFa1Segment(X12Document doc,
                                RequisitionTranslationInfo translationInfo,
                                TranslationErrorUtility errorUtility) {
        String milServiceId = translationInfo.record100.militaryServiceId;
        if (!StringUtil.isBlankOrNull(milServiceId)) {
            if (StringUtil.safeEqualsIgnoreCase(milServiceId, "DA") && Boolean.TRUE.equals(translationInfo.isSap)) {
                milServiceId = "DF";
            }

            String convertedId = militaryServiceManager.convertMilitaryServiceCode(milServiceId);
            X12Segment fa1Segment = x12DocumentManager.createSegment(EdiConstants.FA1_SEGMENT);
            fa1Segment.setElementValue(1, convertedId);
            fa1Segment.setElementValue(2, "D340");

            fa1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(fa1Segment);
            ediValidationManager.validateFa1Segment(fa1Segment, errorUtility);
        }
    }

    private void fillFa2Segment(X12Document doc,
                                RequisitionTranslationLineItem lineItem,
                                TranslationErrorUtility errorUtility) {
        X12Segment fa2Segment = x12DocumentManager.createSegment(EdiConstants.FA2_SEGMENT);
        fa2Segment.setElementValue(1, "B5");
        fa2Segment.setElementValue(2, lineItem.record225.fundCode);

        fa2Segment.removeTrailingEmptyDataElements();
        doc.addSegment(fa2Segment);
        ediValidationManager.validateFa2Segment(fa2Segment, errorUtility);
    }
}