package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsTranslationMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.datamodels.communications.maximo.MaximoWorkOrderInboundWrapper;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequestOutboundWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityAllocationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityConfigurationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityFunctionTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityMeasurementTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityOccupancyTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityPermitTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityReviewTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteTranslationWrapper;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.TranslationInput;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsDataSyncTranslationManager;
import logicole.servers.communications.business.CommunicationsMaximoTranslationManager;
import logicole.servers.communications.business.CommunicationsTranslationManager;
import logicole.servers.communications.business.XmlOrderTranslationManager;
import logicole.servers.communications.business.EdiTranslationTestHarnessManager;
import logicole.servers.communications.business.FinanceTranslationManager;
import logicole.servers.communications.business.GfebsTranslationManager;
import logicole.servers.communications.business.SapTranslationManager;
import logicole.servers.communications.business.translation.managers.inbound.EdiInboundTranslationManager;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class CommunicationsTranslationMicroservice extends Microservice implements ICommunicationsTranslationMicroserviceApi {

    @Inject
    private CommunicationsTranslationManager communicationsTranslationManager;
    @Inject
    private UnitOfMeasureManager unitOfMeasureManager;
    @Inject
    private CommunicationsDataSyncTranslationManager communicationsDataSyncTranslationManager;
    @Inject
    private CommunicationsMaximoTranslationManager communicationsMaximoTranslationManager;
    @Inject
    private EdiTranslationTestHarnessManager ediTranslationTestHarnessManager;
    @Inject
    private SapTranslationManager sapTranslationManager;
    @Inject
    private FinanceTranslationManager financeTranslationManager;
    @Inject
    private GfebsTranslationManager gfebsTranslationManager;
    @Inject
    private EdiInboundTranslationManager ediInboundTranslationManager;
    @Inject
    private XmlOrderTranslationManager xmlOrderTranslationManager;

    public CommunicationsTranslationMicroservice() {
        super("Communications Translation");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = communicationsDataSyncTranslationManager;
    }

    @Override
    public ObligationSubmitRequest translateObligation821(ObligationSubmitRequest obligationSubmitRequest) {
        return financeTranslationManager.translateObligation821(obligationSubmitRequest);
    }

    @Override
    public PurchaseOrderSubmitRequest translatePurchaseOrder(PurchaseOrderSubmitRequest orderData) {
        return communicationsTranslationManager.translatePurchaseOrder(orderData);
    }

    @Override
    public PurchaseOrderSubmitRequest translateSapOrderObject(PurchaseOrderSubmitRequest orderRequest) {
        return sapTranslationManager.translateSapOrderObject(orderRequest);
    }

    @Override
    public String translateOutboundDocument(@QueryParam("documentType") String documentType,
                                            @QueryParam("dataElementSeparator") String dataElementSeparator,
                                            @QueryParam("componentElementSeparator") String componentElementSeparator,
                                            @QueryParam("segmentTerminator") String segmentTerminator,
                                            String dataToTranslate) {
        return ediTranslationTestHarnessManager.translateOutboundDocument(documentType,
                dataElementSeparator,
                componentElementSeparator,
                segmentTerminator,
                dataToTranslate);
    }

    @Override
    public String translateOutboundData(@QueryParam("documentType") String documentType, TranslationInput translationRecordData) {
        return ediTranslationTestHarnessManager.translateOutboundData(documentType, translationRecordData);
    }

    @Override
    public String translateInboundDocument(@QueryParam("documentType") String documentType,
                                           String ediDocument) {
        return ediTranslationTestHarnessManager.translateInboundDocument(documentType, ediDocument);
    }

    public boolean unitOfMeasureDataIsLoaded() {
        return !unitOfMeasureManager.isEmpty();
    }

    public void loadUnitOfMeasureData(List<PackageUnit> packageUnitList) {
        unitOfMeasureManager.create(packageUnitList);
    }

    @Override
    public String translateFacilityForDataSync(FacilityTranslationWrapper facilityTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityForDataSync(facilityTranslationWrapper);
    }

    @Override
    public String translateFacilityAllocationForDataSync(
            FacilityAllocationTranslationWrapper facilityAllocationTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityAllocationForDataSync(
                facilityAllocationTranslationWrapper.facilityAllocation,
                facilityAllocationTranslationWrapper.categoryCode,
                facilityAllocationTranslationWrapper.relatedFacility,
                facilityAllocationTranslationWrapper.imageData,
                facilityAllocationTranslationWrapper.action);
    }

    @Override
    public String translateFacilityConfigurationForDataSync(
            FacilityConfigurationTranslationWrapper facilityConfigurationTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityConfigurationForDataSync(
                facilityConfigurationTranslationWrapper.facilityConfiguration,
                facilityConfigurationTranslationWrapper.categoryCode,
                facilityConfigurationTranslationWrapper.relatedFacility,
                facilityConfigurationTranslationWrapper.imageData,
                facilityConfigurationTranslationWrapper.action);
    }

    @Override
    public String translateFacilityOccupancyForDataSync(
            FacilityOccupancyTranslationWrapper facilityOccupancyTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityOccupancyForDataSync(
                facilityOccupancyTranslationWrapper.facilityOccupancy,
                facilityOccupancyTranslationWrapper.relatedFacility,
                facilityOccupancyTranslationWrapper.imageData,
                facilityOccupancyTranslationWrapper.action);
    }

    @Override
    public String translateFacilityReviewForDataSync(
            FacilityReviewTranslationWrapper facilityReviewTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityReviewForDataSync(
                facilityReviewTranslationWrapper.facilityReview,
                facilityReviewTranslationWrapper.relatedFacility,
                facilityReviewTranslationWrapper.imageData,
                facilityReviewTranslationWrapper.action);
    }

    @Override
    public String translateFacilityFunctionForDataSync(
            FacilityFunctionTranslationWrapper facilityFunctionTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityFunctionForDataSync(
                facilityFunctionTranslationWrapper.facilityFunction,
                facilityFunctionTranslationWrapper.categoryCode,
                facilityFunctionTranslationWrapper.relatedFacility,
                facilityFunctionTranslationWrapper.imageData,
                facilityFunctionTranslationWrapper.action);
    }

    @Override
    public String translateFacilityPermitForDataSync(
            FacilityPermitTranslationWrapper facilityPermitTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityPermitForDataSync(
                facilityPermitTranslationWrapper.facilityPermit,
                facilityPermitTranslationWrapper.relatedFacility,
                facilityPermitTranslationWrapper.imageData,
                facilityPermitTranslationWrapper.action);
    }

    @Override
    public String translateFacilityMeasurementForDataSync(
            FacilityMeasurementTranslationWrapper facilityMeasurementTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateFacilityMeasurementForDataSync(
                facilityMeasurementTranslationWrapper.facilityMeasurement,
                facilityMeasurementTranslationWrapper.categoryCode,
                facilityMeasurementTranslationWrapper.relatedFacility,
                facilityMeasurementTranslationWrapper.imageData,
                facilityMeasurementTranslationWrapper.action);
    }

    @Override
    public String translateInstallationForDataSync(
            InstallationTranslationWrapper installationTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateInstallationForDataSync(installationTranslationWrapper);
    }

    @Override
    public String translateSiteForDataSync(
            SiteTranslationWrapper siteTranslationWrapper)
            throws ApplicationException {
        return communicationsDataSyncTranslationManager.translateSiteForDataSync(siteTranslationWrapper);
    }

    @Override
    public CommunicationsMaximoResponse translateMaximoWorkRequestForOutbound(MaximoWorkRequestOutboundWrapper maximoWorkRequestOutboundWrapper)
            throws ApplicationException {
        return communicationsMaximoTranslationManager.translateMaximoOutboundWorkRequest(maximoWorkRequestOutboundWrapper);
    }

    @Override
    public void translateMaximoWorkOrder(MaximoWorkOrderInboundWrapper woWrapper) throws ApplicationException {
        communicationsMaximoTranslationManager.translateMaximoInboundWorkOrder(woWrapper);
    }

    @Override
    public void translateInboundGfebsTransactions(GfebsTranslationWrapper gfebsTranslationWrapper) throws ApplicationException {
        gfebsTranslationManager.translateInboundGfebsTransactions(gfebsTranslationWrapper);
    }

    @Override
    public void translateInboundEdiTransactions(X12TranslationWrapper x12TranslationWrapper) throws ApplicationException {
        ediInboundTranslationManager.translateInboundEdiTransactions(x12TranslationWrapper);
    }

    @Override
    public void translateInboundXmlOrderStatusTransactions(XmlOrderStatusTranslationWrapper xmlTranslationWrapper) throws ApplicationException {
        xmlOrderTranslationManager.translateInboundXmlOrderStatusTransactions(xmlTranslationWrapper);
    }
}
