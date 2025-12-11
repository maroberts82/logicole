package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceSystemType;
import logicole.common.datamodels.communications.ordering.PurchasingStatusDTO;
import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.business.translation.managers.inbound.EdiInboundTranslationManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.Objects;

@ApplicationScoped
public class XmlOrderTranslationManager extends BaseManager {

    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private EdiInboundTranslationManager ediInboundTranslationManager;
    @Inject
    private GfebsTranslationManager gfebsManager;
    @Inject
    private ResponseAuditManager responseAuditManager;

    public void translateInboundXmlOrderStatusTransactions(XmlOrderStatusTranslationWrapper xmlTranslationWrapper) {
        PurchasingStatusWrapper psw = new PurchasingStatusWrapper();

        xmlTranslationWrapper.orderStatus.documentContent.milstripRecords.milstripRecord.forEach(milstripRecord -> {
            PurchasingStatusDTO statusDTO = new PurchasingStatusDTO();

            statusDTO.acquisitionCost = milstripRecord.acquisitionCost;
            statusDTO.acquisitionDate = convertStringDate(milstripRecord.acquisitionDt);
            statusDTO.adviceCode = gfebsManager.setStringValue(milstripRecord.adviceCd);
            statusDTO.callNumber = gfebsManager.setStringValue(milstripRecord.callNum);
            statusDTO.catalogNumber = gfebsManager.setStringValue(milstripRecord.catalogNum);
            statusDTO.commodityClass = gfebsManager.setStringValue(milstripRecord.commodityClass);
            statusDTO.commonModel = gfebsManager.setStringValue(milstripRecord.commonModel);
            statusDTO.conditionCode = gfebsManager.setStringValue(milstripRecord.conditionCd);
            statusDTO.contractNumber = gfebsManager.setStringValue(milstripRecord.contractNum);
            statusDTO.controlledItemIndicator = milstripRecord.controlledItemInd;
            statusDTO.demandCode = gfebsManager.setStringValue(milstripRecord.demandCd);
            statusDTO.demilitarizationCode = gfebsManager.setStringValue(milstripRecord.demilitarizationCd);
            statusDTO.deviceCode = gfebsManager.setStringValue(milstripRecord.deviceCd);
            statusDTO.deviceText = gfebsManager.setStringValue(milstripRecord.deviceTx);
            statusDTO.documentIdentifierCode = gfebsManager.setStringValue(milstripRecord.dic);
            statusDTO.dimensions = gfebsManager.setStringValue(milstripRecord.dimensions);
            statusDTO.distributionCode = gfebsManager.setStringValue(milstripRecord.distributionCd);
            statusDTO.dlaRejectCode = gfebsManager.setStringValue(milstripRecord.dlaRejectCd);
            statusDTO.documentNumber = gfebsManager.setStringValue(milstripRecord.documentNum);
            statusDTO.equipmentControlNumber = gfebsManager.setStringValue(milstripRecord.equipmentControlNum);
            statusDTO.equipmentStatus = gfebsManager.setStringValue(milstripRecord.equipmentStatus);
            statusDTO.estimatedShipDate = convertStringDate(milstripRecord.estimatedShipDt);
            statusDTO.expectedCreditAmount = milstripRecord.expectedCreditAmt;
            statusDTO.expectedReplyDate = convertStringDate(milstripRecord.expectedReplyDt);
            statusDTO.expenseCenter = gfebsManager.setStringValue(milstripRecord.expenseCenter);
            statusDTO.expirationDate = convertStringDate(milstripRecord.expirationDt);
            statusDTO.federalSupplyClass = gfebsManager.setStringValue(milstripRecord.federalSupplyClass);
            statusDTO.foaDocumentNumber = gfebsManager.setStringValue(milstripRecord.foaDocumentNum);
            statusDTO.fundCode = gfebsManager.setStringValue(milstripRecord.fundCd);
            statusDTO.lastHolderRoutingIdentifierCode = gfebsManager.setStringValue(milstripRecord.lastHolderRIC);
            statusDTO.lineNumber = gfebsManager.setStringValue(milstripRecord.lineNum);
            statusDTO.longDescription = gfebsManager.setStringValue(milstripRecord.longDescription);
            statusDTO.longNomenclature = gfebsManager.setStringValue(milstripRecord.longNomenclature);
            statusDTO.maintenanceAssessment = gfebsManager.setStringValue(milstripRecord.maintenanceAssessment);
            statusDTO.manufactureDate = convertStringDate(milstripRecord.manufactureDt);
            statusDTO.manufacturerName = gfebsManager.setStringValue(milstripRecord.manufacturerNm);
            statusDTO.manufacturerPartNumber = gfebsManager.setStringValue(milstripRecord.manufacturerPartNum);
            statusDTO.materielCategoryStructCode = gfebsManager.setStringValue(milstripRecord.materielCategoryStructCd);
            statusDTO.mediaStatusCode = gfebsManager.setStringValue(milstripRecord.mediaStatusCd);
            statusDTO.nameplateModel = gfebsManager.setStringValue(milstripRecord.nameplateModel);
            statusDTO.ndc = gfebsManager.setStringValue(milstripRecord.ndc);
            statusDTO.nsn = gfebsManager.setStringValue(milstripRecord.nsn);
            statusDTO.packageInfo = gfebsManager.setStringValue(milstripRecord.packageInfo);
            statusDTO.packCode = gfebsManager.setStringValue(milstripRecord.packCd);
            statusDTO.packPriceAmount = milstripRecord.packPriceAmt;
            statusDTO.phase = gfebsManager.setStringValue(milstripRecord.phase);
            statusDTO.portOfEmbarkation = gfebsManager.setStringValue(milstripRecord.portOfEmbarkation);
            statusDTO.priorityCode = gfebsManager.setStringValue(milstripRecord.priorityCd);
            statusDTO.productItemNumber = gfebsManager.setStringValue(milstripRecord.productItemNum);
            statusDTO.productItemNumTypeCode = gfebsManager.setStringValue(milstripRecord.productItemNumTypeCd);
            statusDTO.projectCode = gfebsManager.setStringValue(milstripRecord.projectCd);
            statusDTO.quantity = milstripRecord.quantity;
            statusDTO.receiptDate = convertStringDate(milstripRecord.receiptDt);
            statusDTO.receivingDepotRoutingIdentifierCode = gfebsManager.setStringValue(milstripRecord.receivingDepotRIC);
            statusDTO.releaseDate = convertStringDate(milstripRecord.releaseDt);
            statusDTO.requestor = gfebsManager.setStringValue(milstripRecord.requestor);
            statusDTO.requiredDeliveryDate = convertStringDate(milstripRecord.requiredDeliveryDt);
            statusDTO.requisitionerDocumentNumber = gfebsManager.setStringValue(milstripRecord.requisitionerDocumentNum);
            statusDTO.routingIdentifierCode = gfebsManager.setStringValue(milstripRecord.ric);
            statusDTO.shipmentHoldCode = gfebsManager.setStringValue(milstripRecord.shipmentHoldCd);
            statusDTO.shipmentModeCode = gfebsManager.setStringValue(milstripRecord.shipmentModeCd);
            statusDTO.shortDescription = gfebsManager.setStringValue(milstripRecord.shortDescription);
            statusDTO.signalCode = gfebsManager.setStringValue(milstripRecord.signalCd);
            statusDTO.size = gfebsManager.setStringValue(milstripRecord.size);
            statusDTO.sourceOfSupplyRoutingIdentifierCode = gfebsManager.setStringValue(milstripRecord.sourceOfSupplyRIC);
            statusDTO.statusCode = gfebsManager.setStringValue(milstripRecord.statusCd);
            statusDTO.statusDate = convertStringDate(milstripRecord.statusDt);
            statusDTO.suffixCode = gfebsManager.setStringValue(milstripRecord.suffixCd);
            statusDTO.supplierName = gfebsManager.setStringValue(milstripRecord.supplierNm);
            statusDTO.supplementalAddress = gfebsManager.setStringValue(milstripRecord.supplementalAddress);
            statusDTO.supplyCategory = gfebsManager.setStringValue(milstripRecord.supplyCategory);
            statusDTO.tcn = gfebsManager.setStringValue(milstripRecord.tcn);
            statusDTO.transactionDate = convertStringDate(milstripRecord.transactionDt);
            statusDTO.universalProductNumber = gfebsManager.setStringValue(milstripRecord.upn);
            statusDTO.vendorItemNumber = gfebsManager.setStringValue(milstripRecord.vendorItemNum);
            statusDTO.vendorName = gfebsManager.setStringValue(milstripRecord.vendorNm);
            statusDTO.voltage = gfebsManager.setStringValue(milstripRecord.voltage);

            psw.statusList.add(statusDTO);
        });

        psw.statusType = ERequestType.STATUS;
        psw.statusSubtype = ERequestSubtype.fromString("Status "
                + xmlTranslationWrapper.httpIncomingWrapper.interfaceSystem.legacyValue);

        try {
            String beforeImageWrapper = jsonUtil.serialize(xmlTranslationWrapper.httpIncomingWrapper);
            String afterImageWrapper = jsonUtil.serialize(psw);

            xmlTranslationWrapper.imageData = new ImageData();
            final String interfaceSystem =
                    StringUtil.safeToUppercase(xmlTranslationWrapper.httpIncomingWrapper.interfaceSystem.toString());

            if (StringUtil.safeEqualsIgnoreCase(interfaceSystem, EInterfaceSystemType.ECAT.toString())) {
                xmlTranslationWrapper.imageData.beforeImage = beforeImageWrapper;
            } else {
                // REACHBACK
                xmlTranslationWrapper.imageData.beforeImage = xmlTranslationWrapper.httpIncomingWrapper.payload;
            }

            xmlTranslationWrapper.imageData.afterImage = afterImageWrapper;
            xmlTranslationWrapper.imageData.responseUuid = xmlTranslationWrapper.messageId;
            xmlTranslationWrapper.imageData.nodeId = xmlTranslationWrapper.httpIncomingWrapper.nodeId;
            xmlTranslationWrapper.imageData.type = psw.statusType;
            xmlTranslationWrapper.imageData.subtype = psw.statusSubtype;

            xmlTranslationWrapper.imageData = communicationsAdminManager.saveImageData(xmlTranslationWrapper.imageData);

            xmlTranslationWrapper.responseAudit = new ResponseAudit();
            xmlTranslationWrapper.responseAudit.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
            xmlTranslationWrapper.responseAudit.transformationStatusDetails = "Translation was successful";
            xmlTranslationWrapper.responseAudit.responseType = psw.statusType;
            xmlTranslationWrapper.responseAudit.responseSubtype = psw.statusSubtype;

            if (Objects.isNull(xmlTranslationWrapper.httpIncomingWrapper.forSap)
                    || Boolean.FALSE.equals(xmlTranslationWrapper.httpIncomingWrapper.forSap)) {
                if (ediInboundTranslationManager.queueToPurchasing(psw)) {
                    xmlTranslationWrapper.responseAudit.transmissionStatus = "Routed";
                    xmlTranslationWrapper.responseAudit.transmissionStatusDetails = "Routed to Purchasing";
                } else {
                    xmlTranslationWrapper.responseAudit.transmissionStatus = "Route Failure";
                    xmlTranslationWrapper.responseAudit.transmissionStatusDetails = "Failed to route to Purchasing";
                }
            } else {
                //TODO: transmit the ecat data to SAP... We need their API and it should accept a gfebsIngestWrapper
            }
        } catch (IOException ex) {
            logger.error(String.format("Error adding the ECAT data to the %s queue for Purchasing to process. Error details %s",
                    CommunicationsQueueManager.PURCHASING_INGEST_PROCESSOR_BROKER, ex));
            xmlTranslationWrapper.responseAudit.transmissionStatus = "Route Failed";
            xmlTranslationWrapper.responseAudit.transmissionStatusDetails = "The transaction could not be routed to Purchasing";
        }

        xmlTranslationWrapper.responseAudit = responseAuditManager.auditXmlOrderStatus(xmlTranslationWrapper);
    }

    public Date convertStringDate(String stringDate) {
        Date returnDate = null;
        if (!StringUtil.isBlankOrNull(stringDate)) {
            try {
                returnDate = EDateTimeFormat.DMLSS.parse(stringDate);

            } catch (ParseException pex) {
                logger.error(String.format("Unable to convert date string (%s) to date. Error: %s",
                        stringDate, pex.getMessage()));
            }
        }

        return returnDate;
    }
}
