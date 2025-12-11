package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.EntityGlobalLocationNumberManager;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationLineItem;
import logicole.servers.communications.business.translation.utility.*;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

@ApplicationScoped
public class PurchaseOrderEdi850Manager extends BaseManager {
    @Inject
    private X12DocumentManager x12DocumentManager;
    @Inject
    private X12DateProcessor x12DateProcessor;
    @Inject
    private TypeItemIdManager typeItemIdManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private EdiEnvelopeManager ediEnvelopeManager;
    @Inject
    private EdiValidationManager ediValidationManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;

    public LowLevelOutboundTranslationResponse translatePurchaseOrder(String dataElementSeparator,
                                              String componentElementSeparator,
                                              String segmentTerminator,
                                              PurchaseOrderTranslationInfo translateInfo) {
        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_850,
                segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        ediEnvelopeManager.fillIsaSegment(doc, translateInfo);
        ediEnvelopeManager.fillGsSegment(doc, "PO", translateInfo);
        ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_850);
        fillBegSegment(doc, translateInfo, errorUtility);
        fillRefSegment(doc, translateInfo, errorUtility);
        fillDtmSegment(doc, translateInfo, errorUtility);
        fillN9Segments(doc, translateInfo, errorUtility);
        fillN1Segments(doc, translateInfo, errorUtility);

        fillPurchaseOrderInformation(doc, translateInfo, errorUtility);
        fillCTTSegment(doc);

        ediEnvelopeManager.fillSESegment(doc);
        ediEnvelopeManager.fillGESegment(doc, translateInfo);
        ediEnvelopeManager.fillIEASegment(doc, translateInfo);

        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();
        return response;
    }

    private void fillBegSegment(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment begSegment = x12DocumentManager.createSegment(EdiConstants.BEG_SEGMENT);
        begSegment.setElementValue(1, "00");
        begSegment.setElementValue(2, "RL");

        String contractNumber = translateInfo.record110.contractNumber;
        if (!StringUtil.isEmptyOrNull(contractNumber)) {
            begSegment.setElementValue(3, contractNumber);
        } else {
            begSegment.setElementValue(3, "");
        }
        String callNumber = translateInfo.record110.callNumber;
        if (!StringUtil.isEmptyOrNull(callNumber)) {
            begSegment.setElementValue(4, callNumber);
        } else {
            begSegment.setElementValue(4, "");
        }

        begSegment.setElementValue(5, x12DateProcessor.getEightDigitX12DateValue());
        begSegment.setElementValue(6, "");
        begSegment.setElementValue(7, "AC");
        begSegment.setElementValue(8, "");
        begSegment.setElementValue(9, "");
        begSegment.setElementValue(10, "");
        begSegment.setElementValue(11, "");

        String pvCreditIndicator = translateInfo.record110.primeVendorCreditIndicator;
        if (!StringUtil.isEmptyOrNull(pvCreditIndicator)) {
            if (pvCreditIndicator.equalsIgnoreCase("Y")) {
                begSegment.setElementValue(12, "RA");
            } else if (pvCreditIndicator.equalsIgnoreCase("E")) {
                begSegment.setElementValue(12, "34");
            }
        }

        begSegment.removeTrailingEmptyDataElements();
        doc.addSegment(begSegment);
        ediValidationManager.validateBegSegment(begSegment, errorUtility);
    }

    private void fillRefSegment(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        String tpCode = translateInfo.record100.tradingPartnerCode;
        if (ediEnvelopeManager.isBsm850TradingPartner(tpCode)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "1V");
            refSegment.setElementValue(2, "Z");
            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }

        String holdingIndicator = translateInfo.record110.holdingIndicator;
        if (!StringUtil.isBlankOrNull(holdingIndicator)) {
            X12Segment refSegment = x12DocumentManager.createSegment(EdiConstants.REF_SEGMENT);
            refSegment.setElementValue(1, "SU");
            refSegment.setElementValue(2, "900");
            refSegment.removeTrailingEmptyDataElements();
            doc.addSegment(refSegment);
            ediValidationManager.validateRefSegment(refSegment, errorUtility);
        }
    }

    private void fillDtmSegment(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        String requiredDeliveryDate = translateInfo.record170.requiredDeliveryDate;
        if (!StringUtil.isBlankOrNull(requiredDeliveryDate)) {
            X12Segment dtmSegment = x12DocumentManager.createSegment(EdiConstants.DTM_SEGMENT);
            dtmSegment.setElementValue(1, "106");
            dtmSegment.setElementValue(2, requiredDeliveryDate);
            dtmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(dtmSegment);
            ediValidationManager.validateDtmSegment(dtmSegment, errorUtility);
        }
    }

    private void fillN9Segments(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {

        String customerOrgId = translateInfo.record100.customerOrgId;
        X12Segment n9Segment;
        if (!StringUtil.isBlankOrNull(customerOrgId)) {
            n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 1, "CR");
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 2, customerOrgId);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        String deliveryMethodTypeCode = translateInfo.record110.deliveryMethodTypeCode;
        if (!StringUtil.isBlankOrNull(deliveryMethodTypeCode)) {
            deliveryMethodTypeCode = adjustDeliveryMethodTypeCode(deliveryMethodTypeCode);
            n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 1, "WF");
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 2, deliveryMethodTypeCode);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        String projectCode = translateInfo.record110.projectCode;
        if (!StringUtil.isBlankOrNull(projectCode)) {
            n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 1, "P4");
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 2, projectCode);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
        
        String fundCode = translateInfo.record175.fundCode;
        if (!StringUtil.isBlankOrNull(fundCode)) {
            n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 1, "FU");
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 2, fundCode);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        String tpCode = translateInfo.record100.tradingPartnerCode;
        if (isCii850(tpCode)) {
            n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 1, "D1");
            String abbrevCallNumber = translateInfo.record110.callNumber;
            if ((!StringUtil.isBlankOrNull(abbrevCallNumber)) && (abbrevCallNumber.trim().length() > 4)) {
                int endIndex = abbrevCallNumber.trim().length();
                int beginIndex = endIndex - 4;
                abbrevCallNumber = abbrevCallNumber.substring(beginIndex, endIndex);
            }
            n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 2, x12DateProcessor.getTwoDigitX12DateValue() +
                                                                    "X00" + 
                                                                     abbrevCallNumber);
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        if (Objects.nonNull(translateInfo.record165)) {
            String purchaseCardNumber = translateInfo.record165.purchaseCardNumber;
            if (!StringUtil.isBlankOrNull(purchaseCardNumber)) {
                n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
                n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 1, "PSM");
                n9Segment.setElementValue(EdiConstants.N9_SEGMENT, 2, purchaseCardNumber);
                n9Segment.removeTrailingEmptyDataElements();
                doc.addSegment(n9Segment);
                ediValidationManager.validateN9Segment(n9Segment, errorUtility);
            }
        }
    }

    private void fillN1Segments(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment n1Segment;

        String partnerId = translateInfo.record112.partnerId;
        String tpCode = translateInfo.record100.tradingPartnerCode;
        if (!StringUtil.isBlankOrNull(partnerId)) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "SE");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "1");

            if (ediEnvelopeManager.isBsm850TradingPartner(tpCode)) {
                String pvCode = translateInfo.record110.primeVendorCode;
                EntityGlobalLocationNumber eGln = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(pvCode);
                String duns;

                if (Boolean.TRUE.equals(translateInfo.isSap)) {
                    duns = eGln.duns;
                } else {
                    duns = eGln.globalLocationNumber;
                }

                n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, duns);
            } else {
                n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, partnerId);
            }

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        String dmlssId = translateInfo.record112.dmlssId;
        if (!StringUtil.isBlankOrNull(dmlssId)) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "BY");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "1");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, translateInfo.record112.dmlssAppId);
            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        String dfasDocumentNumber = translateInfo.record110.dfasDocumentNumber;
        String signalCode = translateInfo.record175.signalCode;
        if ((!StringUtil.isBlankOrNull(dfasDocumentNumber)) && (isSignalCodeAorJ(signalCode))) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "BT");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "10");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, dfasDocumentNumber.substring(0, 6));
            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        String supplementaryAddress = translateInfo.record175.supplementaryAddress;
        if ((!StringUtil.isBlankOrNull(supplementaryAddress)) && (isSignalCodeBorK(signalCode))) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "BT");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "10");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, supplementaryAddress);
            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        if ((!StringUtil.isBlankOrNull(dfasDocumentNumber)) && (isSignalCodeAorBorCorD(signalCode))) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "ST");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "10");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, dfasDocumentNumber.substring(0, 6));
            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        if ((!StringUtil.isBlankOrNull(supplementaryAddress)) && (isSignalCodeJorKorLorM(signalCode))) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "ST");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "10");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, supplementaryAddress);
            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }

        String deaNumber = translateInfo.record110.deaNumber;

        if ((isCii850(tpCode)) && (!StringUtil.isBlankOrNull(deaNumber))) {
            n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 1, "ST");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 2, "");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 3, "11");
            n1Segment.setElementValue(EdiConstants.N1_SEGMENT, 4, deaNumber);
            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillPurchaseOrderInformation(X12Document doc, 
                                              PurchaseOrderTranslationInfo translateInfo,
                                              TranslationErrorUtility errorUtility) {
        if (Objects.isNull(translateInfo.lineItems) || translateInfo.lineItems.isEmpty()) {
            String poti;
            try {
                poti = jsonUtil.serialize(translateInfo);
            } catch (IOException e) {
                poti = null;
            }
            errorUtility.addTranslationError("There are no order items for this order.",
                "Document",
                "Order Items",
                poti);
        } else {
            for (int i = 0; i < translateInfo.lineItems.size(); i++) {
                PurchaseOrderTranslationLineItem lineItem = translateInfo.lineItems.get(i);
                fillPO1Segment(lineItem, i, doc, errorUtility);
                fillPO3Segment(lineItem, doc, errorUtility);
                fillPidSegment(lineItem, doc, translateInfo, errorUtility);
                fillPO4Segment(lineItem, doc, translateInfo, errorUtility);
                fillN9Segments(lineItem, doc, translateInfo, errorUtility);
                fillLMSegment(lineItem, doc);
                fillLQSegment(lineItem, doc, errorUtility);
            }
        }
    }

    private void fillPO1Segment(PurchaseOrderTranslationLineItem lineItem,
                                int lineItemNumber,
                                X12Document doc,
                                TranslationErrorUtility errorUtility) {
        X12Segment po1Segment = x12DocumentManager.createSegment(EdiConstants.PO1_SEGMENT);
        if (StringUtil.isBlankOrNull(lineItem.record200.controlLineItemNumber)) {
            errorUtility.addTranslationError("Missing Control Line Item Number (CLIN).",
                                    "Record 200 Line " + lineItemNumber,
                                    lineItem.record200.controlLineItemNumber,
                                    lineItem.record200.serializeToJson());
            return;
        }
        po1Segment.setElementValue(1, lineItem.record200.controlLineItemNumber);
        po1Segment.setElementValue(2, lineItem.record200.dueInQuantity);

        String unitOfPurchaseCode = lineItem.record200.unitOfPurchaseCode;
        String ansiUom = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(unitOfPurchaseCode);
        po1Segment.setElementValue(3, ansiUom);
        String formattedPrice = removeLeadingAndTrailingZeroes(lineItem.record200.unitOfPurchasePrice);
        po1Segment.setElementValue(4, formattedPrice);
        po1Segment.setElementValue(5, "");
        String dodTypeItemId = lineItem.record200.typeItemId;
        String ansiIdValue = typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(dodTypeItemId);
        po1Segment.setElementValue(6, ansiIdValue);
        String formattedItemNumber = lineItem.record200.vendorItemNumber.trim();
        po1Segment.setElementValue(7, formattedItemNumber);

        po1Segment.removeTrailingEmptyDataElements();
        doc.addSegment(po1Segment);
        ediValidationManager.validatePo1Segment(po1Segment, errorUtility);
    }

    private void fillPO3Segment(PurchaseOrderTranslationLineItem lineItem,
                                X12Document doc,
                                TranslationErrorUtility errorUtility) {
        String contractTypeCode = lineItem.record200.contractTypeCode;
        if (!StringUtil.isBlankOrNull(contractTypeCode)) {
            X12Segment po3Segment = x12DocumentManager.createSegment(EdiConstants.PO3_SEGMENT);

            po3Segment.setElementValue(1, "QP");
            po3Segment.setElementValue(2, "");
            po3Segment.setElementValue(3, contractTypeCode);
            po3Segment.setElementValue(4, "");
            po3Segment.setElementValue(5, "");
            String qty = lineItem.record200.dueInQuantity;
            po3Segment.setElementValue(6, qty);
            String unitOfPurchaseCode = lineItem.record200.unitOfPurchaseCode;
            String ansiUom = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(unitOfPurchaseCode);
            po3Segment.setElementValue(7, ansiUom);
            po3Segment.setElementValue(8, "");
    
            po3Segment.removeTrailingEmptyDataElements();
            doc.addSegment(po3Segment);
            ediValidationManager.validatePo3Segment(po3Segment, errorUtility);
        }
    }

    private void fillPidSegment(PurchaseOrderTranslationLineItem lineItem,
                                X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        
        String shortItemDescription = lineItem.record200.shortItemDescription;
        if ((isCii850(translateInfo.record100.tradingPartnerCode)) &&
            (!StringUtil.isBlankOrNull(shortItemDescription))) {
            X12Segment pidSegment = x12DocumentManager.createSegment(EdiConstants.PID_SEGMENT);
            pidSegment.setElementValue(1, "F");
            pidSegment.setElementValue(2, "");
            pidSegment.setElementValue(3, "");
            pidSegment.setElementValue(4, "");
            pidSegment.setElementValue(5, shortItemDescription);
            pidSegment.removeTrailingEmptyDataElements();
            doc.addSegment(pidSegment);
            ediValidationManager.validatePidSegment(pidSegment, errorUtility);
        }
    }

    private void fillPO4Segment(PurchaseOrderTranslationLineItem lineItem, X12Document doc,
            PurchaseOrderTranslationInfo translateInfo, TranslationErrorUtility errorUtility) {

        if (isCii850(translateInfo.record100.tradingPartnerCode)) {
            String packQty = lineItem.record205.packQuantity;
            String baseUomQuantity = lineItem.record205.baseUnitOfMeasureQuantity;
            String baseUomCode = lineItem.record205.baseUnitOfMeasureCode;

            if ((!StringUtil.isBlankOrNull(packQty)) || 
                (!StringUtil.isBlankOrNull(baseUomQuantity)) ||
                (!StringUtil.isBlankOrNull(baseUomCode))) {
                X12Segment po4Segment = x12DocumentManager.createSegment(EdiConstants.PO4_SEGMENT);
                if (!StringUtil.isBlankOrNull(packQty)) {
                    po4Segment.setElementValue(EdiConstants.PO4_SEGMENT, 1, packQty);
                } else {
                    po4Segment.setElementValue(EdiConstants.PO4_SEGMENT, 1, "");
                }
                if (!StringUtil.isBlankOrNull(baseUomQuantity)) {
                    po4Segment.setElementValue(EdiConstants.PO4_SEGMENT, 2, baseUomQuantity);
                } else {
                    po4Segment.setElementValue(EdiConstants.PO4_SEGMENT, 2, "");
                }
                if (!StringUtil.isBlankOrNull(baseUomCode)) {
                    String ansiUomCode = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(baseUomCode);
                    po4Segment.setElementValue(EdiConstants.PO4_SEGMENT, 3, ansiUomCode);
                } else {
                    po4Segment.setElementValue(EdiConstants.PO4_SEGMENT, 3, "");
                }

                po4Segment.removeTrailingEmptyDataElements();
                doc.addSegment(po4Segment);
                ediValidationManager.validatePo4Segment(po4Segment, errorUtility);
            }
        }
    }

    private void fillN9Segments(PurchaseOrderTranslationLineItem lineItem,
                                X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        String dapaNumber = lineItem.record200.dapaNumber;
        if (!StringUtil.isBlankOrNull(dapaNumber)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "PL");
            n9Segment.setElementValue(2, dapaNumber.replace("-", ""));
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        String militaryServiceId = translateInfo.record100.militaryServiceId;
        String documentNumber = lineItem.record200.documentNumber;
        if ((isAirForce(militaryServiceId) || (isNavy(militaryServiceId))) &&
            (!StringUtil.isBlankOrNull(documentNumber))) {
            processN9DocumentNumber(documentNumber, doc, errorUtility);
        }

        if ((militaryServiceId.equalsIgnoreCase("DA")) &&
            (!StringUtil.isBlankOrNull(documentNumber))) {
            processN9DocumentNumber(documentNumber, doc, errorUtility);
        }

        String itemId = lineItem.record205.itemId;
        if (!StringUtil.isBlankOrNull(itemId)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "CH");
            n9Segment.setElementValue(2, itemId.trim());
            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void processN9DocumentNumber(String documentNumber,
                                         X12Document doc,
                                         TranslationErrorUtility errorUtility) {
        X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
        n9Segment.setElementValue(1, "RQ");
        n9Segment.setElementValue(2, documentNumber.trim());
        n9Segment.removeTrailingEmptyDataElements();
        doc.addSegment(n9Segment);
        ediValidationManager.validateN9Segment(n9Segment, errorUtility);
    }

    private void fillLMSegment(PurchaseOrderTranslationLineItem lineItem, X12Document doc) {
        String adviceCode = lineItem.record200.adviceCode;
        if ((!StringUtil.isBlankOrNull(adviceCode)) && (adviceCode.equalsIgnoreCase("2G"))) {
            X12Segment lmSegment = x12DocumentManager.createSegment(EdiConstants.LM_SEGMENT);
            lmSegment.setElementValue(1, "DF");
            lmSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lmSegment);
        }
    }

    private void fillLQSegment(PurchaseOrderTranslationLineItem lineItem,
                               X12Document doc,
                               TranslationErrorUtility errorUtility) {
        String adviceCode = lineItem.record200.adviceCode;
        if ((!StringUtil.isBlankOrNull(adviceCode)) && (adviceCode.equalsIgnoreCase("2G"))) {
            X12Segment lqSegment = x12DocumentManager.createSegment(EdiConstants.LQ_SEGMENT);
            lqSegment.setElementValue(1, "80");
            lqSegment.setElementValue(2, adviceCode);
            lqSegment.removeTrailingEmptyDataElements();
            doc.addSegment(lqSegment);
            ediValidationManager.validateLqSegment(lqSegment, errorUtility);
        }
    }

    private void fillCTTSegment(X12Document doc) {
        String numPO1Segments = Integer.toString(doc.findSegmentsBySegmentId(EdiConstants.PO1_SEGMENT).size());
        X12Segment cttSegment = x12DocumentManager.createSegment(EdiConstants.CTT_SEGMENT);
        cttSegment.setElementValue(1, numPO1Segments);
        cttSegment.removeTrailingEmptyDataElements();
        doc.addSegment(cttSegment);
    }

    private boolean isSignalCodeAorJ(String signalCode) {
        return ((Objects.nonNull(signalCode)) && ((signalCode.equalsIgnoreCase("A")) ||
                (signalCode.equalsIgnoreCase("J"))));
    }

    private boolean isSignalCodeBorK(String signalCode) {
        return ((Objects.nonNull(signalCode)) && ((signalCode.equalsIgnoreCase("B")) ||
                (signalCode.equalsIgnoreCase("K"))));
    }

    private boolean isSignalCodeAorBorCorD(String signalCode) {
        return ((Objects.nonNull(signalCode)) &&
                ((signalCode.equalsIgnoreCase("A")) ||
                 (signalCode.equalsIgnoreCase("B")) ||
                 (signalCode.equalsIgnoreCase("C")) ||
                 (signalCode.equalsIgnoreCase("D"))));
    }

    private boolean isSignalCodeJorKorLorM(String signalCode) {
        return ((Objects.nonNull(signalCode)) &&
                ((signalCode.equalsIgnoreCase("J")) ||
                 (signalCode.equalsIgnoreCase("K")) ||
                 (signalCode.equalsIgnoreCase("L")) ||
                 (signalCode.equalsIgnoreCase("M"))));
    }


    private boolean isCii850(String tradingPartnerCode) {
        return ((!StringUtil.isBlankOrNull(tradingPartnerCode)) &&
                (StringUtil.safeToUppercase(tradingPartnerCode).startsWith("CII")));
    }

    private String adjustDeliveryMethodTypeCode(String deliveryMethodTypeCode) {
        if (Objects.nonNull(deliveryMethodTypeCode)) {
            switch (StringUtil.safeToUppercase(deliveryMethodTypeCode)) {
                case "DRA":
                    deliveryMethodTypeCode = "DRS";
                    break;
                case "NUA":
                    deliveryMethodTypeCode = "NUS";
                    break;
                case "USA":
                    deliveryMethodTypeCode = "USE";
                    break;
                default:
                    break;
            }
        }
        return deliveryMethodTypeCode;
    }

    private boolean isAirForce(String militaryServiceId) {
        return ((!StringUtil.isBlankOrNull(militaryServiceId)) &&
                (militaryServiceId.equalsIgnoreCase("AF")));
    }

    private boolean isNavy(String militaryServiceId) {
        return ((!StringUtil.isBlankOrNull(militaryServiceId)) &&
                (militaryServiceId.equalsIgnoreCase("DN")));
    }


    private String removeLeadingAndTrailingZeroes(String decimalString) {
        if (StringUtil.isBlankOrNull(decimalString)) {
            decimalString = "0";
        } else {
            decimalString = decimalString.trim();
        }

        decimalString = decimalString.replaceAll("^0+", "");
        decimalString = decimalString.replaceAll("0+$", "");

        if (decimalString.endsWith(".")) {
            decimalString = decimalString.replaceAll("\\.$", "");
        }

        if (decimalString.length() == 0 || StringUtil.safeEquals(decimalString, ".")) {
            decimalString = "0";
        }

        return decimalString;
    }
}
