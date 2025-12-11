package logicole.servers.communications.business.translation.managers.outbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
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
import java.util.Objects;

@ApplicationScoped
public class PurchaseOrderChangeRequestEdi860Manager extends BaseManager {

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

    public LowLevelOutboundTranslationResponse translatePurchaseOrderChangeRequest(String dataElementSeparator,
                                                                                   String componentElementSeparator, String segmentTerminator, PurchaseOrderTranslationInfo translateInfo) {

        X12Document doc = x12DocumentManager.createX12Document(EdiConstants.DOCUMENT_TYPE_860,
                segmentTerminator, dataElementSeparator, componentElementSeparator);

        TranslationErrorUtility errorUtility = TranslationErrorUtility.build();

        ediEnvelopeManager.fillIsaSegment(doc, translateInfo);
        ediEnvelopeManager.fillGsSegment(doc, "PC", translateInfo);
        ediEnvelopeManager.fillStSegment(doc, EdiConstants.DOCUMENT_TYPE_860);

        fillBchSegment(doc, translateInfo, errorUtility);
        fillN9Segments(doc, translateInfo, errorUtility);
        fillN1Segments(doc, translateInfo, errorUtility);
        fillPurchaseOrderChangeInformation(doc, translateInfo, errorUtility);
        fillCttSegment(doc);

        ediEnvelopeManager.fillSESegment(doc);
        ediEnvelopeManager.fillGESegment(doc, translateInfo);
        ediEnvelopeManager.fillIEASegment(doc, translateInfo);

        LowLevelOutboundTranslationResponse response = new LowLevelOutboundTranslationResponse();
        response.x12Document = doc;
        response.translationErrors = errorUtility.getTranslationErrors();
        return response;
    }

    private void fillBchSegment(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        X12Segment bchSegment = x12DocumentManager.createSegment(EdiConstants.BCH_SEGMENT);
        bchSegment.setElementValue(1, "00");
        bchSegment.setElementValue(2, "CC");
        String contractNumber = translateInfo.record110.contractNumber;
        bchSegment.setElementValue(3, contractNumber);
        String callNumber = translateInfo.record110.callNumber;
        bchSegment.setElementValue(4, callNumber);
        bchSegment.setElementValue(5, "");

        if (Objects.nonNull(translateInfo.record110.transactionDate)) {
            String orderDateStr = translateInfo.record110.transactionDate;
            bchSegment.setElementValue(6, orderDateStr);
        } else {
            bchSegment.setElementValue(6, "");
        }

        bchSegment.setElementValue(7, "");
        bchSegment.setElementValue(8, "");
        bchSegment.setElementValue(9, "");
        bchSegment.setElementValue(10, "");
        bchSegment.setElementValue(11, "");
        bchSegment.setElementValue(12, "");
        bchSegment.setElementValue(13, "");
        bchSegment.setElementValue(14, "AC");
        bchSegment.setElementValue(15, "KH");
        bchSegment.removeTrailingEmptyDataElements();
        doc.addSegment(bchSegment);
        ediValidationManager.validateBchSegment(bchSegment, errorUtility);
    }

    private void fillN9Segments(X12Document doc,
                                PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        // N9	01	Reference Identification Qualifier	CR	If <100:Customer_Org_ID_DODAAC>																
        // N9	02	Reference Identification	<100:Customer_Org_ID_DODAAC>	If <100:Customer_Org_ID_DODAAC>	100:Customer_Org_ID_DODAAC	6														
        // N9	01	Reference Identification Qualifier	WF	If <110:Delivery_Method_Type_Code>																
        // N9	02	Reference Identification	<110:Delivery_Method_Type_Code>	Change if DRA|NUA|USA to DRS|NUS|USE (OBE)	110:Delivery_Method_Type_Code	3														

        String custOrgId = translateInfo.record100.customerOrgId;
        if (!StringUtil.isBlankOrNull(custOrgId)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "CR");
            n9Segment.setElementValue(2, custOrgId);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }

        String deliveryMethodTypeCode = translateInfo.record110.deliveryMethodTypeCode;
        if (!StringUtil.isBlankOrNull(deliveryMethodTypeCode)) {
            X12Segment n9Segment = x12DocumentManager.createSegment(EdiConstants.N9_SEGMENT);
            n9Segment.setElementValue(1, "WF");
            String refId = convertDeliveryMethodTypeCode(deliveryMethodTypeCode);
            n9Segment.setElementValue(2, refId);

            n9Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n9Segment);
            ediValidationManager.validateN9Segment(n9Segment, errorUtility);
        }
    }

    private void fillN1Segments(X12Document doc, PurchaseOrderTranslationInfo translateInfo,
                                TranslationErrorUtility errorUtility) {
        String partnerId = translateInfo.record112.partnerId;
        if (!StringUtil.isBlankOrNull(partnerId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "SE");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "1");
            n1Segment.setElementValue(4, partnerId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
        String dmlssAppId = translateInfo.record112.dmlssAppId;
        if (!StringUtil.isBlankOrNull(dmlssAppId)) {
            X12Segment n1Segment = x12DocumentManager.createSegment(EdiConstants.N1_SEGMENT);
            n1Segment.setElementValue(1, "BY");
            n1Segment.setElementValue(2, "");
            n1Segment.setElementValue(3, "1");
            n1Segment.setElementValue(4, dmlssAppId);

            n1Segment.removeTrailingEmptyDataElements();
            doc.addSegment(n1Segment);
            ediValidationManager.validateN1Segment(n1Segment, errorUtility);
        }
    }

    private void fillPurchaseOrderChangeInformation(X12Document doc,
                                                    PurchaseOrderTranslationInfo translateInfo,
                                                    TranslationErrorUtility errorUtility) {
        for (int i = 0; i < translateInfo.lineItems.size(); i++) {
            PurchaseOrderTranslationLineItem lineItem = translateInfo.lineItems.get(i);
            fillPOCSegment(lineItem, doc, errorUtility);
        }
    }

    private void fillCttSegment(X12Document doc) {
        String numPOCSegments = Integer.toString(doc.findSegmentsBySegmentId(EdiConstants.POC_SEGMENT).size());
        X12Segment cttSegment = x12DocumentManager.createSegment(EdiConstants.CTT_SEGMENT);
        cttSegment.setElementValue(1, numPOCSegments);
        cttSegment.removeTrailingEmptyDataElements();
        doc.addSegment(cttSegment);
    }

    private void fillPOCSegment(PurchaseOrderTranslationLineItem lineItem,
                                X12Document doc,
                                TranslationErrorUtility errorUtility) {
// POC	01	Assigned Identification	<200:CLIN_-_Control_Line_Item_Number>	There is no check for missing CLINS in this map.	200:CLIN_-_Control_Line_Item_Number
// POC	02	Change or Response Type Code	QD		
// POC	03	Quantity Ordered	<200:Quantity>	convert the string value into a "number"	200:Quantity
// POC	04	Quantity Left to Receive	0		
// POC	05	Unit or Basis for Measurement Code	<200:Unit_of_Purchase_Code>	Transform from DOD UOM to ANSI UOM	200:Unit_of_Purchase_Code
// POC	08	Product/Service ID Qualifier	<200:Type_Item_ID>	Transform the source value (internal value-map) into the ANSI ID value	200:Type_Item_ID
// POC	09	Product/Service ID	<200:Vendor_Item_Number>		200:Vendor_Item_Number
        X12Segment pocSegment = x12DocumentManager.createSegment(EdiConstants.POC_SEGMENT);
        pocSegment.setElementValue(1, lineItem.record200.controlLineItemNumber);
        pocSegment.setElementValue(2, "QD");
        String qty = lineItem.record200.dueInQuantity;
        pocSegment.setElementValue(3, qty);
        pocSegment.setElementValue(4, "0");
        String unitOfPurchaseCode = lineItem.record200.unitOfPurchaseCode;
        String ansiUom = unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(unitOfPurchaseCode);
        pocSegment.setElementValue(5, ansiUom);
        pocSegment.setElementValue(6, "");
        pocSegment.setElementValue(7, "");
        String dodTypeItemId = lineItem.record200.typeItemId;
        String ansiIdValue = typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(dodTypeItemId);
        pocSegment.setElementValue(8, ansiIdValue);
        pocSegment.setElementValue(9, lineItem.record200.vendorItemNumber);

        pocSegment.removeTrailingEmptyDataElements();
        doc.addSegment(pocSegment);
        ediValidationManager.validatePocSegment(pocSegment, errorUtility);
    }

    private String convertDeliveryMethodTypeCode(String deliveryMethodTypeCode) {
        String refId = deliveryMethodTypeCode;
        switch (deliveryMethodTypeCode) {
            case "DRA":
                refId = "DRS";
                break;
            case "NUA":
                refId = "NUS";
                break;
            case "USA":
                refId = "USE";
                break;
            default:
                break;
        }
        return refId;
    }
}
