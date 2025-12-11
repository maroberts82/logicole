package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.finance.FinanceObject;
import logicole.common.datamodels.communications.finance.FinanceObjectLineItem;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.finance.output.Obligations;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

@ApplicationScoped
public class FinanceTranslationManager extends BaseManager {
    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private CommunicationsResponseManager communicationsResponseManager;
    @Inject
    private CommunicationsTranslationManager communicationsTranslationManager;
    @Inject
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Inject
    private FinanceObjectManager financeObjectManager;
    @Inject
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Inject
    private X12TranslationManager x12TranslationManager;

    public synchronized ObligationSubmitRequest translateObligation821(ObligationSubmitRequest obligationRequest) {
        obligationRequest.financeObject = getObligationTranslationInfoFromObligation(obligationRequest);
        return translateCommonObligation(obligationRequest);
    }

    public FinanceObject getObligationTranslationInfoFromObligation(ObligationSubmitRequest obligationRequest) {
        obligationRequest.financeObject.componentElementSeparator = obligationRequest.componentElementSeparator;
        obligationRequest.financeObject.dataElementSeparator = obligationRequest.dataElementSeparator;
        obligationRequest.financeObject.segmentTerminator = obligationRequest.segmentTerminator;
        obligationRequest.financeObject.testIndicator = determineTestIndicator();

        obligationRequest.financeObject.blockNumber = obligationRequest.obligations.batchIdentifier;
        obligationRequest.financeObject.lcViewNodeId = obligationRequest.obligations.managedByNodeRef.nodeIdentifier;
        obligationRequest.financeObject.milServiceId = obligationRequest.obligations.milServiceId;

        setPartnerAndSellerDuns(obligationRequest.obligations, obligationRequest.financeObject);

        obligationRequest.financeObject.transactionDate = obligationRequest.obligations.createdDate;
        obligationRequest.financeObject.currentFiscalYear = obligationRequest.obligations.fiscalYear;
        obligationRequest.financeObject.blockNumber = obligationRequest.obligations.batchIdentifier;
        obligationRequest.financeObject.recordCount = Integer.toString(obligationRequest.obligations.obligations.size());

        obligationRequest.financeObject.financeObjectLineItems = new ArrayList<>();
        obligationRequest.obligations.obligations.forEach(
                obligation -> {
                    FinanceObjectLineItem lineItem = new FinanceObjectLineItem();
                    lineItem.totalPrice = obligation.totalAmount.getBigDecimalVal();
                    lineItem.customerReversalIndicator = Boolean.TRUE.equals(obligation.isDebit) ? "N" : "R";
                    lineItem.transactionDate = obligation.createdDate;
                    lineItem.vendorItemNumber = obligation.enterpriseProductIdentifier;
                    lineItem.longItemDescription = obligation.longItemDescription;
                    lineItem.documentNumber = obligation.documentIdentifier;
                    lineItem.organizationId = obligation.buyerRef.currentNodeRef.nodeIdentifier;
                    lineItem.contractNumber = obligation.contractIdentifier;
                    lineItem.longCallNumber = "";
                    lineItem.sourceOfSupplyTypeCode = obligation.sellerType;
                    lineItem.transactionCode = obligation.businessEventType;
                    lineItem.elementOfResourceCode = obligation.commodityCode;
                    lineItem.expenseCenter = obligation.fundingNodeChildName;
                    lineItem.accountingRequirementsCode = "1";
                    lineItem.financialCode = obligation.fundingSourceRef.sloa.fundCode;
                    lineItem.wrmCode = "";
                    lineItem.sourceOfSupplyCode = "";
                    lineItem.refundCode = "R";
                    lineItem.suffixCode = "";
                    lineItem.stratTypeCode = "OPR";
                    lineItem.projectCenter = obligation.fundingNodeRef.name;
                    lineItem.adviceCode = "";
                    lineItem.commodityClassName = obligation.commodityClassName;
                    lineItem.premiumTransportationCode = "";
                    lineItem.purchaseOrderNumber = "";
                    lineItem.amFundField = "";
                    lineItem.oldUnitPrice = BigDecimal.valueOf(0.0);
                    lineItem.dueInQuantity = obligation.quantity;
                    lineItem.unitOfPurchaseCode = obligation.packageUnit;

                    obligationRequest.financeObject.financeObjectLineItems.add(lineItem);
                }
        );

        return obligationRequest.financeObject;
    }

    public String determineTestIndicator() {
        return Boolean.TRUE.equals(transmitPropertyCommunicationsDao.getTransmitPropertyRecord().daasProperties.x12TestIndicator)
                ? "T"
                : "P";
    }

    public void setPartnerAndSellerDuns(Obligations obligations, FinanceObject financeObject) {
        String entityPostfix = StringUtil.safeEqualsIgnoreCase(obligations.financialSystemRef.name, "SMAS") ? "F" : "P";
        EntityGlobalLocationNumber partnerEntity = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(financeObject.systemId + financeObject.docType + entityPostfix);
        EntityGlobalLocationNumber senderEntity = entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByEntityIdentifier(financeObject.lcViewNodeId);

        financeObject.partnerId = financeObject.lcViewNodeId;
        financeObject.partnerTypeId = partnerEntity.glnTypeId;
        financeObject.partnerAppId = partnerEntity.globalLocationNumber;
        financeObject.senderId = senderEntity.globalLocationNumber;
        financeObject.senderTypeId = senderEntity.glnTypeId;
        financeObject.senderAppId = financeObject.senderId;
    }

    public synchronized ObligationSubmitRequest translateCommonObligation(ObligationSubmitRequest obligationSubmitRequest) {
        LowLevelOutboundTranslationResponse translationResponse;

        switch (obligationSubmitRequest.financeObject.docType) {
            case EdiConstants.DOCUMENT_TYPE_821:
                translationResponse = translateObligationEdi(obligationSubmitRequest.financeObject);
                obligationSubmitRequest = processEdiObligationRequest(obligationSubmitRequest, translationResponse);
                break;
            default:
                translationResponse = null;
                obligationSubmitRequest = processEdiObligationRequest(obligationSubmitRequest, translationResponse);
        }

        return obligationSubmitRequest;
    }

    public synchronized LowLevelOutboundTranslationResponse translateObligationEdi(FinanceObject financeObject) {
        FinancialInformationReporting821TranslationInfo frti = financeObjectManager.convertTo821TranslationInfo(financeObject);

        return x12TranslationManager.translateEdi821FinancialInfoReporting(
                communicationsTranslationManager.determineHexToStringCharacterValue(financeObject.dataElementSeparator),
                communicationsTranslationManager.determineHexToStringCharacterValue(financeObject.componentElementSeparator),
                communicationsTranslationManager.determineHexToStringCharacterValue(financeObject.segmentTerminator), frti);
    }

    public synchronized ObligationSubmitRequest processEdiObligationRequest(ObligationSubmitRequest obligationSubmitRequest,
                                                                            LowLevelOutboundTranslationResponse translationResponse) {
        String originalOrderData;
        ImageData imageData = null;

        try {
            if (Objects.isNull(translationResponse)) {
                obligationSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                obligationSubmitRequest.communicationResponse.transformationStatusDetails =
                        String.format("The document type (%s) is not supported yet", obligationSubmitRequest.financeObject.docType);
            } else if (!translationResponse.translationErrors.isEmpty()) {
                obligationSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                obligationSubmitRequest.communicationResponse.transformationStatusDetails =
                        communicationsTranslationManager.getFormattedTranslationErrors(translationResponse);
            } else {
                obligationSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
                obligationSubmitRequest.communicationResponse.transformationStatusDetails = "Translation was successful";
            }

            originalOrderData = jsonUtil.serialize(obligationSubmitRequest.obligations);
            imageData = new ImageData();
            imageData.responseUuid = obligationSubmitRequest.communicationResponse.requestUuid;
            imageData.beforeImage = originalOrderData;
            imageData.subtype = obligationSubmitRequest.communicationResponse.responseSubtype;
            imageData.type = ERequestType.OBLIGATION;
            imageData.nodeId = obligationSubmitRequest.organization.getId();

            if (obligationSubmitRequest.communicationResponse.transformationStatus.equalsIgnoreCase(
                    TranslationConstants.TRANSLATION_FORMAT_GOOD) && Objects.nonNull(translationResponse)) {
                imageData.afterImage = translationResponse.toString();
            }

            imageData = communicationsAdminManager.saveImageData(imageData);
            obligationSubmitRequest.communicationResponse.imageDataId = imageData.getId();
        } catch (IOException ioException) {
            obligationSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            obligationSubmitRequest.communicationResponse.transformationStatusDetails =
                    "TranslatePurchaseOrder exception: " + ioException.getMessage();
        }

        /*  // This is where we would normally queue the translation failure back to Finance but at this time
            // we have no queue to use.
        if (obligationSubmitRequest.communicationResponse.transformationStatus.equalsIgnoreCase(
                TranslationConstants.TRANSLATION_FORMAT_FAIL)) {
            try {
                communicationsQueueManager.addResponseToQueue(jsonUtil.serialize(obligationSubmitRequest.communicationResponse),
                        TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE);
            } catch (IOException ioe) {
                logger.error("Unable to add response to the "
                        + TransmitConstants.PURCHASE_ORDER_RESPONSE_QUEUE
                        + ". Failed to serialize the purchase order response: ", ioe);
            }
        }
        */

        obligationSubmitRequest.communicationResponse =
                communicationsResponseManager.saveCommunicationResponse(obligationSubmitRequest.communicationResponse);
        obligationSubmitRequest.imageData = imageData;

        return obligationSubmitRequest;
    }
}
