package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.general.exception.ApplicationException;

import java.io.IOException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/transmit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICommunicationsTransmitMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getTransmitPropertyRecord")
    TransmitPropertyRecord getTransmitPropertyRecord();

    @POST
    @Path("/getDmlssAuthToken")
    DmlssAuthToken getDmlssAuthToken(DmlssHost dmlssHost) throws IOException, ApplicationException;

    @POST
    @Path("/saveTransmitPropertyRecord")
    TransmitPropertyRecord saveTransmitPropertyRecord(TransmitPropertyRecord transmitPropertyRecord);

    @POST
    @Path("/syncRealPropertyData")
    @Produces(MediaType.TEXT_PLAIN)
    String syncRealPropertyData(RealPropertySyncWrapper realPropertySyncWrapper);

    @POST
    @Path("/transmitMaximoTransaction")
    @Produces(MediaType.TEXT_PLAIN)
    String transmitMaximoTransaction(CommunicationsMaximoResponse communicationsMaximoResponse) throws ApplicationException;

    @POST
    @Path("/getDmlssAuthTokenIgnoreCache")
    DmlssAuthToken getDmlssAuthTokenIgnoreCache(DmlssHost dmlssHost) throws IOException, ApplicationException;

    @POST
    @Path("/transmitPurchaseOrder")
    CommunicationResponse transmitPurchaseOrder(PurchaseOrderSubmitRequest purchaseOrderSubmitRequest);

    @POST
    @Path("/transmitObligation")
    CommunicationResponse transmitObligation(ObligationSubmitRequest obligationSubmitRequest);
}