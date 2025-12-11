package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsAdminMicroserviceApi;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.audit.EDirectionType;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.response.ResponseDisplayRecord;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ApplicationScoped
public class CommunicationsAdminService extends BaseGatewayService<ICommunicationsAdminMicroserviceApi> {
    @Inject
    CommunicationsResponseService communicationsResponseService;

    @Inject
    FacilityService facilityService;

    @Inject
    OrganizationService organizationService;

    @Inject
    ResponseAuditService responseAuditService;

    @Inject
    DateUtil dateUtil;

    public CommunicationsAdminService() {
        super("CommunicationsAdmin");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public List<ProcessCode> getProcessCodeList() { return microservice.getProcessCodeList(); }

    public List<ProcessCode> getProcessCodeListByProcessCode(String code) {
        return microservice.getProcessCodeListByProcessCode(code);
    }

    public ProcessCode getProcessCodeByProcessCode(String code) {
        return microservice.getProcessCodeByProcessCode(code);
    }

    public ProcessCode getProcessCodeById(String id) {
        return microservice.getProcessCodeById(id);
    }

    public ImageData getImageDataById(String id) {
        return microservice.getImageDataById(id);
    }

    public ImageData getImageDataByResponseUuid(String responseUuid) {
        return microservice.getImageDataByResponseUuid(responseUuid);
    }

    public ImageData saveImageData(ImageData imageData) {
        return microservice.saveImageData(imageData);
    }

    public CommunicationsSequence getNextSequenceForOrgId(String orgIdentifier, String sequencePrefix) {
        return microservice.getNextSequenceForOrgId(determineOrgId(orgIdentifier), sequencePrefix);
    }

    public CommunicationsSequence getNextUniqueIdForOrgId(String orgId) {

        return microservice.getNextUniqueIdForOrgId(orgId);
    }

    public CommunicationsSequence getNextCallNumberForOrgId(String orgIdentifier) {
        return microservice.getNextCallNumberForOrgId(determineOrgId(orgIdentifier));
    }

    private String determineOrgId(String orgIdentifier) {
        String orgIdToUse;
        CurrentUser currentUser = this.getCurrentUser();

        if (StringUtil.isBlankOrNull(orgIdentifier)) {
            orgIdToUse = currentUser.profile.currentNodeRef.id;
        } else {
            List<Organization> orgs = organizationService.findOrganizationsByIdentifier(orgIdentifier);
            orgIdToUse = orgs.get(0).getId();
        }

        return orgIdToUse;
    }

    public List<ResponseAudit> getResponseListForDisplay(Date starDate, Date endDate, String type, String subtype) {
        String orgId = getCurrentUser().profile.currentNodeRef.id;

        return responseAuditService.getResponseListForDisplay(starDate, endDate, type, subtype, orgId);
    }

    public List<ResponseDisplayRecord> getResponseDisplayList(Date startDate, Date endDate, String type, String subtype) {
        List<ResponseDisplayRecord> returnList;

        type = StringUtil.safeEquals("undefined", type) ? "" : type;
        subtype = StringUtil.safeEquals("undefined", subtype) ? "" : subtype;

        List<ResponseDisplayRecord> maximoList = processForMaximo(startDate, endDate, type, subtype);
        List<ResponseDisplayRecord> orderList = processForGenericType(startDate, endDate, type, subtype, ERequestType.ORDER, ERequestType.ORDER.displayText);
        List<ResponseDisplayRecord> statusList = processForGenericType(startDate, endDate, type, subtype, ERequestType.STATUS, ERequestType.STATUS.displayText);
        List<ResponseDisplayRecord> obligationList = processForGenericType(startDate, endDate, type, subtype, ERequestType.OBLIGATION, ERequestType.OBLIGATION.displayText);
        List<ResponseDisplayRecord> gfebsList = processForGfebs(startDate, endDate, type, subtype);

        returnList = Stream.of(
                maximoList,
                orderList,
                statusList,
                gfebsList,
                obligationList
        ).flatMap(list -> list.stream()).collect(Collectors.toList());

        return returnList;
    }

    private List<ResponseDisplayRecord> processForMaximo(Date startDate,
                                                         Date endDate,
                                                         String type,
                                                         String subtype) {
        final String MAXIMO_ = "CMMS_";
        List<ResponseDisplayRecord> maximoList = new ArrayList<>();
        ERequestType requestTypeMaximo = ERequestType.CMMS;

        if (StringUtil.isEmptyOrNull(type)) {
            if (StringUtil.isEmptyOrNull(subtype)) {
                maximoList = getResponseDisplayListForMaximo(startDate, endDate, requestTypeMaximo.legacyValue, subtype);
             }
            else if (subtype.startsWith("Work")) {
                maximoList = getResponseDisplayListForMaximo(startDate, endDate, requestTypeMaximo.legacyValue,
                        StringUtil.safeEquals(StringUtil.safeToUppercase(subtype), "WORK REQUEST")
                                ? MAXIMO_ + ERequestSubtype.CMMS_WORKREQUEST.legacyValue
                                : MAXIMO_ + ERequestSubtype.CMMS_WORKORDER.legacyValue);
            }
        } else if (requestTypeMaximo.equalsName(type)) {
            if (!StringUtil.isEmptyOrNull(subtype)) {
                String subTypeToUse = subtype;

                if (StringUtil.safeEquals(StringUtil.safeToUppercase(subtype), "WORK REQUEST")) {
                    subTypeToUse = MAXIMO_ + ERequestSubtype.CMMS_WORKREQUEST.legacyValue;
                } else if (StringUtil.safeEquals(StringUtil.safeToUppercase(subtype), "WORK ORDER")) {
                    subTypeToUse = MAXIMO_ + ERequestSubtype.CMMS_WORKORDER.legacyValue;
                }

                maximoList = getResponseDisplayListForMaximo(
                    startDate, endDate, requestTypeMaximo.legacyValue, subTypeToUse);
            } else {
                maximoList = getResponseDisplayListForMaximo(
                    startDate, endDate, requestTypeMaximo.legacyValue, subtype);
            }
        }

        return maximoList;
    }

    private List<ResponseDisplayRecord> getResponseDisplayListForMaximo(Date starDate,
                                                                       Date endDate,
                                                                       String type,
                                                                       String subtype) {
        AtomicReference<List<ResponseDisplayRecord>> responseDisplayRecords = new AtomicReference<>();
        List<ResponseAudit> responseAuditList = getResponseListForDisplay(starDate, endDate, type, subtype);

        responseAuditList.stream().forEach(responseAudit -> {
            String uuid = responseAudit.requestUuid;
            CommunicationsMaximoResponse maximoResponse =
                    communicationsResponseService.getCommunicationsMaximoResponseByRequestUuid(uuid);
            ImageData imageData = microservice.getImageDataById(responseAudit.imageDataId);

            if (Objects.nonNull(maximoResponse) && Objects.nonNull(imageData)) {
                ResponseDisplayRecord responseDisplayRecord = new ResponseDisplayRecord();
                responseDisplayRecord.afterImage = imageData.afterImage;
                responseDisplayRecord.beforeImage = imageData.beforeImage;
                responseDisplayRecord.processDate = imageData._metadata.modifiedDate;
                responseDisplayRecord.type = imageData.type.toString();
                responseDisplayRecord.subtype = imageData.subtype.toString();
                responseDisplayRecord.httpResponse = maximoResponse.httpResponse;
                responseDisplayRecord.httpResponseHeaders = maximoResponse.httpResponseHeaders;

                if (maximoResponse.owningOrgRef != null) {
                    responseDisplayRecord.owningNodeName = maximoResponse.owningOrgRef.name;
                    responseDisplayRecord.owningNodeIdentifier = maximoResponse.owningOrgRef.nodeIdentifier;
                }

                responseDisplayRecord.transformationStatus = transformOldStatus(maximoResponse.transformationStatus);
                responseDisplayRecord.transformationStatusDetails = maximoResponse.transformationStatusDetails;
                responseDisplayRecord.transmissionStatus = transformOldStatus(maximoResponse.transmissionStatus);
                responseDisplayRecord.transmissionStatusDetails = maximoResponse.transmissionStatusDetails;
                responseDisplayRecord.transmitFilename = maximoResponse.transmitFilename;

                setResponseDisplayRecordAuditFields(responseDisplayRecord, responseAudit);

                if (responseDisplayRecords.get() == null) {
                    responseDisplayRecords.set(new ArrayList<>());
                }

                responseDisplayRecords.get().add(responseDisplayRecord);
            }
        });

        if (responseDisplayRecords.get() == null) {
            responseDisplayRecords.set(new ArrayList<>());
        }

        return responseDisplayRecords.get();
    }

    private List<ResponseDisplayRecord> getGenericResponseDisplayList(Date starDate,
                                                                      Date endDate,
                                                                      String type,
                                                                      String subtype) {
        AtomicReference<List<ResponseDisplayRecord>> responseDisplayRecords = new AtomicReference<>();
        List<ResponseAudit> responseAuditList = getResponseListForDisplay(starDate, endDate, type, subtype);

        responseAuditList.stream().forEach(responseAudit -> {
            CommunicationResponse communicationResponse = null;
            ImageData imageData = microservice.getImageDataById(responseAudit.imageDataId);

            if (Objects.nonNull(imageData) && responseAudit.directionType.equals(EDirectionType.OUTBOUND)) {
                communicationResponse =
                        communicationsResponseService.getCommunicationResponseByImageDataId(responseAudit.imageDataId);
            }

            if (Objects.nonNull(imageData)) {
                ResponseDisplayRecord responseDisplayRecord = new ResponseDisplayRecord();
                responseDisplayRecord.afterImage = imageData.afterImage;
                responseDisplayRecord.beforeImage = imageData.beforeImage;
                responseDisplayRecord.processDate = imageData._metadata.modifiedDate;
                responseDisplayRecord.type = imageData.type.toString();
                responseDisplayRecord.subtype = imageData.subtype.toString();

                if (Objects.nonNull(communicationResponse)) {
                    responseDisplayRecord.httpResponse = communicationResponse.httpResponse;
                    responseDisplayRecord.httpResponseHeaders = communicationResponse.httpResponseHeaders;
                    responseDisplayRecord.transformationStatus = transformOldStatus(communicationResponse.transformationStatus);
                    responseDisplayRecord.transformationStatusDetails = communicationResponse.transformationStatusDetails;
                    responseDisplayRecord.transmissionStatus = transformOldStatus(communicationResponse.transmissionStatus);
                    responseDisplayRecord.transmissionStatusDetails = communicationResponse.transmissionStatusDetails;
                    responseDisplayRecord.transmitFilename = communicationResponse.transmitFilename;

                    if (StringUtil.isBlankOrNull(responseDisplayRecord.transmitFilename)) {
                        responseDisplayRecord.transmitFilename = responseAudit.targetFilename;
                        responseDisplayRecord.transmissionStatus = responseAudit.transmissionStatus;
                        responseDisplayRecord.transmissionStatusDetails = responseAudit.transmissionStatusDetails;
                        responseDisplayRecord.transformationStatus = transformOldStatus(responseAudit.transformationStatus);
                        responseDisplayRecord.transformationStatusDetails = responseAudit.transformationStatusDetails;
                    }
                } else {
                    responseDisplayRecord.transmitFilename = responseAudit.targetFilename;
                    responseDisplayRecord.transmissionStatus = responseAudit.transmissionStatus;
                    responseDisplayRecord.transmissionStatusDetails = responseAudit.transmissionStatusDetails;
                    responseDisplayRecord.transformationStatus = transformOldStatus(responseAudit.transformationStatus);
                    responseDisplayRecord.transformationStatusDetails = responseAudit.transformationStatusDetails;
                }

                setResponseDisplayRecordAuditFields(responseDisplayRecord, responseAudit);

                if (responseDisplayRecords.get() == null) {
                    responseDisplayRecords.set(new ArrayList<>());
                }

                responseDisplayRecords.get().add(responseDisplayRecord);
            }
        });

        if (responseDisplayRecords.get() == null) {
            responseDisplayRecords.set(new ArrayList<>());
        }

        return responseDisplayRecords.get();
    }

    public ResponseDisplayRecord dismissResponseAuditRecord(ResponseDisplayRecord responseDisplayRecord) {
        ResponseAudit responseAudit = responseAuditService.getResponseAuditById(responseDisplayRecord.responseAuditId);

        if (Objects.isNull(responseAudit)) {
            throw new ApplicationException(
                    String.format("ResponseAudit %s not found", responseDisplayRecord.responseAuditId));
        }

        if (Objects.nonNull(responseDisplayRecord.dismissErrorDate)) {
            responseAudit.dismissErrorDate = responseDisplayRecord.dismissErrorDate;
        } else {
            responseAudit.dismissErrorDate = dateUtil.getCurrentUTCDate();
            responseDisplayRecord.dismissErrorDate = responseAudit.dismissErrorDate;
        }

        responseDisplayRecord.dismissErrorIndicator = true;
        responseAudit.dismissErrorIndicator = true;

        if (!StringUtil.isBlankOrNull(responseDisplayRecord.dismissErrorUserId)) {
            responseAudit.dismissErrorUserId = responseDisplayRecord.dismissErrorUserId;
        } else {
            responseAudit.dismissErrorUserId = getCurrentUser().profile.getFullName();
            responseDisplayRecord.dismissErrorUserId = responseAudit.dismissErrorUserId;
        }

        responseAuditService.saveResponseAudit(responseAudit);

        return responseDisplayRecord;
    }

    private void setResponseDisplayRecordAuditFields(ResponseDisplayRecord responseDisplayRecord,
                                                     ResponseAudit responseAudit) {
        if (Objects.nonNull(responseAudit)) {
            responseDisplayRecord.responseUuid = responseAudit.requestUuid;

            responseDisplayRecord.direction = responseAudit.directionType.getDisplayText();

            responseDisplayRecord.dismissibleErrorIndicator = responseAudit.dismissibleErrorInd;

            if (Objects.nonNull(responseAudit.dismissErrorDate)) {
                responseDisplayRecord.dismissErrorDate = responseAudit.dismissErrorDate;
            }

            if (Objects.nonNull(responseAudit.dismissErrorIndicator)) {
                responseDisplayRecord.dismissErrorIndicator = responseAudit.dismissErrorIndicator;
            }

            responseDisplayRecord.dismissErrorUserId = !StringUtil.isBlankOrNull(responseAudit.dismissErrorUserId)
                    ? responseAudit.dismissErrorUserId : "";
            responseDisplayRecord.responseAuditId = responseAudit.getId();

            responseDisplayRecord.auditDate = responseAudit.auditDate;
            responseDisplayRecord.callNumber = responseAudit.callNumber;
            responseDisplayRecord.contractNumber = responseAudit.contractNumber;
            responseDisplayRecord.userId = responseAudit.userId;
            responseDisplayRecord.sourceOfSupplyCode = responseAudit.sourceOfSupplyCode;

            if (Objects.nonNull(responseAudit.owningOrgRef)) {
                responseDisplayRecord.owningNodeName = responseAudit.owningOrgRef.name;
                responseDisplayRecord.owningNodeIdentifier =
                        StringUtil.isBlankOrNull(responseAudit.owningOrgRef.nodeIdentifier)
                                ? responseAudit.owningOrgRef.name
                                : responseAudit.owningOrgRef.nodeIdentifier;
            }
        }
    }

    public List<String> getRequestTypes() {
        return ERequestType.getDisplayTextList();
    }

    public List<String> getRequestSubtypes() {
        return ERequestSubtype.getDisplayTextList();
    }

    public String transformOldStatus(String status) {
        String returnValue = status;

        if (StringUtil.safeEqualsIgnoreCase(status, TranslationConstants.TRANSLATION_FORMAT_GOOD)
                || StringUtil.safeEqualsIgnoreCase(status, TransmitConstants.TRANSMIT_GOOD)) {
            returnValue = "Success";
        } else if (StringUtil.safeEqualsIgnoreCase(status, TranslationConstants.TRANSLATION_FORMAT_FAIL)
                || StringUtil.safeEqualsIgnoreCase(status, TransmitConstants.TRANSMIT_FAILED)) {
            returnValue = "Failure";
        }

        return returnValue;
    }

    private List<ResponseDisplayRecord> processForGfebs(Date startDate,
                                                        Date endDate,
                                                        String type,
                                                        String subtype) {
        List<ResponseDisplayRecord> gfebsList = new ArrayList<>();
        ERequestType requestTypeGfebs = ERequestType.GFEBS;

        if (StringUtil.isEmptyOrNull(type)) {
            if (StringUtil.isEmptyOrNull(subtype)) {
                gfebsList = getGenericResponseDisplayList(startDate, endDate, requestTypeGfebs.legacyValue, subtype);
            } else if (subtype.startsWith("Gfebs")) {
                gfebsList = getGenericResponseDisplayList(startDate,
                        endDate,
                        requestTypeGfebs.legacyValue,
                        determineGfebsSubtype(subtype));
            }
        } else if (requestTypeGfebs.equalsName(type)) {
            if (!StringUtil.isEmptyOrNull(subtype)) {
                String subTypeToUse = determineGfebsSubtype(subtype);

                gfebsList = getGenericResponseDisplayList(
                        startDate, endDate, requestTypeGfebs.legacyValue, subTypeToUse);
            } else {
                gfebsList = getGenericResponseDisplayList(
                        startDate, endDate, requestTypeGfebs.legacyValue, subtype);
            }
        }

        return gfebsList;
    }

    public String determineGfebsSubtype(String subtype) {
        String gfebsSubtype = "GFEBS_";
        final String subtypePattern = "%s%s%s";

        if (subtype.contains("2494")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "FUNDING_SOURCE_", ERequestSubtype.GFEBS_FUNDING_SOURCE_2494.legacyValue);
        } else if (subtype.contains("2128")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "OBLIGATION_", ERequestSubtype.GFEBS_OBLIGATION_2128.legacyValue);
        } else if (subtype.contains("2064")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "COST_ALLOCATION_", ERequestSubtype.GFEBS_COST_ALLOCATION_2064.legacyValue);
        } else if (subtype.contains("2090")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "PURCHASE_REQUISITION_", ERequestSubtype.GFEBS_PURCHASE_REQUISITION_2090.legacyValue);
        } else if (subtype.contains("2091")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "PURCHASE_ORDER_", ERequestSubtype.GFEBS_PURCHASE_ORDER_2091.legacyValue);
        } else if (subtype.contains("2503")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "ASSET_MASTER_", ERequestSubtype.GFEBS_ASSET_MASTER_2503.legacyValue);
        } else if (subtype.contains("40")) {
            gfebsSubtype = String.format(subtypePattern, gfebsSubtype, "ACKNOWLEDGEMENT_", ERequestSubtype.GFEBS_ACKNOWLEDGEMENT_40XX.legacyValue);
        } else {
            gfebsSubtype = subtype;
        }

        return gfebsSubtype;
    }

    private List<ResponseDisplayRecord> processForGenericType(Date startDate,
                                                              Date endDate,
                                                              String type,
                                                              String subtype,
                                                              ERequestType requestType,
                                                              String desiredType) {
        List<ResponseDisplayRecord> genericDisplayList = new ArrayList<>();
        ERequestType requestTypeGeneric = requestType;

        if (StringUtil.isEmptyOrNull(type)) {
            if (StringUtil.isEmptyOrNull(subtype)) {
                genericDisplayList = getGenericResponseDisplayList(startDate, endDate,
                        StringUtil.safeToUppercase(requestTypeGeneric.legacyValue), subtype);
            } else if (subtype.startsWith(desiredType)) {
                genericDisplayList = getGenericResponseDisplayList(startDate,
                        endDate,
                        StringUtil.safeToUppercase(requestTypeGeneric.legacyValue),
                        determineGenericSubtype(subtype));
            }
        } else if (requestTypeGeneric.equalsName(type)) {
            if (!StringUtil.isEmptyOrNull(subtype)) {
                String subTypeToUse = determineGenericSubtype(subtype);

                genericDisplayList = getGenericResponseDisplayList(
                        startDate, endDate, StringUtil.safeToUppercase(requestTypeGeneric.legacyValue), subTypeToUse);
            } else {
                genericDisplayList = getGenericResponseDisplayList(
                        startDate, endDate, StringUtil.safeToUppercase(requestTypeGeneric.legacyValue), subtype);
            }
        }

        return genericDisplayList;
    }

    public String determineGenericSubtype(String subtype) {
        return StringUtil.safeToUppercase(subtype).replace(" ", "_");
    }
}
