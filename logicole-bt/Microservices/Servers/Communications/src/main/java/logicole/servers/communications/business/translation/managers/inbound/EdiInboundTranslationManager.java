package logicole.servers.communications.business.translation.managers.inbound;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.ordering.EStatusOwnerType;
import logicole.common.datamodels.communications.ordering.PurchasingStatusDTO;
import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.CommunicationsQueueManager;
import logicole.servers.communications.business.CommunicationsTranslationManager;
import logicole.servers.communications.business.ResponseAuditManager;
import logicole.servers.communications.business.X12TranslationManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.inbound.AdvanceShippingNoticeEdi856;
import logicole.servers.communications.business.translation.datamodel.inbound.MaterialObligationValidationEDI517M;
import logicole.servers.communications.business.translation.datamodel.inbound.OrderStatusReportEdi870;
import logicole.servers.communications.business.translation.datamodel.inbound.PurchaseOrderAcknowledgement;
import logicole.servers.communications.business.translation.datamodel.inbound.PurchaseOrderChangeAcknowledgement;
import logicole.servers.communications.dao.ImageDataCommunicationsDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

@ApplicationScoped
public class EdiInboundTranslationManager extends BaseManager {
    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private CommunicationsTranslationManager communicationsTranslationManager;
    @Inject
    private ImageDataCommunicationsDao imageDataCommunicationsDao;
    @Inject
    private ResponseAuditManager responseAuditManager;
    @Inject
    private X12TranslationManager x12TranslationManager;

    public void translateInboundEdiTransactions(X12TranslationWrapper x12TranslationWrapper) {
        String originalDocumentKey = x12TranslationWrapper.httpIncomingWrapper.trackingId;
        String originalMessageId = x12TranslationWrapper.messageId;

        for (int x = 0; x < x12TranslationWrapper.separatorStatusResponse.x12Documents.size(); x++) {
            String documentKey = originalDocumentKey;

            if (x12TranslationWrapper.separatorStatusResponse.x12Documents.size() > 1) {
                String postfix = "_" + (x + 1);
                documentKey = documentKey + postfix;
                x12TranslationWrapper.httpIncomingWrapper.trackingId = documentKey;
                x12TranslationWrapper.messageId = originalMessageId + postfix;
            }

            String ediData = x12TranslationWrapper.separatorStatusResponse.x12Documents.get(documentKey).getParsedDocumentBuffer();
            x12TranslationWrapper.httpIncomingWrapper.payload = ediData;
            LowLevelInboundTranslationResponse translationResponse =
                    x12TranslationManager.translateInboundDocument(
                            x12TranslationWrapper.httpIncomingWrapper.interfaceTransaction,
                            ediData,
                            false);
            try {
                EStatusOwnerType ownerType = getStatusOwner(x12TranslationWrapper.httpIncomingWrapper.interfaceTransaction);
                switch (ownerType) {
                    case PURCHASING_STATUS:
                        x12TranslationWrapper = processPurchasingStatus(x12TranslationWrapper, translationResponse);
                        break;
                    case INVENTORY_STATUS:
                        break;
                    case TRANSPORTATION_STATUS:
                        break;
                    case UNKNOWN:
                        break;
                    default:
                        break;
                }
            } catch (IOException ex) {
                x12TranslationWrapper.imageData.afterImage = "Error getting after image data: " + ex.getMessage();
            }
       }
    }

    public X12TranslationWrapper processPurchasingStatus(X12TranslationWrapper x12TranslationWrapper,
                                                         LowLevelInboundTranslationResponse translationResponse)
            throws  IOException{
        String afterImage;
        PurchasingStatusWrapper psw =
                getAfterImageForPurchasing(x12TranslationWrapper.httpIncomingWrapper.interfaceTransaction,
                        translationResponse);
        if (Objects.nonNull(psw)) {
            psw.isWideAreaWorkflow = is856WideAreaWorkflow(x12TranslationWrapper);
            psw.statusType = translationResponse.type;
            psw.statusSubtype = translationResponse.subtype;
            afterImage = jsonUtil.serialize(psw);
            String beforeImage = jsonUtil.serialize(x12TranslationWrapper.httpIncomingWrapper);

            x12TranslationWrapper.imageData = createImageData(beforeImage, afterImage, x12TranslationWrapper,
                    translationResponse);
            x12TranslationWrapper.responseAudit = initializeResponseAudit(translationResponse);

            if (Boolean.FALSE.equals(x12TranslationWrapper.httpIncomingWrapper.forSap)) {
                if (queueToPurchasing(psw)) {
                    x12TranslationWrapper.responseAudit.transmissionStatus = "Routed";
                    x12TranslationWrapper.responseAudit.transmissionStatusDetails = "Routed to Purchasing";
                } else {
                    x12TranslationWrapper.responseAudit.transmissionStatus = "Route Failure";
                    x12TranslationWrapper.responseAudit.transmissionStatusDetails = "Failed to route to Purchasing";
                }
            } else {
                final String sapMessage = "An attempt to process an EDI %s transaction for SAP failed because status processing for SAP is not implemented at this time.";
                logger.info(String.format(sapMessage, x12TranslationWrapper.httpIncomingWrapper.interfaceTransaction));
                x12TranslationWrapper.responseAudit.transmissionStatus = TransmitConstants.TRANSMIT_STATUS_NOT_ATTEMPTED;
                x12TranslationWrapper.responseAudit.transmissionStatusDetails =
                        String.format(sapMessage, x12TranslationWrapper.httpIncomingWrapper.interfaceTransaction);
            }

            x12TranslationWrapper.responseAudit = responseAuditManager.auditGenericEdiStatusElements(x12TranslationWrapper, psw);
        } else {
            logger.debug(String.format("%s transactions are not supported yet.", x12TranslationWrapper.httpIncomingWrapper.interfaceTransaction));
        }

        return x12TranslationWrapper;
    }

    public ResponseAudit initializeResponseAudit(LowLevelInboundTranslationResponse translationResponse) {
        ResponseAudit responseAudit = new ResponseAudit();
        responseAudit.responseType = translationResponse.type;
        responseAudit.responseSubtype = translationResponse.subtype;

        if (translationResponse.translationErrors.isEmpty()) {
            responseAudit.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
            responseAudit.transformationStatusDetails = "Translation was successful";

        } else {
            responseAudit.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            responseAudit.transformationStatusDetails =
                    communicationsTranslationManager.getFormattedTranslationErrors(translationResponse);
        }

        return responseAudit;
    }

    public boolean queueToPurchasing(PurchasingStatusWrapper psw) {
        boolean returnValue = true;
        try {
            String pswString = jsonUtil.serialize(psw);
            communicationsQueueManager.addResponseToQueue(pswString, CommunicationsQueueManager.PURCHASING_INGEST_PROCESSOR_BROKER);
        } catch (IOException ex) {
            returnValue = false;
        }

        return returnValue;
    }

    public ImageData createImageData(String ediData, String afterImage,
                                     X12TranslationWrapper x12TranslationWrapper,
                                     LowLevelInboundTranslationResponse translationResponse) {
        ImageData transactionImage = new ImageData();
        transactionImage.beforeImage = ediData;
        transactionImage.afterImage = afterImage;
        transactionImage.responseUuid = x12TranslationWrapper.messageId;
        transactionImage.type = translationResponse.type;
        transactionImage.subtype = translationResponse.subtype;
        transactionImage.nodeId = x12TranslationWrapper.owningOrgRef.getId();

        x12TranslationWrapper.imageData = transactionImage;
        transactionImage = imageDataCommunicationsDao.save(transactionImage);

        return transactionImage;
    }

    public EStatusOwnerType getStatusOwner(String interfaceTransaction) {
        EStatusOwnerType ownerType;
        switch (interfaceTransaction) {
            case EdiConstants.DOCUMENT_TYPE_511:
            case EdiConstants.DOCUMENT_TYPE_517:
            case EdiConstants.DOCUMENT_TYPE_527:
            case EdiConstants.DOCUMENT_TYPE_855:
            case EdiConstants.DOCUMENT_TYPE_856:
            case EdiConstants.DOCUMENT_TYPE_865:
            case EdiConstants.DOCUMENT_TYPE_870:
                ownerType = EStatusOwnerType.PURCHASING_STATUS;
                break;
            case EdiConstants.DOCUMENT_TYPE_846:
                ownerType = EStatusOwnerType.INVENTORY_STATUS;
                break;
            case EdiConstants.DOCUMENT_TYPE_945:
                ownerType = EStatusOwnerType.TRANSPORTATION_STATUS;
                break;
            default:
                ownerType = EStatusOwnerType.UNKNOWN;
                break;
        }

        return ownerType;
    }

    public PurchasingStatusWrapper getAfterImageForPurchasing(String interfaceTransaction,
                                                              LowLevelInboundTranslationResponse llitr)
            throws ApplicationException {
        final AtomicReference<PurchasingStatusWrapper> purchasingStatusWrapper = new AtomicReference<>();
        final AtomicReference<String> errorException = new AtomicReference<>();
        purchasingStatusWrapper.set(new PurchasingStatusWrapper());

        if (llitr.translationErrors.isEmpty()) {
            purchasingStatusWrapper.get().translationSuccessful = true;
        } else {
            purchasingStatusWrapper.get().translationSuccessful = false;
            llitr.translationErrors.forEach(error ->
                purchasingStatusWrapper.get().translationErrors.add(error.toString())
            );
        }

        switch (interfaceTransaction) {
            case EdiConstants.DOCUMENT_TYPE_517:
                llitr.translationResults.forEach(result -> {
                    MaterialObligationValidationEDI517M mov517 = (MaterialObligationValidationEDI517M) result;
                    PurchasingStatusDTO purchasingStatusDTO = new PurchasingStatusDTO();
                    try {
                        String orderStatusString = jsonUtil.serialize(mov517);
                        purchasingStatusDTO = jsonUtil.deserialize(orderStatusString, PurchasingStatusDTO.class);
                        purchasingStatusDTO.cutoffDate = setDate(mov517.cutoffDate);
                        purchasingStatusDTO.createdDate = mov517.creationDate;
                        purchasingStatusDTO.estimatedDeliveryDate = setDate(mov517.estimatedDeliveryDate);
                        purchasingStatusDTO.respondByDate = setDate(mov517.respondByDate);

                        purchasingStatusWrapper.get().statusList.add(purchasingStatusDTO);
                    } catch (IOException | ParseException ex) {
                        purchasingStatusWrapper.set(null);
                        errorException.set(ex.getMessage());
                    }
                });
                break;
            case EdiConstants.DOCUMENT_TYPE_511:
            case EdiConstants.DOCUMENT_TYPE_527:
                purchasingStatusWrapper.set(null);
                break;
            case EdiConstants.DOCUMENT_TYPE_855:
                llitr.translationResults.forEach(result -> {
                    PurchaseOrderAcknowledgement poa855 = (PurchaseOrderAcknowledgement) result;
                    PurchasingStatusDTO purchasingStatusDTO = new PurchasingStatusDTO();
                    try {
                        String orderAckString = jsonUtil.serialize(poa855);
                        purchasingStatusDTO = jsonUtil.deserialize(orderAckString, PurchasingStatusDTO.class);
                        purchasingStatusDTO.createdDate = poa855.creationDate;
                        purchasingStatusDTO.poCreationDate = poa855.poCreationDate;
                        purchasingStatusDTO.estimatedReleaseDate = setDate(poa855.estimatedReleaseDate);

                        purchasingStatusWrapper.get().statusList.add(purchasingStatusDTO);
                    } catch (IOException | ParseException ex) {
                        purchasingStatusWrapper.set(null);
                        errorException.set(ex.getMessage());
                    }
                });
                break;
            case EdiConstants.DOCUMENT_TYPE_865:
                llitr.translationResults.forEach(result -> {
                    PurchaseOrderChangeAcknowledgement poca865 = (PurchaseOrderChangeAcknowledgement) result;
                    PurchasingStatusDTO purchasingStatusDTO = new PurchasingStatusDTO();
                    try {
                        String orderStatusString = jsonUtil.serialize(poca865);
                        purchasingStatusDTO = jsonUtil.deserialize(orderStatusString, PurchasingStatusDTO.class);
                        purchasingStatusDTO.createdDate = poca865.creationDate;
                        purchasingStatusDTO.poCreationDate = poca865.poCreationDate;

                        purchasingStatusWrapper.get().statusList.add(purchasingStatusDTO);
                    } catch (IOException ex) {
                        purchasingStatusWrapper.set(null);
                        errorException.set(ex.getMessage());
                    }
                });
                break;
            case EdiConstants.DOCUMENT_TYPE_856:
                llitr.translationResults.forEach(result -> {
                    AdvanceShippingNoticeEdi856 asn856 = (AdvanceShippingNoticeEdi856) result;
                    PurchasingStatusDTO purchasingStatusDTO = new PurchasingStatusDTO();
                    try {
                        String orderStatusString = jsonUtil.serialize(asn856);
                        purchasingStatusDTO = jsonUtil.deserialize(orderStatusString, PurchasingStatusDTO.class);
                        purchasingStatusDTO.estimatedReleaseDate = setDate(asn856.estimatedReleaseDate);
                        purchasingStatusDTO.createdDate = setDate(asn856.createdDate);
                        purchasingStatusDTO.estimatedDeliveryDate = setDate(asn856.estimatedDeliveryDate);

                        purchasingStatusWrapper.get().statusList.add(purchasingStatusDTO);
                    } catch (IOException | ParseException ex) {
                        purchasingStatusWrapper.set(null);
                        errorException.set(ex.getMessage());
                    }
                });
                break;
            case EdiConstants.DOCUMENT_TYPE_870:
                llitr.translationResults.forEach(result -> {
                    OrderStatusReportEdi870 osr870 = (OrderStatusReportEdi870) result;
                    PurchasingStatusDTO purchasingStatusDTO = new PurchasingStatusDTO();
                    try {
                        String orderStatusString = jsonUtil.serialize(osr870);
                        purchasingStatusDTO = jsonUtil.deserialize(orderStatusString, PurchasingStatusDTO.class);
                        purchasingStatusDTO.createdDate = setDate(osr870.createdDate);
                        purchasingStatusDTO.estimatedShipDate = setDate(osr870.estimatedShipDate);

                        purchasingStatusWrapper.get().statusList.add(purchasingStatusDTO);
                    } catch (IOException | ParseException ex) {
                        purchasingStatusWrapper.set(null);
                        errorException.set(ex.getMessage());
                    }
                });
                break;
            default:
                purchasingStatusWrapper.set(null);
                break;
        }

        if (!StringUtil.isBlankOrNull(errorException.get())) {
            throw new ApplicationException(errorException.get());
        }

        return purchasingStatusWrapper.get();
    }

    public Date setDate(String x128Digit) throws ParseException {
        Date returnDate = null;

        if (!StringUtil.isBlankOrNull(x128Digit)) {
            returnDate = EDateFormat.X12_8DIGIT.parse(x128Digit);
        }

        return returnDate;
    }

    public Boolean is856WideAreaWorkflow(X12TranslationWrapper wrapper) {
        Boolean returnBoolean = false;

        if (!StringUtil.isBlankOrNull(wrapper.senderGLN) && StringUtil.safeToUppercase(wrapper.senderGLN).startsWith("WAWF")) {
            returnBoolean = true;
        }

        return returnBoolean;
    }
}
