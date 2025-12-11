package logicole.servers.communications.business;

import logicole.common.datamodels.communications.finance.gfebs.GfebsIngestWrapper;
import logicole.common.datamodels.communications.finance.gfebs.acknowledgement40xx.AcknowledgementDetailDTO;
import logicole.common.datamodels.communications.finance.gfebs.acknowledgement40xx.AcknowledgementDocumentDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.FundingSourceDocumentDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.FundingSourceWbsElementDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.ResponsibleCostCenterDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.ResponsibleCostCenterDetailDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.ResponsibleCostCenterHeaderDTO;
import logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs.WbsElementHeaderDTO;
import logicole.common.datamodels.communications.finance.gfebs.obligation2128poaward.ObligationDetailDTO;
import logicole.common.datamodels.communications.finance.gfebs.obligation2128poaward.ObligationDocumentDTO;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.datamodels.communications.gfebs.acknowledgement.AcknowledgementDocument;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationDocumentType;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceDocument;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.text.ParseException;
import java.util.Objects;

@ApplicationScoped
public class GfebsTranslationManager extends BaseManager {
    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private ResponseAuditManager responseAuditManager;
    @Inject
    private XmlUtil xmlUtil;

    public GfebsTranslationWrapper translateInboundGfebsTransactions(GfebsTranslationWrapper gfebsTranslationWrapper) {
        GfebsIngestWrapper gfebsIngestWrapper = new GfebsIngestWrapper();
        FundingSourceDocumentDTO fundingSourceDocumentDTO = null;
        ObligationDocumentDTO obligationDocumentDTO = null;
        AcknowledgementDocumentDTO acknowledgementDocumentDTO = null;

        if (gfebsTranslationWrapper.requestSubtype.equals(ERequestSubtype.GFEBS_FUNDING_SOURCE_2494)) {
            try {
                gfebsTranslationWrapper.fundingSourceDocument =
                        xmlUtil.deserialize(gfebsTranslationWrapper.httpIncomingWrapper.payload,
                                FundingSourceDocument.class, true);
                fundingSourceDocumentDTO = fillFundingSourceForFinance(gfebsTranslationWrapper);
            } catch (IOException ioe) {
                logger.error(String.format(
                        "Unable to deserialize funding source into an object. Details: %s", ioe.getMessage()));
            }
        } else if (gfebsTranslationWrapper.requestSubtype.equals(ERequestSubtype.GFEBS_OBLIGATION_2128)) {
            try {
                gfebsTranslationWrapper.obligationDocument =
                        xmlUtil.deserialize(gfebsTranslationWrapper.httpIncomingWrapper.payload,
                                ObligationDocumentType.class, true);
                obligationDocumentDTO = fillObligationForFinance(gfebsTranslationWrapper);
            } catch (IOException ioe) {
                logger.error(String.format(
                        "Unable to deserialize obligation into an object. Details: %s", ioe.getMessage()));
            }
        } else {
            try {
                gfebsTranslationWrapper.acknowledgementDocument =
                        xmlUtil.deserialize(gfebsTranslationWrapper.httpIncomingWrapper.payload,
                                AcknowledgementDocument.class, true);
                acknowledgementDocumentDTO = fillAcknowledgementForFinance(gfebsTranslationWrapper);
            } catch (IOException ioe) {
                logger.error(String.format(
                        "Unable to deserialize acknowledgement into an object. Details: %s", ioe.getMessage()));
            }
        }

        gfebsIngestWrapper.acknowledgementDocument = acknowledgementDocumentDTO;
        gfebsIngestWrapper.fundingSourceDocument = fundingSourceDocumentDTO;
        gfebsIngestWrapper.obligationDocumentType = obligationDocumentDTO;
        gfebsIngestWrapper.organizationRef = gfebsTranslationWrapper.owningOrgRef;
        gfebsIngestWrapper.requestType = gfebsTranslationWrapper.requestType;
        gfebsIngestWrapper.requestSubtype = gfebsTranslationWrapper.requestSubtype;

        try {
            String wrapper = jsonUtil.serialize(gfebsIngestWrapper);

            gfebsTranslationWrapper.imageData.afterImage = wrapper;
            gfebsTranslationWrapper.imageData = communicationsAdminManager.saveImageData(gfebsTranslationWrapper.imageData);
            gfebsTranslationWrapper.responseAudit.transmissionStatus = "Routed";
            gfebsTranslationWrapper.responseAudit.transmissionStatusDetails = "The transaction was successfully routed to Finance";

            gfebsTranslationWrapper.responseAudit = responseAuditManager.auditGfebsInbound(gfebsTranslationWrapper);

            if (Boolean.FALSE.equals(gfebsTranslationWrapper.httpIncomingWrapper.forSap)) {
                communicationsQueueManager.addResponseToQueue(wrapper,
                        CommunicationsQueueManager.PROCESS_GFEBS_INBOUND_BROKER);
            } else {
                //TODO: transmit the gfebsIngestWrapper to SAP... We need their API and it should accept a gfebsIngestWrapper
            }
        } catch (IOException ex) {
            logger.error(String.format("Error adding the GFEBS data to the %s queue for Finance to process. Error details %s",
                    CommunicationsQueueManager.PROCESS_GFEBS_INBOUND_BROKER, ex));
            gfebsTranslationWrapper.responseAudit.transmissionStatus = "Route Failed";
            gfebsTranslationWrapper.responseAudit.transmissionStatusDetails = "The transaction could not be routed to Finance";
            throw new ApplicationException(ex);
        }

        return gfebsTranslationWrapper;
    }

    public FundingSourceDocumentDTO fillFundingSourceForFinance(GfebsTranslationWrapper wrapper) {
        FundingSourceDocumentDTO translatedFundingSource = new FundingSourceDocumentDTO();

        wrapper.fundingSourceDocument.wbsElements.forEach(element -> {
            FundingSourceWbsElementDTO wbsElement= new FundingSourceWbsElementDTO();
            wbsElement.header = new WbsElementHeaderDTO();

            if (Objects.nonNull(element.header)) {
                wbsElement.header.recordCount = Integer.parseInt(element.header.recordCount);
                wbsElement.header.sourceSystemID = element.header.sourceSystemID;

                try {
                    wbsElement.header.systemDateTime = EDateTimeFormat.DMLSS.parse(element.header.systemDateTime);
                } catch (ParseException pex) {
                    logger.error(String.format("Error setting WBS Element header system date time: %s", pex.getMessage()));
                }
            }

            translatedFundingSource.wbsElements.add(wbsElement);
            element.responsibleCostCenter.forEach(costCenter -> {
                ResponsibleCostCenterDTO responsibleCostCenterDTO = new ResponsibleCostCenterDTO();
                responsibleCostCenterDTO.header = new ResponsibleCostCenterHeaderDTO();

                if (Objects.nonNull(costCenter.header)) {
                    responsibleCostCenterDTO.header.recordCount = Integer.parseInt(costCenter.header.recordCount);
                    responsibleCostCenterDTO.header.sourceSystemID = costCenter.header.sourceSystemID;
                    responsibleCostCenterDTO.header.responsibleCostCenter = costCenter.header.responsibleCostCenter;
                    try {
                        responsibleCostCenterDTO.header.systemDateTime =
                                EDateTimeFormat.DMLSS.parse(costCenter.header.systemDateTime);
                    } catch (ParseException pex) {
                        logger.error(String.format("Error setting cost center header system date time: %s", pex.getMessage()));
                    }
                }

                wbsElement.responsibleCostCenter.add(responsibleCostCenterDTO);
                costCenter.detail.forEach(detail -> {
                    ResponsibleCostCenterDetailDTO responsibleCostCenterDetailDTO = new ResponsibleCostCenterDetailDTO();
                    responsibleCostCenterDetailDTO.availableBudget = detail.availableBudget;
                    responsibleCostCenterDetailDTO.bpn = detail.bpn;
                    responsibleCostCenterDetailDTO.functionalArea = detail.functionalArea;
                    responsibleCostCenterDetailDTO.fund = detail.fund;
                    responsibleCostCenterDetailDTO.fundedProgram = detail.fundedProgram;
                    responsibleCostCenterDetailDTO.fundedProgramType = detail.fundedProgramType;
                    responsibleCostCenterDetailDTO.fundsCenter = detail.fundsCenter;
                    responsibleCostCenterDetailDTO.investmentProfile = detail.investmentProfile;
                    responsibleCostCenterDetailDTO.reqCostCenterCity = detail.reqCostCenterCity;
                    responsibleCostCenterDetailDTO.reqCostCenterCountry = detail.reqCostCenterCountry;
                    responsibleCostCenterDetailDTO.reqCostCenterDescription = detail.reqCostCenterDescription;
                    responsibleCostCenterDetailDTO.reqCostCenterDistrict = detail.reqCostCenterDistrict;
                    responsibleCostCenterDetailDTO.reqCostCenterName1 = detail.reqCostCenterName1;
                    responsibleCostCenterDetailDTO.reqCostCenterName2 = detail.reqCostCenterName2;
                    responsibleCostCenterDetailDTO.reqCostCenterName3 = detail.reqCostCenterName3;
                    responsibleCostCenterDetailDTO.reqCostCenterName4 = detail.reqCostCenterName4;
                    responsibleCostCenterDetailDTO.reqCostCenterPOBox = detail.reqCostCenterPOBox;
                    responsibleCostCenterDetailDTO.reqCostCenterPOBoxPostalCode = detail.reqCostCenterPOBoxPostalCode;
                    responsibleCostCenterDetailDTO.reqCostCenterPostalCode = detail.reqCostCenterPostalCode;
                    responsibleCostCenterDetailDTO.reqCostCenterRegion = detail.reqCostCenterRegion;
                    responsibleCostCenterDetailDTO.reqCostCenterStreet = detail.reqCostCenterStreet;
                    responsibleCostCenterDetailDTO.reqCostCenterTelephone = detail.reqCostCenterTelephone;
                    responsibleCostCenterDetailDTO.reqCostCenterTitle = detail.reqCostCenterTitle;
                    responsibleCostCenterDetailDTO.requestingCostCenter = detail.requestingCostCenter;
                    responsibleCostCenterDetailDTO.requestingCostCenterNonOUID = detail.requestingCostCenterNonOUID;
                    responsibleCostCenterDetailDTO.responsibleCostCenter = detail.responsibleCostCenter;
                    responsibleCostCenterDetailDTO.shortDescription = detail.shortDescription;
                    responsibleCostCenterDetailDTO.systemStatus = detail.systemStatus;
                    responsibleCostCenterDetailDTO.userStatus = detail.userStatus;
                    responsibleCostCenterDetailDTO.wbsElement = detail.wbsElement;

                    responsibleCostCenterDetailDTO.hashCode = responsibleCostCenterDetailDTO.generateHashCode();

                    responsibleCostCenterDTO.detail.add(responsibleCostCenterDetailDTO);
                });
            });
        });

        return translatedFundingSource;
    }

    public ObligationDocumentDTO fillObligationForFinance(GfebsTranslationWrapper wrapper) {
        ObligationDocumentDTO obligationDocument = new ObligationDocumentDTO();

        if (Objects.nonNull(wrapper.obligationDocument)
                && Objects.nonNull(wrapper.obligationDocument.obligationDocument)
                && Objects.nonNull(wrapper.obligationDocument.obligationDocument.obligationHeader)) {
            obligationDocument.obligationHeader.businessPartnerNumber =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.bpn);
            obligationDocument.obligationHeader.commercialAndGovernmentEntity =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.cage);
            obligationDocument.obligationHeader.contractingDodaac =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.contractingDodaac);
            obligationDocument.obligationHeader.duns =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.duns);
            obligationDocument.obligationHeader.duns4 =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.duns4);
            obligationDocument.obligationHeader.federalIndicator =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.federalIndicator);
            obligationDocument.obligationHeader.organization =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.organization);
            obligationDocument.obligationHeader.payOffice =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.payOffice);
            obligationDocument.obligationHeader.procurementInstrumentIdentificationNumber =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.piin);
            obligationDocument.obligationHeader.supplementaryProcurementInstrumentIdentificationNumber =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.spiin);
            obligationDocument.obligationHeader.systemId =
                    setStringValue(wrapper.obligationDocument.obligationDocument.obligationHeader.systemId);

            wrapper.obligationDocument.obligationDocument.obligationDetails.forEach(obligationDetail -> {
                ObligationDetailDTO detailDTO = new ObligationDetailDTO();

                detailDTO.accountingClassificationReferenceNumber = setStringValue(obligationDetail.acrn);
                detailDTO.changeTypeIndicator = setStringValue(obligationDetail.changeTypeIndicator);

                if (!StringUtil.isBlankOrNull(obligationDetail.deliveryDate)) {
                    try {
                        detailDTO.deliveryDate = EDateFormat.FRIENDLY.parse(obligationDetail.deliveryDate);
                    } catch (ParseException pex) {
                        logger.warn(String.format("Unable to parse delivery date string value - %s",
                                obligationDetail.deliveryDate));
                    }
                }

                detailDTO.documentNumber = setStringValue(obligationDetail.documentNumber);
                detailDTO.lineItemNumber = setStringValue(obligationDetail.lineItemNumber);
                detailDTO.quantity = obligationDetail.quantity;
                detailDTO.subLineNumber = setStringValue(obligationDetail.subLineNumber);
                detailDTO.unitCost = obligationDetail.unitCost;
                detailDTO.unitOfMeasure = setStringValue(obligationDetail.unitOfMeasure);
                detailDTO.vendorPartNumber = setStringValue(obligationDetail.vendorPartNumber);

                detailDTO.hashCode = detailDTO.generateHashCode();

                obligationDocument.details.add(detailDTO);
            });
        }

        return obligationDocument;
    }

    public AcknowledgementDocumentDTO fillAcknowledgementForFinance(GfebsTranslationWrapper wrapper) {
        AcknowledgementDocumentDTO ackDoc = new AcknowledgementDocumentDTO();

        if (Objects.nonNull(wrapper.acknowledgementDocument)
                && Objects.nonNull(wrapper.acknowledgementDocument.acknowledgementHeader)) {
            ackDoc.header.blockNumber = setStringValue(wrapper.acknowledgementDocument.acknowledgementHeader.blockNumber);
            ackDoc.header.documentType = setStringValue(wrapper.acknowledgementDocument.acknowledgementHeader.documentType);
            ackDoc.header.suid = setStringValue(wrapper.acknowledgementDocument.acknowledgementHeader.suid);

            wrapper.acknowledgementDocument.acknowledgementDetail.forEach(ackDetail -> {
                AcknowledgementDetailDTO ackDetailDTO = new AcknowledgementDetailDTO();

                if (Objects.nonNull(ackDetail.errorTypeCode)) {
                    ackDetailDTO.errorCode = setStringValue(ackDetail.errorTypeCode.displayText);
                } else {
                    ackDetailDTO.errorCode = "";
                }
                ackDetailDTO.errorDetail = setStringValue(ackDetail.errorDetail);
                ackDetailDTO.creditCardIdentifier = setStringValue(ackDetail.creditCardIdentifier);
                ackDetailDTO.errorCondition = setStringValue(ackDetail.errorCondition);
                ackDetailDTO.merchantName = setStringValue(ackDetail.merchantName);
                ackDetailDTO.standardReferenceNumber = setStringValue(ackDetail.standardReferenceNumber);

                ackDetailDTO.hashCode = ackDetailDTO.generateHashCode();

                ackDoc.details.add(ackDetailDTO);
            });
        }

        return ackDoc;
    }

    public String setStringValue(String value) {
        String returnValue = "";

        if (!StringUtil.isBlankOrNull(value)) {
            returnValue = value.trim();
        }

        return returnValue;
    }
}
