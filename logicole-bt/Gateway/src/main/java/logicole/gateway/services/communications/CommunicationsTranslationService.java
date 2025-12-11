package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsTranslationMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.TranslationConstants;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.finance.FinanceObject;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.maximo.MaximoWorkOrderInboundWrapper;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequestOutboundWrapper;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityAllocationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityAllocationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityConfigurationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityConfigurationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityFunctionTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityFunctionWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityMeasurementTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityMeasurementWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityOccupancyTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityOccupancyWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityPermitTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityPermitWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityReviewTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityReviewWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertyWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteWrapper;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.response.LogicoleQuickResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.communications.translationrequests.ExpenseSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.SubmitRequest;
import logicole.common.datamodels.communications.translationrequests.TranslationInput;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.datamodels.finance.output.Expense;
import logicole.common.datamodels.finance.output.Obligations;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.sale.seller.BuyerSellerAccount;
import logicole.common.datamodels.sale.seller.CustomerContract;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.referencedata.PackageUnitService;
import logicole.gateway.services.finance.FinanceAdminService;
import logicole.gateway.services.order.BuyerService;
import logicole.gateway.services.order.OrderService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;
import logicole.gateway.services.realproperty.InstallationService;
import logicole.gateway.services.realproperty.RealPropertyLookupService;
import logicole.gateway.services.sale.SellerService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class CommunicationsTranslationService extends BaseGatewayService<ICommunicationsTranslationMicroserviceApi> {
    public static final String DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG = ") did not translate successfully";

    @Inject
    BuyerService buyerService;

    @Inject
    CommunicationsAdminService communicationsAdminService;

    @Inject
    CommunicationsResponseService communicationsResponseService;

    @Inject
    FacilityService facilityService;

    @Inject
    InstallationService installationService;

    @Inject
    OrderService orderService;

    @Inject
    OrganizationService organizationService;

    @Inject
    PackageUnitService packageUnitService;

    @Inject
    RealPropertyLookupService realPropertyLookupService;

    @Inject
    SellerService sellerService;

    @Inject
    ResponseAuditService responseAuditService;

    @Inject
    CommunicationsTransmitService communicationsTransmitService;

    @Inject
    FinanceAdminService financeAdminService;

    @Inject
    EntityGlobalLocatorNumberService eglnService;

    @Inject
    private DateUtil dateUtil;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private StringUtil stringUtil;

    public CommunicationsTranslationService() {
        super("CommunicationsTranslation");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public ExpenseSubmitRequest translateExpense812(Expense expense) {
        String responseUuid = stringUtil.getUUID();
        ExpenseSubmitRequest expenseSubmitRequest = new ExpenseSubmitRequest();
        expenseSubmitRequest.financialObject = new FinanceObject();
        expenseSubmitRequest.responseAudit = new ResponseAudit();
        expenseSubmitRequest.expense = expense;
        expenseSubmitRequest.communicationResponse = new CommunicationResponse();
        expenseSubmitRequest.communicationResponse.requestUuid = responseUuid;
        expenseSubmitRequest.communicationResponse.responseType = ERequestType.EXPENSE;
        expenseSubmitRequest.communicationResponse.submitDate = dateUtil.getCurrentUTCDate();
        expenseSubmitRequest.communicationResponse.userId = getCurrentUser().profile.getFullName();
        expenseSubmitRequest.responseAudit.responseType = ERequestType.EXPENSE;

        expenseSubmitRequest = getAndTestInitialExpenseData(expense, expenseSubmitRequest);

        if (expenseSubmitRequest.communicationResponse.responseSubtype.equals(ERequestSubtype.EXPENSE_812)) {
            expenseSubmitRequest.financialObject.systemId = "DFS";
            expenseSubmitRequest.financialObject.docType = expenseSubmitRequest.communicationResponse.responseSubtype.legacyValue;
            // TODO: Gather any other pieces needed to transform the obligation. Right now I don't know what they are. Need
            //       Info from the Finance group. Then uncomment out the line of code below

            //expenseSubmitRequest = microservice.translateExpense812(expenseSubmitRequest);
        }

        expenseSubmitRequest.responseAudit.responseSubtype = expenseSubmitRequest.communicationResponse.responseSubtype;

        return expenseSubmitRequest;
    }

    public ExpenseSubmitRequest getAndTestInitialExpenseData(Expense expense,
                                                             ExpenseSubmitRequest expenseSubmitRequest) {
        boolean continueTesting = true;
        expenseSubmitRequest.order = orderService.getOrderById(expense.orderInformationRef.getId());

        if (Objects.nonNull(expenseSubmitRequest.order)) {
            expenseSubmitRequest.buyer = buyerService.getBuyerByBuyerId(expense.buyerRef.getId());
        } else {
            continueTesting = false;
            expenseSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            expenseSubmitRequest.communicationResponse.transformationStatusDetails = "Unable to translate expense - there is no associated order.";
        }

        if (continueTesting && Objects.nonNull(expenseSubmitRequest.buyer)) {
            expenseSubmitRequest.organization = organizationService.getOrganization(expenseSubmitRequest.buyer.nodeRef.getId());
        } else {
            continueTesting = false;
            expenseSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            expenseSubmitRequest.communicationResponse.transformationStatusDetails = "Unable to translate expense - there is no associated buyer.";
        }

        if (continueTesting && Objects.nonNull(expenseSubmitRequest.organization)) {
            if (!StringUtil.isBlankOrNull(expenseSubmitRequest.organization.milServiceId)
                    && StringUtil.safeEqualsIgnoreCase(expenseSubmitRequest.organization.milServiceId, "AF")) {
                expenseSubmitRequest.communicationResponse.responseSubtype = ERequestSubtype.OBLIGATION_821;
                setEdiSeparators(expenseSubmitRequest, expenseSubmitRequest.communicationResponse);
            } else {
                expenseSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                expenseSubmitRequest.communicationResponse.transformationStatusDetails = "Only Air Force (SMAS) obligations are supported at this time.";
            }
        } else {
            expenseSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            expenseSubmitRequest.communicationResponse.transformationStatusDetails =
                    "Unable to translate expense - there is no organization associated to the buyer.";
        }

        return expenseSubmitRequest;
    }

    public ObligationSubmitRequest translateObligation821(Obligations obligations) {
        String responseUuid = stringUtil.getUUID();
        ObligationSubmitRequest obligationSubmitRequest = new ObligationSubmitRequest();
        obligationSubmitRequest.responseAudit = new ResponseAudit();
        obligationSubmitRequest.obligations = obligations;
        obligationSubmitRequest.communicationResponse = new CommunicationResponse();
        obligationSubmitRequest.financeObject = new FinanceObject();
        obligationSubmitRequest.communicationResponse.requestUuid = responseUuid;
        obligationSubmitRequest.communicationResponse.responseType = ERequestType.OBLIGATION;
        obligationSubmitRequest.communicationResponse.submitDate = dateUtil.getCurrentUTCDate();
        obligationSubmitRequest.communicationResponse.userId = getCurrentUser().profile.getFullName();
        obligationSubmitRequest.responseAudit.responseType = ERequestType.EXPENSE;
        obligationSubmitRequest.communicationResponse.relatedTransactionId = obligations.batchIdentifier;

        obligationSubmitRequest = getAndTestInitialObligationData(obligations, obligationSubmitRequest);

        if (obligationSubmitRequest.communicationResponse.responseSubtype.equals(ERequestSubtype.OBLIGATION_821)) {
            obligationSubmitRequest.financeObject.systemId = "DFS";
            obligationSubmitRequest.financeObject.docType = obligationSubmitRequest.communicationResponse.responseSubtype.legacyValue;
            obligationSubmitRequest.financeObject.supplementalAddress = obligations.milServiceId;
            obligationSubmitRequest.financeObject.isBsm = false;
            obligationSubmitRequest.financeObject.isSap = false;

            obligationSubmitRequest = microservice.translateObligation821(obligationSubmitRequest);
        }

        obligationSubmitRequest.responseAudit.responseSubtype = obligationSubmitRequest.communicationResponse.responseSubtype;

        return obligationSubmitRequest;
    }

    public ObligationSubmitRequest getAndTestInitialObligationData(Obligations obligations,
                                                                   ObligationSubmitRequest obligationSubmitRequest) {

        obligationSubmitRequest.organization = organizationService.getOrganization(obligations.managedByNodeRef.getId());

        if (Objects.nonNull(obligationSubmitRequest.organization)) {
            obligationSubmitRequest.communicationResponse.owningOrgRef = obligationSubmitRequest.organization.getRef();

            obligationSubmitRequest.financeObject.controlNumber =
                    communicationsAdminService.getNextUniqueIdForOrgId(obligationSubmitRequest.organization.getId()).sequence.intValue();

            if (StringUtil.safeEqualsIgnoreCase(obligations.financialSystemRef.name, "SMAS")) {
                obligationSubmitRequest.communicationResponse.responseSubtype = ERequestSubtype.OBLIGATION_821;
                setEdiSeparators(obligationSubmitRequest, obligationSubmitRequest.communicationResponse);
            } else {
                obligationSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
                obligationSubmitRequest.communicationResponse.transformationStatusDetails = "Only Air Force (SMAS) obligations are supported at this time.";
            }
        } else {
            obligationSubmitRequest.communicationResponse.transformationStatus = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            obligationSubmitRequest.communicationResponse.transformationStatusDetails =
                    "Unable to translate obligation - there is no organization associated to the buyer.";
        }

        return obligationSubmitRequest;
    }

    public PurchaseOrderSubmitRequest translatePurchaseOrder(OrderDTO order) {

        String responseUuid = stringUtil.getUUID();
        PurchaseOrderSubmitRequest purchaseOrderSubmitRequest = new PurchaseOrderSubmitRequest();
        purchaseOrderSubmitRequest.responseAudit = new ResponseAudit();
        purchaseOrderSubmitRequest.order = order;
        CommunicationResponse orderResponse = new CommunicationResponse();
        purchaseOrderSubmitRequest.orderObject = new OrderObject();
        orderResponse.requestUuid = responseUuid;
        orderResponse.responseType = ERequestType.ORDER;

        // note: prime vendors do not do 511 documents (only 850s). CSOS (CII) only does 850 as well.
        if (StringUtil.safeEqualsIgnoreCase(order.seller.sellerTypeRef.sellerType, "DLA")
                || StringUtil.safeEqualsIgnoreCase(order.seller.sellerTypeRef.sellerType, "GSA")) {
            orderResponse.responseSubtype = ERequestSubtype.ORDER_511;
        } else if (StringUtil.safeEqualsIgnoreCase(order.seller.sellerTypeRef.sellerType, "DPV")){
            orderResponse.responseSubtype = ERequestSubtype.ORDER_850;
        } else if (StringUtil.safeEqualsIgnoreCase(order.seller.sellerTypeRef.sellerType, "ECA")){
            orderResponse.responseSubtype = ERequestSubtype.ORDER_ECAT;
        } else if(StringUtil.safeEqualsIgnoreCase(order.seller.sellerTypeRef.sellerType, "EXT")
                && StringUtil.safeEqualsIgnoreCase(order.seller.submissionFormType, "XML")
                && Boolean.TRUE.equals(order.seller.sendOrdersToDmlss)) {
            orderResponse.responseSubtype = ERequestSubtype.ORDER_REACHBACK;
            purchaseOrderSubmitRequest.orderObject.sellerEntity =
                    eglnService.getEntityGlobalLocationNumberBySellerId(order.seller.getId());
            purchaseOrderSubmitRequest.orderObject.buyerEntity =
                    eglnService.getEntityGlobalLocationNumberByEntityIdentifier(order.buyer.nodeRef.nodeIdentifier);

            if (Objects.isNull(purchaseOrderSubmitRequest.orderObject.buyerEntity)) {
                purchaseOrderSubmitRequest.orderObject.buyerEntity =
                        eglnService.getEntityGlobalLocationNumberByNodeId(order.buyer.nodeRef.getId());
            }

            purchaseOrderSubmitRequest.dmlssHost =
                    organizationService.getDmlssHostByNodeId(purchaseOrderSubmitRequest.orderObject.sellerEntity.entityOrganizationRef.id);
        } else {
            // do something here...
        }

        purchaseOrderSubmitRequest.orderDocumentType = orderResponse.responseSubtype;

        setEdiSeparators(purchaseOrderSubmitRequest, orderResponse);

        orderResponse.submitDate = dateUtil.getCurrentUTCDate();
        orderResponse.userId = getCurrentUser().profile.getFullName();
        orderResponse.relatedTransactionId = order.orderIdentifier;

        purchaseOrderSubmitRequest.organization = organizationService.getOrganization(order.buyer.nodeRef.id);
        orderResponse.owningOrgRef = purchaseOrderSubmitRequest.organization.getRef();

        purchaseOrderSubmitRequest.communicationResponse = orderResponse;

        purchaseOrderSubmitRequest.orderObject.controlNumber = communicationsAdminService.getNextUniqueIdForOrgId(purchaseOrderSubmitRequest.organization.getId()).sequence.intValue();

        BuyerSellerAccount buyerSellerAccount = sellerService.getBuyerSellerAccountBySellerAndBuyerId(order.buyer.getId(), order.seller.getId());
        CustomerContract customerContract = null;

        if (Objects.nonNull(buyerSellerAccount) && !StringUtil.isBlankOrNull(buyerSellerAccount.contractId)) {
            customerContract = sellerService.getCustomerContractById(buyerSellerAccount.contractId);
        }

        purchaseOrderSubmitRequest.customerContract = customerContract;

        purchaseOrderSubmitRequest.externalVendor = orderService.getExternalVendorByOrganizationLabelAndVendorCode(
            purchaseOrderSubmitRequest.organization.nodeIdentifier,
            order.seller.primeVendorCd);

        checkUnitOfMeasureData();

        purchaseOrderSubmitRequest = microservice.translatePurchaseOrder(purchaseOrderSubmitRequest);

        return purchaseOrderSubmitRequest;
    }

    public LogicoleQuickResponse translateSapOrderObject(HttpIncomingWrapper sapData) {
        checkUnitOfMeasureData();

        OrderObject orderObject;
        LogicoleQuickResponse logicoleQuickResponse = new LogicoleQuickResponse();

        try {
            orderObject = jsonUtil.deserialize(sapData.payload, OrderObject.class);

            String responseUuid = stringUtil.getUUID();
            PurchaseOrderSubmitRequest purchaseOrderSubmitRequest = new PurchaseOrderSubmitRequest();
            purchaseOrderSubmitRequest.responseAudit = new ResponseAudit();
            purchaseOrderSubmitRequest.orderObject = orderObject;
            purchaseOrderSubmitRequest.componentElementSeparator = orderObject.componentElementSeparator;
            purchaseOrderSubmitRequest.dataElementSeparator = orderObject.dataElementSeparator;
            purchaseOrderSubmitRequest.segmentTerminator = orderObject.segmentTerminator;

            CommunicationResponse orderResponse = new CommunicationResponse();
            orderResponse.requestUuid = responseUuid;
            orderResponse.responseType = ERequestType.ORDER;

            orderResponse.responseSubtype = setRequestSubtype(orderObject);
            purchaseOrderSubmitRequest.orderDocumentType = orderResponse.responseSubtype;

            orderResponse.submitDate = dateUtil.getCurrentUTCDate();
            orderResponse.userId = currentUserBT.getCurrentUser().profile.getFullName();

            orderResponse.owningOrgRef = getCurrentUser().profile.currentNodeRef;
            purchaseOrderSubmitRequest.organization = organizationService.getOrganization(orderResponse.owningOrgRef.id);

            purchaseOrderSubmitRequest.communicationResponse = orderResponse;

            purchaseOrderSubmitRequest = microservice.translateSapOrderObject(purchaseOrderSubmitRequest);

            purchaseOrderSubmitRequest.responseAudit = responseAuditService.auditOrder(purchaseOrderSubmitRequest);

            if (purchaseOrderSubmitRequest.communicationResponse.transformationStatus.equalsIgnoreCase(
                    TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
                try {
                    communicationsTransmitService.queuePurchaseOrderRequestForTransmit(purchaseOrderSubmitRequest);
                } catch (ApplicationException ex) {
                    purchaseOrderSubmitRequest.communicationResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                    purchaseOrderSubmitRequest.communicationResponse.transmissionStatusDetails =
                            String.format("Unable to put request onto the queue to transmit - %s", ex.getMessage());
                }
            } else {
                purchaseOrderSubmitRequest.communicationResponse.transmissionStatus = TransmitConstants.TRANSMIT_FAILED;
                purchaseOrderSubmitRequest.communicationResponse.transmissionStatusDetails =
                        "Transmit not attempted because of translation failure";
            }

            purchaseOrderSubmitRequest.responseAudit = responseAuditService.auditOrder(purchaseOrderSubmitRequest);

            logicoleQuickResponse.controlNumber = Integer.toString(orderObject.controlNumber);
            logicoleQuickResponse.statusDetails = purchaseOrderSubmitRequest.communicationResponse.transformationStatusDetails;
            logicoleQuickResponse.logicoleIdentifier = responseUuid;

            if (!StringUtil.isBlankOrNull(purchaseOrderSubmitRequest.imageData.afterImage)) {
                logicoleQuickResponse.translationResult = purchaseOrderSubmitRequest.imageData.afterImage;
            }
        } catch (IOException e) {
            logger.error(String.format("Error converting SAP payload to an OrderObject - %s", e));
            logicoleQuickResponse.statusDetails = String.format("%s %s %s %s",
                    "LogiCole was unable to convert the payload to an OrderObject. ",
                    "This transaction has been rejected by LogiCole as invalid. ",
                    "Here are the error details: ", e);
            logicoleQuickResponse.controlNumber = sapData.trackingId;
        }

        return logicoleQuickResponse;
    }

    public ERequestSubtype setRequestSubtype(OrderObject orderObject) {
        ERequestSubtype ers;

        if (orderObject.docType.contains("869")) {
            ers = ERequestSubtype.fromString("Order Inquiry " + orderObject.docType.trim());
        } else {
            ers = ERequestSubtype.fromString("Order " + orderObject.docType.trim());
        }

        return ers;
    }

    public String translateOutboundDocument(String documentType,
                                            String dataElementSeparator,
                                            String componentElementSeparator,
                                            String segmentTerminator,
                                            String dataToTranslate) {
        checkUnitOfMeasureData();
        return microservice.translateOutboundDocument(documentType,
            dataElementSeparator,
            componentElementSeparator,
            segmentTerminator,
            dataToTranslate);

    }

    public String translateOutboundData(String documentType,
                                            TranslationInput dataToTranslate) {
        checkUnitOfMeasureData();
        return microservice.translateOutboundData(documentType,
                dataToTranslate);

    }

    public String translateInboundDocument(String documentType,
                                           String ediBuffer) {
        checkUnitOfMeasureData();
        return microservice.translateInboundDocument(documentType,
            ediBuffer);

    }

    public CategoryCode getCategoryCodeById(String categoryCodeId) {
        CategoryCode categoryCode;

        if (StringUtil.isBlankOrNull(categoryCodeId)) {
            categoryCode = new CategoryCode();
            categoryCode.name = "";
            categoryCode.code = "";
            categoryCode.serviceAgencyCode = "";
        } else {
            categoryCode = realPropertyLookupService.getCategoryCodeById(categoryCodeId);
        }

        return categoryCode;
    }

    public RealPropertyWrapper translateFacilityForDataSync(FacilityWrapper facilityWrapper, String responseUuid) {
        String translatedFacilityResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        CategoryCode categoryCode = getCategoryCodeById(facilityWrapper.facility.categoryCodeId);
        CategoryCode rpaCategoryCode = getCategoryCodeById(facilityWrapper.facility.rpaDesignCategoryId);

        imageData.requestId = facilityWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY;
        imageData.nodeId = facilityWrapper.facility.managedByNodeRef.id;

        try {
            imageData.beforeImage = jsonUtil.serialize(facilityWrapper.facility);
        } catch (IOException ex) {
            logger.error("Error processing Facility synchronization (id = "
                + facilityWrapper.facility.getId() + ")" );
            throw new ApplicationException("Error processing Facility synchronization (id = "
                + facilityWrapper.facility.getId() + ")", ex);
        }

        FacilityTranslationWrapper facilityTranslationWrapper = new FacilityTranslationWrapper();
        facilityTranslationWrapper.categoryCode = categoryCode;
        facilityTranslationWrapper.rpaCategoryCode = rpaCategoryCode;
        facilityTranslationWrapper.facility = facilityWrapper.facility;
        facilityTranslationWrapper.imageData = imageData;
        facilityTranslationWrapper.action = facilityWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityWrapper.action;
        realPropertyWrapper.type = facilityWrapper.type;
        realPropertyWrapper.dodaac = facilityWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityForDataSync(facilityTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility data (id ="
                + facilityWrapper.facility.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
            realPropertyWrapper.payload = null;
        }

        if (translatedFacilityResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);
        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityAllocationForDataSync(
        FacilityAllocationWrapper facilityAllocationWrapper, String responseUuid) {

        String translatedFacilityAllocationResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        CategoryCode categoryCode = getCategoryCodeById(facilityAllocationWrapper.facilityAllocation.categoryCodeId);
        Facility facility = facilityService.getFacilityById(
                facilityAllocationWrapper.facilityAllocation.facilityRef.getId());

        imageData.requestId = facilityAllocationWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY_ALLOCATION;
        imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityAllocationWrapper.facilityAllocation);
        } catch (IOException ex) {
            logger.error("Error processing Facility Allocation synchronization (id = "
                + facilityAllocationWrapper.facilityAllocation.getId() + ")" );
            throw new ApplicationException("Error processing Facility Allocation synchronization (id = "
                + facilityAllocationWrapper.facilityAllocation.getId() + ")", ex);
        }

        FacilityAllocationTranslationWrapper facilityAllocationTranslationWrapper =
            new FacilityAllocationTranslationWrapper();
        facilityAllocationTranslationWrapper.categoryCode = categoryCode;
        facilityAllocationTranslationWrapper.facilityAllocation = facilityAllocationWrapper.facilityAllocation;
        facilityAllocationTranslationWrapper.relatedFacility = facility;
        facilityAllocationTranslationWrapper.imageData = imageData;
        facilityAllocationTranslationWrapper.action = facilityAllocationWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityAllocationWrapper.action;
        realPropertyWrapper.type = facilityAllocationWrapper.type;
        realPropertyWrapper.dodaac = facilityAllocationWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityAllocationForDataSync(
                facilityAllocationTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Allocation data (id ="
                + facilityAllocationWrapper.facilityAllocation.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityAllocationResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityAllocationResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);
        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityConfigurationForDataSync(
            FacilityConfigurationWrapper facilityConfigurationWrapper, String responseUuid) {

        String translatedFacilityConfigurationResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        CategoryCode categoryCode = getCategoryCodeById(
            facilityConfigurationWrapper.facilityConfiguration.designCategoryCodeId);
        Facility facility = facilityService.getFacilityById(
                facilityConfigurationWrapper.facilityConfiguration.facilityRef.getId());

        imageData.requestId = facilityConfigurationWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY_CONFIGURATION;
        imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityConfigurationWrapper.facilityConfiguration);
        } catch (IOException ex) {
            logger.error("Error processing Facility Configuration synchronization (id = "
                + facilityConfigurationWrapper.facilityConfiguration.getId() + ")" );
            throw new ApplicationException("Error processing Facility Configuration synchronization (id = "
                + facilityConfigurationWrapper.facilityConfiguration.getId() + ")", ex);
        }

        FacilityConfigurationTranslationWrapper facilityConfigurationTranslationWrapper =
            new FacilityConfigurationTranslationWrapper();
        facilityConfigurationTranslationWrapper.categoryCode = categoryCode;
        facilityConfigurationTranslationWrapper.facilityConfiguration =
            facilityConfigurationWrapper.facilityConfiguration;
        facilityConfigurationTranslationWrapper.relatedFacility = facility;
        facilityConfigurationTranslationWrapper.imageData = imageData;
        facilityConfigurationTranslationWrapper.action = facilityConfigurationWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityConfigurationWrapper.action;
        realPropertyWrapper.type = facilityConfigurationWrapper.type;
        realPropertyWrapper.dodaac = facilityConfigurationWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityConfigurationForDataSync(
                facilityConfigurationTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Configuration data (id ="
                + facilityConfigurationWrapper.facilityConfiguration.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityConfigurationResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityConfigurationResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);
        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityOccupancyForDataSync(
            FacilityOccupancyWrapper facilityOccupancyWrapper, String responseUuid) {

        String translatedFacilityOccupancyResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        Facility facility = facilityService.getFacilityById(
                facilityOccupancyWrapper.facilityOccupancy.facilityRef.getId());

        imageData.requestId = facilityOccupancyWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY_OCCUPANCY;
        imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityOccupancyWrapper.facilityOccupancy);
        } catch (IOException ex) {
            logger.error("Error processing Facility Occupancy synchronization (id = "
                + facilityOccupancyWrapper.facilityOccupancy.getId() + ")" );
            throw new ApplicationException("Error processing Facility Occupancy synchronization (id = "
                + facilityOccupancyWrapper.facilityOccupancy.getId() + ")", ex);
        }

        FacilityOccupancyTranslationWrapper facilityOccupancyTranslationWrapper =
            new FacilityOccupancyTranslationWrapper();
        facilityOccupancyTranslationWrapper.facilityOccupancy =
            facilityOccupancyWrapper.facilityOccupancy;
        facilityOccupancyTranslationWrapper.relatedFacility = facility;
        facilityOccupancyTranslationWrapper.imageData = imageData;
        facilityOccupancyTranslationWrapper.action = facilityOccupancyWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityOccupancyWrapper.action;
        realPropertyWrapper.type = facilityOccupancyWrapper.type;
        realPropertyWrapper.dodaac = facilityOccupancyWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityOccupancyForDataSync(
                facilityOccupancyTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Occupancy data (id ="
                + facilityOccupancyWrapper.facilityOccupancy.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityOccupancyResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityOccupancyResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);
        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityReviewForDataSync(
        FacilityReviewWrapper facilityReviewWrapper, String responseUuid) {

        String translatedFacilityReviewResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        Facility facility = facilityService.getFacilityById(
                facilityReviewWrapper.facilityReview.facilityRef.getId());

        imageData.requestId = facilityReviewWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY_REVIEW;
        imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityReviewWrapper.facilityReview);
        } catch (IOException ex) {
            logger.error("Error processing Facility Review synchronization (id = "
                + facilityReviewWrapper.facilityReview.getId() + ")" );
            throw new ApplicationException("Error processing Facility Review synchronization (id = "
                + facilityReviewWrapper.facilityReview.getId() + ")", ex);
        }

        FacilityReviewTranslationWrapper facilityReviewTranslationWrapper =
            new FacilityReviewTranslationWrapper();
        facilityReviewTranslationWrapper.facilityReview =
            facilityReviewWrapper.facilityReview;
        facilityReviewTranslationWrapper.relatedFacility = facility;
        facilityReviewTranslationWrapper.imageData = imageData;
        facilityReviewTranslationWrapper.action = facilityReviewWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityReviewWrapper.action;
        realPropertyWrapper.type = facilityReviewWrapper.type;
        realPropertyWrapper.dodaac = facilityReviewWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityReviewForDataSync(
                facilityReviewTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Review data (id ="
                + facilityReviewWrapper.facilityReview.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityReviewResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityReviewResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);
        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityFunctionForDataSync(
            FacilityFunctionWrapper facilityFunctionWrapper, String responseUuid) {

        String translatedFacilityFunctionResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        CategoryCode categoryCode = getCategoryCodeById(facilityFunctionWrapper.facilityFunction.categoryCodeId);
        Facility facility = facilityService.getFacilityById(
                facilityFunctionWrapper.facilityFunction.facilityRef.getId());

        imageData.requestId = facilityFunctionWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY_FUNCTION;
       imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityFunctionWrapper.facilityFunction);
        } catch (IOException ex) {
            logger.error("Error processing Facility Function synchronization (id = "
                + facilityFunctionWrapper.facilityFunction.getId() + ")" );
            throw new ApplicationException("Error processing Facility Function synchronization (id = "
                + facilityFunctionWrapper.facilityFunction.getId() + ")", ex);
        }

        FacilityFunctionTranslationWrapper facilityFunctionTranslationWrapper =
            new FacilityFunctionTranslationWrapper();
        facilityFunctionTranslationWrapper.categoryCode = categoryCode;
        facilityFunctionTranslationWrapper.facilityFunction =
            facilityFunctionWrapper.facilityFunction;
        facilityFunctionTranslationWrapper.relatedFacility = facility;
        facilityFunctionTranslationWrapper.imageData = imageData;
        facilityFunctionTranslationWrapper.action = facilityFunctionWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityFunctionWrapper.action;
        realPropertyWrapper.type = facilityFunctionWrapper.type;
        realPropertyWrapper.dodaac = facilityFunctionWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityFunctionForDataSync(
                facilityFunctionTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Function data (id ="
                + facilityFunctionWrapper.facilityFunction.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityFunctionResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityFunctionResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);
        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityPermitForDataSync(FacilityPermitWrapper facilityPermitWrapper,
            String responseUuid) {

        String translatedFacilityPermitResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        Facility facility = facilityService.getFacilityById(facilityPermitWrapper.facilityPermit.facilityRef.getId());

        ProcessCode processCode;

        imageData.requestId = facilityPermitWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.FACILITY_PERMIT;
        imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityPermitWrapper.facilityPermit);
        } catch (IOException ex) {
            logger.error("Error processing Facility Permit synchronization (id = "
                + facilityPermitWrapper.facilityPermit.getId() + ")" );
            throw new ApplicationException("Error processing Facility Permit synchronization (id = "
                + facilityPermitWrapper.facilityPermit.getId() + ")", ex);
        }

        FacilityPermitTranslationWrapper facilityPermitTranslationWrapper =
            new FacilityPermitTranslationWrapper();
        facilityPermitTranslationWrapper.facilityPermit =
            facilityPermitWrapper.facilityPermit;
        facilityPermitTranslationWrapper.relatedFacility = facility;
        facilityPermitTranslationWrapper.imageData = imageData;
        facilityPermitTranslationWrapper.action = facilityPermitWrapper.action;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityPermitWrapper.action;
        realPropertyWrapper.type = facilityPermitWrapper.type;
        realPropertyWrapper.dodaac = facilityPermitWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityPermitForDataSync(
                facilityPermitTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Permit data (id ="
                + facilityPermitWrapper.facilityPermit.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityPermitResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityPermitResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);

        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateFacilityMeasurementForDataSync(
            FacilityMeasurementWrapper facilityMeasurementWrapper, String responseUuid) {

        String translatedFacilityMeasurementResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        ProcessCode processCode;
        Facility facility = facilityService.getFacilityById(
                facilityMeasurementWrapper.facilityMeasurement.facilityRef.getId());
        CategoryCode categoryCode = getCategoryCodeById(facility.categoryCodeId);

        imageData.requestId = facilityMeasurementWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = (StringUtil.safeToUppercase(facilityMeasurementWrapper.facilityMeasurement.measurementTypeRef.name).contains("PRIMARY"))
                ? ERequestSubtype.FACILITY_MEASUREMENT_PRIMARY
                : ERequestSubtype.FACILITY_MEASUREMENT_SECONDARY;
        imageData.nodeId = facility.managedByNodeRef.id;


        try {
            imageData.beforeImage = jsonUtil.serialize(facilityMeasurementWrapper.facilityMeasurement);
        } catch (IOException ex) {
            logger.error("Error processing Facility Measurement synchronization (id = "
                + facilityMeasurementWrapper.facilityMeasurement.getId() + ")" );
            throw new ApplicationException("Error processing Facility Measurement synchronization (id = "
                + facilityMeasurementWrapper.facilityMeasurement.getId() + ")", ex);
        }

        FacilityMeasurementTranslationWrapper facilityMeasurementTranslationWrapper =
            new FacilityMeasurementTranslationWrapper();
        facilityMeasurementTranslationWrapper.facilityMeasurement =
            facilityMeasurementWrapper.facilityMeasurement;
        facilityMeasurementTranslationWrapper.relatedFacility = facility;
        facilityMeasurementTranslationWrapper.imageData = imageData;
        facilityMeasurementTranslationWrapper.action = facilityMeasurementWrapper.action;
        facilityMeasurementTranslationWrapper.categoryCode = categoryCode;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = facilityMeasurementWrapper.action;
        realPropertyWrapper.type = facilityMeasurementWrapper.type;
        realPropertyWrapper.dodaac = facilityMeasurementWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateFacilityMeasurementForDataSync(
                facilityMeasurementTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Facility Measurement data (id ="
                + facilityMeasurementWrapper.facilityMeasurement.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedFacilityMeasurementResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedFacilityMeasurementResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);

        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateInstallationForDataSync(
            InstallationWrapper installationWrapper, String responseUuid) {

        String translatedInstallationResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        Organization organization = organizationService.getOrganizationByOrganizationIdentifier(installationWrapper.dodaac);
        ProcessCode processCode;

        imageData.requestId = installationWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.INSTALLATION;

        if (Objects.nonNull(organization)) {
            imageData.nodeId = organization.getRef().getId();
        }

        try {
            imageData.beforeImage = jsonUtil.serialize(installationWrapper.installation);
        } catch (IOException ex) {
            logger.error("Error processing Installation synchronization (id = "
                + installationWrapper.installation.getId() + ")" );
            throw new ApplicationException("Error processing Installation synchronization (id = "
                + installationWrapper.installation.getId() + ")", ex);
        }

        InstallationTranslationWrapper installationTranslationWrapper = new InstallationTranslationWrapper();
        installationTranslationWrapper.installationWrapper = installationWrapper;
        installationTranslationWrapper.imageData = imageData;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = installationWrapper.action;
        realPropertyWrapper.type = installationWrapper.type;
        realPropertyWrapper.dodaac = installationWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateInstallationForDataSync(
                installationTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Installation data (id ="
                + installationWrapper.installation.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedInstallationResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedInstallationResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);

        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public RealPropertyWrapper translateSiteForDataSync(SiteWrapper siteWrapper, String responseUuid) {

        String translatedSiteResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();
        Organization organization = organizationService.getOrganizationByOrganizationIdentifier(siteWrapper.dodaac);
        ProcessCode processCode;

        imageData.requestId = siteWrapper.requestId;
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.REAL_PROPERTY;
        imageData.subtype = ERequestSubtype.SITE;

        if (Objects.nonNull(organization)) {
            imageData.nodeId = organization.getRef().getId();
        }

        try {
            imageData.beforeImage = jsonUtil.serialize(siteWrapper.site);
        } catch (IOException ex) {
            logger.error("Error processing Site synchronization (id = "
                + siteWrapper.site.getId() + ")" );
            throw new ApplicationException("Error processing Site synchronization (id = "
                + siteWrapper.site.getId() + ")", ex);
        }

        SiteTranslationWrapper siteTranslationWrapper = new SiteTranslationWrapper();
        siteTranslationWrapper.siteWrapper = siteWrapper;
        siteTranslationWrapper.imageData = imageData;

        RealPropertyWrapper realPropertyWrapper = new RealPropertyWrapper();
        realPropertyWrapper.action = siteWrapper.action;
        realPropertyWrapper.type = siteWrapper.type;
        realPropertyWrapper.dodaac = siteWrapper.dodaac;
        realPropertyWrapper.requestId = responseUuid;

        try {
            realPropertyWrapper.payload = microservice.translateSiteForDataSync(
                siteTranslationWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Site data (id ="
                + siteWrapper.site.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedSiteResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        if (translatedSiteResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = realPropertyWrapper.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_GOOD);

        } else {
            processCode =
                communicationsAdminService.getProcessCodeByProcessCode(TranslationConstants.TRANSLATION_FORMAT_FAIL);
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
        }

        realPropertyWrapper.translationProcessCodeId = processCode.getId();
        realPropertyWrapper.imageDataId = imageData.getId();

        return realPropertyWrapper;
    }

    public CommunicationsMaximoResponse translateMaximoWorkRequest(
            MaximoWorkRequestOutboundWrapper maximoWorkRequestOutboundWrapper,
            String responseUuid,
            OrganizationRef nodeRef) {

        String translatedResult = TranslationConstants.TRANSLATION_FORMAT_GOOD;
        ImageData imageData = new ImageData();

        imageData.requestId = maximoWorkRequestOutboundWrapper.workOrder.getId();
        imageData.responseUuid = responseUuid;
        imageData.type = ERequestType.CMMS;
        imageData.subtype = ERequestSubtype.CMMS_WORKREQUEST;
        imageData.nodeId = nodeRef.getId();

        try {
            imageData.beforeImage = jsonUtil.serialize(maximoWorkRequestOutboundWrapper.workOrder);
        } catch (IOException ex) {
            logger.error("Error processing Maximo Work Request (id = "
                    + maximoWorkRequestOutboundWrapper.workOrder.getId() + ")");
            throw new ApplicationException("Error processing Maximo Work Request (id = "
                    + maximoWorkRequestOutboundWrapper.workOrder.getId() + ")", ex);
        }

        maximoWorkRequestOutboundWrapper.imageData = imageData;
        maximoWorkRequestOutboundWrapper.maximoResponse = new CommunicationsMaximoResponse();
        maximoWorkRequestOutboundWrapper.maximoResponse.maximoWorkRequest =
                maximoWorkRequestOutboundWrapper.maximoWorkRequest;
        maximoWorkRequestOutboundWrapper.maximoResponse.workOrderId = maximoWorkRequestOutboundWrapper.workOrder.getId();

        CommunicationsMaximoResponse maximoResponse = new CommunicationsMaximoResponse();

        try {
            maximoResponse = microservice.translateMaximoWorkRequestForOutbound(maximoWorkRequestOutboundWrapper);
        } catch (ApplicationException ex) {
            logger.error("The Maximo Work Request (id ="
                + maximoWorkRequestOutboundWrapper.maximoWorkRequest.getId()
                + DID_NOT_TRANSLATE_SUCCESSFULLY_FINISHING_MSG, ex);
            translatedResult = TranslationConstants.TRANSLATION_FORMAT_FAIL;
        }

        maximoResponse.owningOrgRef = nodeRef;
        maximoResponse.requestUuid = responseUuid;
        maximoResponse.submitDate = new Date();
        maximoResponse.userId = currentUserBT.getCurrentUser().profile.getFullName();

        if (translatedResult.equalsIgnoreCase(TranslationConstants.TRANSLATION_FORMAT_GOOD)) {
            imageData.afterImage = maximoResponse.payload;
            imageData = communicationsAdminService.saveImageData(imageData);
        } else {
            imageData = communicationsAdminService.getImageDataByResponseUuid(responseUuid);
            responseAuditService.auditMaximo(maximoResponse);
        }

        maximoResponse.imageDataId = imageData.getId();

        maximoResponse = communicationsResponseService.saveMaximoResponse(maximoResponse);

        return maximoResponse;
    }

    public void translateMaximoWorkOrder(MaximoWorkOrderInboundWrapper woWrapper) {
        Facility facility = facilityService.getFacilityByRpuid(woWrapper.maximoWorkOrder.workRequest.rpuid);

        if (Objects.nonNull(facility)) {
            woWrapper.owningOrgRef = facility.managedByNodeRef;
        } else {
            woWrapper.owningOrgRef = new OrganizationRef();
        }

        microservice.translateMaximoWorkOrder(woWrapper);
    }

    public void setEdiSeparators(SubmitRequest submitRequest, CommunicationResponse response) {
        String separators = EdiConstants.getSeparatorSetForOutboundTransaction(response.responseSubtype.legacyValue);
        String[] seps = separators.split(",");
        submitRequest.dataElementSeparator = seps[0];
        submitRequest.componentElementSeparator = seps[1];
        submitRequest.segmentTerminator = seps[2];
    }

    public void translateInboundGfebsTransactions(GfebsTranslationWrapper gfebsTranslationWrapper) {
        Organization organization = organizationService.getOrganizationByOrganizationIdentifier(
                gfebsTranslationWrapper.httpIncomingWrapper.siteId);

        if (Objects.nonNull(organization)) {
            gfebsTranslationWrapper.imageData.nodeId = organization.getRef().getId();
            gfebsTranslationWrapper.owningOrgRef = organization.getRef();
            gfebsTranslationWrapper.responseAudit.owningOrgRef = gfebsTranslationWrapper.owningOrgRef;
        }

        gfebsTranslationWrapper.imageData.type = gfebsTranslationWrapper.requestType;
        gfebsTranslationWrapper.imageData.subtype = gfebsTranslationWrapper.requestSubtype;
        gfebsTranslationWrapper.imageData.responseUuid = gfebsTranslationWrapper.messageId;

        try {
            gfebsTranslationWrapper.imageData.beforeImage = jsonUtil.serialize(gfebsTranslationWrapper.httpIncomingWrapper);
        } catch (IOException ioe) {
            logger.error(String.format("Unable to serialize the HttpIncomingWrapper object to a string. " +
                    "Setting the before image value to the payload. Error details: %s", ioe.getMessage()));
            gfebsTranslationWrapper.imageData.beforeImage = gfebsTranslationWrapper.httpIncomingWrapper.payload;
        }

        microservice.translateInboundGfebsTransactions(gfebsTranslationWrapper);
    }

    public void checkUnitOfMeasureData() {
        if (!microservice.unitOfMeasureDataIsLoaded()) {
            List<PackageUnit> packageUnitList = packageUnitService.getPackageUnitList();
            microservice.loadUnitOfMeasureData(packageUnitList);
        }
    }

    public void translateInboundEdiTransactions(X12TranslationWrapper x12TranslationWrapper) {
        if (Objects.isNull(x12TranslationWrapper.owningOrgRef)) {
            Organization organization = organizationService.getOrganizationByOrganizationIdentifier(
                    x12TranslationWrapper.httpIncomingWrapper.siteId);

            if (Objects.nonNull(organization)) {
                x12TranslationWrapper.owningOrgRef = organization.getRef();
            }
        }

        microservice.translateInboundEdiTransactions(x12TranslationWrapper);
    }

    public void translateInboundXmlOrderStatusTransactions(XmlOrderStatusTranslationWrapper xmlOrderStatusTranslationWrapper) {
        microservice.translateInboundXmlOrderStatusTransactions(xmlOrderStatusTranslationWrapper);
    }
}
