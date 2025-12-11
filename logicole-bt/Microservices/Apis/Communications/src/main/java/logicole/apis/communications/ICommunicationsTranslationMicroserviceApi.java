package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.communications.gfebs.GfebsTranslationWrapper;
import logicole.common.datamodels.communications.maximo.MaximoWorkOrderInboundWrapper;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequestOutboundWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.*;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.TranslationInput;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.datamodels.communications.xmlorderrequest.XmlOrderStatusTranslationWrapper;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/translation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICommunicationsTranslationMicroserviceApi extends IMicroserviceApi  {

    @POST
    @Path ("/translateObligation821")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    ObligationSubmitRequest translateObligation821(ObligationSubmitRequest obligationSubmitRequest);

    @POST
    @Path("/translatePurchaseOrder")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    PurchaseOrderSubmitRequest translatePurchaseOrder(PurchaseOrderSubmitRequest orderData);

    @POST
    @Path("/translateSapOrderObject")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    PurchaseOrderSubmitRequest translateSapOrderObject(PurchaseOrderSubmitRequest orderRequest);

    // REVIEW NOTE: THIS METHOD IS ONLY USED FOR TESTING PURPOSES AND WILL BE REMOVED ONCE ALL
    // TRANSLATOR WORK IS COMPLETED.  THE ACTUAL METHOD WILL ONLY BE CALLED WITHIN THE COMMS
    // MICROSERVICE.
    @POST
    @Path("/translateOutboundDocument")
    @Produces(MediaType.TEXT_PLAIN)
    String translateOutboundDocument(@QueryParam("documentType") String documentType,
                                     @QueryParam("dataElementSeparator") String dataElementSeparator,
                                     @QueryParam("componentElementSeparator") String componentElementSeparator,
                                     @QueryParam("segmentTerminator") String segmentTerminator,
                                     String dataToTranslate);

    @POST
    @Path("/translateOutboundData")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    String translateOutboundData(@QueryParam("documentType") String documentType,
                                     TranslationInput translationRecordData);

    // REVIEW NOTE: THIS METHOD IS ONLY USED FOR TESTING PURPOSES AND WILL BE REMOVED ONCE ALL
    // TRANSLATOR WORK IS COMPLETED.  THE ACTUAL METHOD WILL ONLY BE CALLED WITHIN THE COMMS
    // MICROSERVICE.
    @POST
    @Path("/translateInboundDocument")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    String translateInboundDocument(@QueryParam("documentType") String documentType,
                                    String ediDocument);

    @GET
    @Path("/unitOfMeasureDataIsLoaded")
    boolean unitOfMeasureDataIsLoaded();
    
    @POST
    @Path("/loadUnitOfMeasureData")
    void loadUnitOfMeasureData(List<PackageUnit> packageUnitList);

    @POST
    @Path("/translateFacilityForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityForDataSync(FacilityTranslationWrapper facilityTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityAllocationForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityAllocationForDataSync(
        FacilityAllocationTranslationWrapper facilityAllocationTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityConfigurationForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityConfigurationForDataSync(
        FacilityConfigurationTranslationWrapper facilityConfigurationTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityOccupancyForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityOccupancyForDataSync(
        FacilityOccupancyTranslationWrapper facilityOccupancyTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityReviewForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityReviewForDataSync(
        FacilityReviewTranslationWrapper facilityReviewTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityFunctionForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityFunctionForDataSync(
        FacilityFunctionTranslationWrapper facilityFunctionTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityPermitForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityPermitForDataSync(
        FacilityPermitTranslationWrapper facilityPermitTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateFacilityMeasurementForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateFacilityMeasurementForDataSync(
        FacilityMeasurementTranslationWrapper facilityMeasurementTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateInstallationForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateInstallationForDataSync(
        InstallationTranslationWrapper installationTranslationWrapperWrapper) throws ApplicationException;

    @POST
    @Path("/translateSiteForDataSync")
    @Produces(MediaType.TEXT_PLAIN)
    String translateSiteForDataSync(
        SiteTranslationWrapper siteTranslationWrapperWrapper) throws ApplicationException;

    @POST
    @Path("/translateMaximoWorkRequestForOutbound")
    CommunicationsMaximoResponse translateMaximoWorkRequestForOutbound(
        MaximoWorkRequestOutboundWrapper maximoWorkRequestOutboundWrapper) throws ApplicationException;


    @POST
    @Path("/translateMaximoWorkOrder")
    void translateMaximoWorkOrder(MaximoWorkOrderInboundWrapper woWrapper) throws ApplicationException;

    @POST
    @Path("/translateInboundGfebsTransactions")
    void translateInboundGfebsTransactions(GfebsTranslationWrapper gfebsTranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateInboundEdiTransactions")
    void translateInboundEdiTransactions(X12TranslationWrapper x12TranslationWrapper) throws ApplicationException;

    @POST
    @Path("/translateInboundXmlOrderStatusTransactions")
    void translateInboundXmlOrderStatusTransactions(XmlOrderStatusTranslationWrapper xmlTranslationWrapper) throws ApplicationException;
}
