package logicole.servers.communications.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.maximo.*;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.jsontransformation.JsonTransformationUtil;
import logicole.servers.communications.utils.XmlDocumentUtil;
import logicole.servers.communications.utils.XmlValidator;
import org.xml.sax.SAXException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class CommunicationsMaximoTranslationManager extends BaseManager {
    private static final String MAXIMO_DATE_REGEX_PATTERN =
        "^[0-9]{4}-([A-G]|J|[L-P]|[R-V]|Y){3}-(3[01]|[12][0-9]|0[1-9]|[1-9])$";
    private static final String MAXIMO_DATE_TIME_REGEX_PATTERN =
        "^[0-9]{4}-([A-G]|J|[L-P]|[R-V]|Y){3}-(3[01]|[12][0-9]|0[1-9]|[1-9]) ([01][0-9]{1}|[2][0-4]):([0-5][0-9]{1})$";

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private XmlValidator xmlValidator;
    @Inject
    private CommunicationsAdminManager communicationsAdminManager;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private JsonTransformationUtil jsonTransformationUtil;
    @Inject
    private CommunicationsResponseManager communicationsResponseManager;
    @Inject
    private XmlUtil xmlUtil;
    @Inject
    private ResponseAuditManager responseAuditManager;

    public CommunicationsMaximoResponse translateMaximoOutboundWorkRequest(MaximoWorkRequestOutboundWrapper wrWrapper) {

        String translationFailureText = "Validation error - The generated XML was not valid.";
        boolean documentIsValid;
        String maximoXml = null;
        final MaximoDocumentFactory factory = new MaximoDocumentFactory();
        MaximoDocument document = factory.createMaximoDocument();
        document.workRequest = factory.createMaximoDocumentWorkrequest();
        document.docInfo = factory.createMaximoDocumentDocInfo();
        AtomicReference<List<MaximoDocument.WORKREQUEST.WORKPERFORMED>> listOfWorkPerformed = new AtomicReference<>();

        document.docInfo.action = wrWrapper.maximoWorkRequest.docInfo.action;
        document.docInfo.version = wrWrapper.maximoWorkRequest.docInfo.version;
        document.docInfo.timestamp = StringUtil.safeToUppercase(
            EDateTimeFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.docInfo.timestamp));
        document.docInfo.feedbackEmail = wrWrapper.maximoWorkRequest.docInfo.feedbackEmail;
        document.docInfo.source = wrWrapper.maximoWorkRequest.docInfo.source;
        document.docInfo.senderName = wrWrapper.maximoWorkRequest.docInfo.senderName;
        document.docInfo.feedbackEmail = wrWrapper.maximoWorkRequest.docInfo.feedbackEmail;
        document.docInfo.changeBy = wrWrapper.maximoWorkRequest.docInfo.changeBy;

        document.workRequest.workReqNum = wrWrapper.maximoWorkRequest.workReqNum;
        document.workRequest.workOrder = wrWrapper.maximoWorkRequest.workOrder;
        document.workRequest.subject = wrWrapper.maximoWorkRequest.subject;
        document.workRequest.workReqDesc = wrWrapper.maximoWorkRequest.workReqDesc;
        document.workRequest.facilityNum = wrWrapper.maximoWorkRequest.facilityNum;
        document.workRequest.rpuid = wrWrapper.maximoWorkRequest.rpuid;
        document.workRequest.installName = wrWrapper.maximoWorkRequest.installName;
        document.workRequest.rpieIndexNum = wrWrapper.maximoWorkRequest.rpieIndexNum;
        document.workRequest.localRoomNum = wrWrapper.maximoWorkRequest.localRoomNum;
        document.workRequest.otherWorkLoc = wrWrapper.maximoWorkRequest.otherWorkLoc;
        document.workRequest.eorCode = wrWrapper.maximoWorkRequest.eorCode;
        document.workRequest.estEqCost = safeGetBigDecimalValueFromMonetaryValue(wrWrapper.maximoWorkRequest.estEqCost);
        document.workRequest.estLabCost = safeGetBigDecimalValueFromMonetaryValue(wrWrapper.maximoWorkRequest.estLabCost);
        document.workRequest.estMatCost = safeGetBigDecimalValueFromMonetaryValue(wrWrapper.maximoWorkRequest.estMatCost);
        document.workRequest.reqCompleteDate = StringUtil.safeToUppercase(
            EDateFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.reqCompleteDate));
        document.workRequest.woPriority = wrWrapper.maximoWorkRequest.woPriority;
        document.workRequest.leadcraft = wrWrapper.maximoWorkRequest.leadcraft;
        document.workRequest.failureCode = wrWrapper.maximoWorkRequest.failureCode;
        document.workRequest.workReqStat = wrWrapper.maximoWorkRequest.workReqStat;
        document.workRequest.statusChangeDate = StringUtil.safeToUppercase(
            EDateFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.statusChangeDate));
        document.workRequest.actionText = wrWrapper.maximoWorkRequest.actionText;
        document.workRequest.estComplete = StringUtil.safeToUppercase(
            EDateFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.estCompleteDate));
        document.workRequest.estStartDate = StringUtil.safeToUppercase(
            EDateFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.estStartDate));
        document.workRequest.requestDate = StringUtil.safeToUppercase(
            EDateFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.requestDate));
        document.workRequest.requesterName = wrWrapper.maximoWorkRequest.requesterName;
        document.workRequest.requesterPhone = wrWrapper.maximoWorkRequest.requesterPhone;
        document.workRequest.completionDate = StringUtil.safeToUppercase(
            EDateFormat.MAXIMO.format(wrWrapper.maximoWorkRequest.completionDate));
        document.workRequest.completionTime = wrWrapper.maximoWorkRequest.completionTime;
        document.workRequest.assignmentOrg = wrWrapper.maximoWorkRequest.assignmentOrg;
        document.workRequest.closeoutReason = wrWrapper.maximoWorkRequest.closeoutReason;
        document.workRequest.specialtyShop = wrWrapper.maximoWorkRequest.specialtyShop;
        document.workRequest.classType = wrWrapper.maximoWorkRequest.classType;
        document.workRequest.priorityGroup = wrWrapper.maximoWorkRequest.priorityGroup;

        if (null != wrWrapper.maximoWorkRequest.workPerformedList) {
            wrWrapper.maximoWorkRequest.workPerformedList.stream().forEach(wp -> {
                MaximoDocument.WORKREQUEST.WORKPERFORMED workPerformed = factory.createMaximoDocumentWorkrequestWorkPerformed();
                workPerformed.actEqCost = wp.actEqCost.getBigDecimalVal();
                workPerformed.actLabCost = wp.actLabCost.getBigDecimalVal();
                workPerformed.actMatCost = wp.actMatCost.getBigDecimalVal();
                workPerformed.eorCode = wp.eorCode;
                workPerformed.hoursSpent = wp.hoursSpent;
                workPerformed.leadcraft = wp.leadcraft;
                workPerformed.performedService = wp.performedService;
                workPerformed.performedServiceDate = StringUtil.safeToUppercase(
                    EDateFormat.MAXIMO.format(wp.performedServiceDate));
                workPerformed.rpieIndexNum = wp.rpieIndexNum;

                if (listOfWorkPerformed.get() == null) {
                    listOfWorkPerformed.set(new ArrayList<>());
                }

                listOfWorkPerformed.get().add(workPerformed);
            });

            if (listOfWorkPerformed.get() != null && !listOfWorkPerformed.get().isEmpty()) {
                document.workRequest.workPerformed = listOfWorkPerformed.get();
            }
        }

        try {
            maximoXml = xmlUtil.serialize(document, true);
            maximoXml = XmlDocumentUtil.cleanXml(maximoXml, false);
            maximoXml = XmlDocumentUtil.addXmlVersion(maximoXml, true, XmlDocumentUtil.EXmlVersionType.E);

            documentIsValid = xmlValidator.validate(XmlValidator.MAXIMO_XSD, maximoXml);
        } catch (IOException | SAXException ex) {
            translationFailureText = String.format("Error parsing Maximo work request XML - %s", ex);
            documentIsValid = false;
            logger.error("An error occured attempting to validate the outbound Maximo work request.", ex);
        }

        String responseString = "";

        wrWrapper.maximoResponse.responseType = ERequestType.CMMS;
        wrWrapper.maximoResponse.responseSubtype = ERequestSubtype.CMMS_WORKREQUEST;
        wrWrapper.maximoResponse.requestUuid = wrWrapper.imageData.responseUuid;
        wrWrapper.maximoResponse.maximoWorkRequest = wrWrapper.maximoWorkRequest;

        if (!documentIsValid) {
            wrWrapper.maximoResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            wrWrapper.maximoResponse.transformationStatusDetails =
                "Maximo work request translation failed. " + translationFailureText;
            wrWrapper.imageData = communicationsAdminManager.saveImageData(wrWrapper.imageData);
            wrWrapper.maximoResponse.imageDataId = wrWrapper.imageData.getId();

            try {
                responseString = jsonUtil.serialize(wrWrapper.maximoResponse);
            }catch (IOException ex) {
                logger.error("Unable to serialize Maximo Work Request Response.", ex);
            }

            communicationsQueueManager.addResponseToQueue(responseString,
                CommunicationsQueueManager.MAXIMO_WORK_REQUEST_RESPONSE_QUEUE);
        } else {
            wrWrapper.maximoResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
            wrWrapper.maximoResponse.transformationStatusDetails = "Maximo work request translated successfully";
            wrWrapper.maximoResponse.payload = maximoXml;
        }

        return wrWrapper.maximoResponse;
    }

    public CommunicationsMaximoResponse translateMaximoInboundWorkOrder(MaximoWorkOrderInboundWrapper woWrapper) {
        String responseString = "";
        boolean documentIsValid;
        String maximoXml = null;
        MaximoWorkRequest workOrder = new MaximoWorkRequest();
        ImageData imageData = new ImageData();
        CommunicationsMaximoResponse workOrderResponse = new CommunicationsMaximoResponse();
        MaximoDocument document = woWrapper.maximoWorkOrder;

        try {
            maximoXml = xmlUtil.serialize(document, false);
            imageData.beforeImage = maximoXml;
            imageData.type = ERequestType.CMMS;
            imageData.subtype = ERequestSubtype.CMMS_WORKORDER;
            imageData.nodeId = woWrapper.owningOrgRef.id;

            documentIsValid = xmlValidator.validate(XmlValidator.MAXIMO_XSD, maximoXml);
        } catch (IOException | SAXException ex) {
            documentIsValid = false;
            logger.error("An error occured attempting to validate the inbound Maximo work order.", ex);
            workOrderResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            workOrderResponse.transformationStatusDetails = String.format("Unable to validate XML: %s", ex);
        }

        imageData.responseUuid = stringUtil.getUUID();

        workOrderResponse.responseType = ERequestType.CMMS;
        workOrderResponse.responseSubtype = ERequestSubtype.CMMS_WORKORDER;
        workOrderResponse.requestUuid = imageData.responseUuid;
        workOrderResponse.maximoWorkRequest = workOrder;
        workOrderResponse.owningOrgRef = woWrapper.owningOrgRef;
        workOrderResponse.userId = woWrapper.userId;

        if (documentIsValid && populateWorkOrderJson(workOrder, document)) {

            String afterImage = "";

            try {
                afterImage = jsonUtil.serialize(workOrder);
                afterImage = jsonTransformationUtil
                    .transformJsonString(afterImage, JsonTransformationUtil.REMOVE_MAXIMO_TAGS_WITH_NULL_VALUE_SPEC);

                workOrder = jsonUtil.deserialize(afterImage, MaximoWorkRequest.class);
                workOrderResponse.maximoWorkRequest = workOrder;

                imageData.afterImage = afterImage;

                workOrderResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_GOOD;
                workOrderResponse.transformationStatusDetails = "Maximo work order translated successfully";
            }catch (IOException ex) {
                logger.error("Unable to serialize Maximo Work Order.", ex);
                workOrderResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                if (StringUtil.isBlankOrNull(workOrderResponse.transformationStatusDetails)) {
                    workOrderResponse.transformationStatusDetails = String.format("Maximo work order failed to translate successfully: %s", ex);
                } else {
                    workOrderResponse.transformationStatusDetails =
                            String.format("%s%nMaximo work order failed to translate successfully: %s",
                                    workOrderResponse.transformationStatusDetails, ex);
                }
            }
        } else {
            documentIsValid = false;
            workOrderResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            if (StringUtil.isBlankOrNull(workOrderResponse.transformationStatusDetails)) {
                workOrderResponse.transformationStatusDetails = "Maximo work order failed to translated successfully";
            } else {
                workOrderResponse.transformationStatusDetails =
                        String.format("%s%nMaximo work order failed to translated successfully",
                                workOrderResponse.transformationStatusDetails);
            }
        }

        imageData = communicationsAdminManager.saveImageData(imageData);
        workOrderResponse.imageDataId = imageData.getId();

        try {
            responseString = jsonUtil.serialize(workOrderResponse);
        }catch (IOException ex) {
            logger.error("Unable to serialize Maximo Work Order Response.", ex);
        }

        workOrderResponse = communicationsResponseManager.saveMaximoResponse(workOrderResponse);
        responseAuditManager.auditMaximo(workOrderResponse);

        communicationsQueueManager.addResponseToQueue(responseString,
            CommunicationsQueueManager.MAXIMO_WORK_REQUEST_RESPONSE_QUEUE);

        if (!documentIsValid) {
            throw new ApplicationException(String.format("Error translating Maximo Work Order %s",
                document.workRequest.workReqNum));
        }

        return workOrderResponse;
    }

    public boolean populateWorkOrderJson(MaximoWorkRequest workOrder, MaximoDocument document) {
        AtomicReference<List<MaximoWorkPerformed>> listOfWorkPerformed = new AtomicReference<>();
        AtomicBoolean documentIsValid = new AtomicBoolean();
        documentIsValid.set(true);

        workOrder.docInfo = new MaximoDocInfo();
        workOrder.workPerformedList = new ArrayList<>();
        workOrder.docInfo.action = document.docInfo.action;
        workOrder.docInfo.version = document.docInfo.version;
        try {
            workOrder.docInfo.timestamp = convertWorkOrderStringDateToDate(document.docInfo.timestamp);
        } catch (ParseException ex) {
            logger.error(String.format("The work order timestamp (%s) value is invalid.", document.docInfo.timestamp));
            documentIsValid.set(false);
        }
        workOrder.docInfo.source = document.docInfo.source;
        workOrder.docInfo.senderName = document.docInfo.senderName;
        workOrder.docInfo.feedbackEmail = document.docInfo.feedbackEmail;
        workOrder.docInfo.changeBy = document.docInfo.changeBy;

        workOrder.workReqNum = document.workRequest.workReqNum;
        workOrder.workOrder = document.workRequest.workOrder;
        workOrder.subject = document.workRequest.subject;
        workOrder.workReqDesc = document.workRequest.workReqDesc;
        workOrder.facilityNum = document.workRequest.facilityNum;
        workOrder.rpuid = document.workRequest.rpuid;
        workOrder.installName = document.workRequest.installName;
        workOrder.localRoomNum = document.workRequest.localRoomNum;
        workOrder.otherWorkLoc = document.workRequest.otherWorkLoc;
        workOrder.rpieIndexNum = document.workRequest.rpieIndexNum;
        workOrder.eorCode = document.workRequest.eorCode;
        workOrder.requesterName = document.workRequest.requesterName;
        workOrder.requesterPhone = document.workRequest.requesterPhone;
        try {
            workOrder.reqCompleteDate = convertWorkOrderStringDateToDate(document.workRequest.reqCompleteDate);
        } catch (ParseException ex) {
            logger.error(String.format("The work order reqCompleteDate (%s) value is invalid.",
                document.workRequest.reqCompleteDate));
            documentIsValid.set(false);
        }
        workOrder.specialtyShop = document.workRequest.specialtyShop;
        workOrder.classType = document.workRequest.classType;
        workOrder.priorityGroup = document.workRequest.priorityGroup;
        workOrder.workReqStat = document.workRequest.workReqStat;
        try {
            workOrder.statusChangeDate = convertWorkOrderStringDateToDate(document.workRequest.statusChangeDate);
        } catch (ParseException ex) {
            logger.error(String.format("The work order statusChangeDate (%s) value is invalid.",
                document.workRequest.statusChangeDate));
            documentIsValid.set(false);
        }
        try {
            workOrder.requestDate = convertWorkOrderStringDateToDate(document.workRequest.requestDate);
        } catch (ParseException ex) {
            logger.error(String.format("The work order requestDate (%s) value is invalid.",
                document.workRequest.requestDate));
            documentIsValid.set(false);
        }
        workOrder.failureCode = document.workRequest.failureCode;
        workOrder.leadcraft = document.workRequest.leadcraft;
        workOrder.woPriority = document.workRequest.woPriority;
        workOrder.workType = document.workRequest.workType;
        workOrder.estEqCost = new MonetaryValue(document.workRequest.estEqCost);
        workOrder.estMatCost = new MonetaryValue(document.workRequest.estMatCost);
        workOrder.estLabCost = new MonetaryValue(document.workRequest.estLabCost);
        workOrder.actionText = document.workRequest.actionText;
        try {
            workOrder.estCompleteDate = convertWorkOrderStringDateToDate(document.workRequest.estComplete);
            workOrder.estStartDate = convertWorkOrderStringDateToDate(document.workRequest.estStartDate);
            workOrder.completionDate = convertWorkOrderStringDateToDate(document.workRequest.completionDate);
        } catch (ParseException ex) {
            logger.error("The work order contains an invalid date. Check the estComplete date, the estStartDate and the completionDate.");
            documentIsValid.set(false);
        }
        workOrder.completionTime = document.workRequest.completionTime;
        workOrder.assignmentOrg = document.workRequest.assignmentOrg;
        workOrder.closeoutReason = document.workRequest.closeoutReason;

        if (null != document.workRequest.workPerformed) {
            document.workRequest.workPerformed.stream().forEach(wp -> {
                MaximoWorkPerformed workPerformed = new MaximoWorkPerformed();
                workPerformed.actEqCost = new MonetaryValue(wp.actEqCost);
                workPerformed.actLabCost = new MonetaryValue(wp.actLabCost);
                workPerformed.actMatCost = new MonetaryValue(wp.actMatCost);
                workPerformed.eorCode = wp.eorCode;
                workPerformed.hoursSpent = wp.hoursSpent;
                workPerformed.leadcraft = wp.leadcraft;
                workPerformed.performedService = wp.performedService;
                try {
                    workPerformed.performedServiceDate = convertWorkOrderStringDateToDate(wp.performedServiceDate);
                } catch (ParseException ex) {
                    logger.error(String.format("The work order performedServiceDate (%s) value is invalid.",
                        wp.performedServiceDate));
                    documentIsValid.set(false);
                }
                workPerformed.rpieIndexNum = wp.rpieIndexNum;

                if (listOfWorkPerformed.get() == null) {
                    listOfWorkPerformed.set(new ArrayList<>());
                }

                listOfWorkPerformed.get().add(workPerformed);
            });

            if (listOfWorkPerformed.get() != null && !listOfWorkPerformed.get().isEmpty()) {
                workOrder.workPerformedList = listOfWorkPerformed.get();
            }
        }

        return documentIsValid.get();
    }

    public Date convertWorkOrderStringDateToDate(String workOrderDate) throws ParseException {
        Date woDate;

        if (!StringUtil.isEmptyOrNull(workOrderDate)) {
            Pattern datePattern = Pattern.compile(MAXIMO_DATE_REGEX_PATTERN);
            Matcher dateMatcher = datePattern.matcher(workOrderDate);
            Pattern datePlusTimePattern = Pattern.compile(MAXIMO_DATE_TIME_REGEX_PATTERN);
            Matcher datePlusTimeMatcher = datePlusTimePattern.matcher(workOrderDate);

            if (dateMatcher.matches()) {
                woDate = EDateFormat.MAXIMO.parse(workOrderDate);
            } else if (datePlusTimeMatcher.matches()) {
                woDate = EDateTimeFormat.MAXIMO.parse(workOrderDate);
            } else {
                throw new ParseException(workOrderDate, 0);
            }
        } else {
            woDate = null;
        }

        return woDate;
    }

    public BigDecimal safeGetBigDecimalValueFromMonetaryValue(MonetaryValue monetaryValue) {
        BigDecimal returnValue = null;
        if (Objects.nonNull(monetaryValue)) {
            returnValue = monetaryValue.getBigDecimalVal();
        }

        return returnValue;
    }
}
