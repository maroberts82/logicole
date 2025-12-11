package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import logicole.common.datamodels.communications.translationrequests.TranslationInput;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Api(tags = {"CommunicationsTranslation"})
@ApplicationScoped
@Path("/communicationsTranslation")
public class CommunicationsTranslationRestApi extends ExternalRestApi<CommunicationsTranslationService> {

    @GET
    @Path("/getCurrentUser")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    // REVIEW NOTE: THIS METHOD IS ONLY USED FOR TESTING PURPOSES AND WILL BE REMOVED ONCE ALL
    // TRANSLATOR WORK IS COMPLETED.  THE ACTUAL METHOD WILL ONLY BE CALLED WITHIN THE COMMS
    // MICROSERVICE.
    @POST
    @Path("/translateOutboundDocument")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String translateOutboundDocument(@QueryParam("documentType") String documentType,
                                            @QueryParam("dataElementSeparator") String dataElementSeparator,
                                            @QueryParam("componentElementSeparator") String componentElementSeparator,
                                            @QueryParam("segmentTerminator") String segmentTerminator,
                                            String dataToTranslate) {
        return service.translateOutboundDocument(documentType, dataElementSeparator, componentElementSeparator, segmentTerminator, dataToTranslate);
    }

    @POST
    @Path("/translateOutboundData")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public String translateOutboundData(@QueryParam("documentType") String documentType,
                                            TranslationInput dataToTranslate) {
        return service.translateOutboundData(documentType, dataToTranslate);
    }

    // REVIEW NOTE: THIS METHOD IS ONLY USED FOR TESTING PURPOSES AND WILL BE REMOVED ONCE ALL
    // TRANSLATOR WORK IS COMPLETED.  THE ACTUAL METHOD WILL ONLY BE CALLED WITHIN THE COMMS
    // MICROSERVICE.
    @POST
    @Path("/translateInboundDocument")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public String translateInboundDocument(@QueryParam("documentType") String documentType,
                                    String ediDocument) {
        return service.translateInboundDocument(documentType, ediDocument);
    }
}
