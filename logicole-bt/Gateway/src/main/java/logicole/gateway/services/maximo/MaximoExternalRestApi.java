package logicole.gateway.services.maximo;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.datamodels.communications.transmitproperty.LogiColeAuthToken;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.restserver.http.RequestUtil;
import logicole.gateway.rest.ExternalRestApi;
import logicole.gateway.services.communications.DmlssElectronicHealthRecordsService;
import logicole.gateway.services.communications.MaximoIncomingTrafficService;
import logicole.gateway.services.ehr.IRestLogger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.interceptor.AroundInvoke;
import javax.interceptor.InvocationContext;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.Date;

@Api(tags = {"MaximoExternal"})
@ApplicationScoped
@Path("/maximo/external")
public class MaximoExternalRestApi extends ExternalRestApi<MaximoExternalService> implements IRestLogger {
    @Inject
    private RequestUtil requestUtil;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private MaximoIncomingTrafficService maximoIncomingTrafficService;
    @Inject
    private DmlssElectronicHealthRecordsService dmlssElectronicHealthRecordsService;
    @Inject
    private XmlUtil xmlUtil;

    @POST
    @Path("/acceptMaximoWorkOrder")
    @ApiOperation(value = "Validate a Maximo Work Order received from Maximo. Valid work orders will be queued to be translated.")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.TEXT_PLAIN)
    public Response acceptMaximoWorkOrder(MaximoDocument workOrder) {
        String validationResult = service.acceptMaximoWorkOrder(workOrder);
        Response.ResponseBuilder response;

        if (StringUtil.isEmptyOrNull(validationResult) || StringUtil.safeToUppercase(validationResult).contains("INVALID")) {
            response = Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE).entity(validationResult);
        } else {
            response = Response.ok().type(MediaType.TEXT_PLAIN_TYPE).entity(validationResult);
        }

        return response.build();
    }

    @POST
    @Path("/acceptMaximoWorkOrderAsJson")
    @ApiOperation(value = "Validate a Maximo Work Order received from Maximo as a JSON document. Valid work orders will be queued to be translated.")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public Response acceptMaximoWorkOrderAsJson(CmmsJson workOrder) {
        String xml = workOrder.cmmsXml;
        String validationResult;
        Response.ResponseBuilder response;

        try {
            MaximoDocument workOrderDocument = xmlUtil.deserialize(xml, MaximoDocument.class, false);
            validationResult = service.acceptMaximoWorkOrder(workOrderDocument);
        } catch (IOException ex) {
            validationResult = "The XML is invalid and has been rejected by LogiCole.";
        }

        if (StringUtil.isEmptyOrNull(validationResult) || StringUtil.safeToUppercase(validationResult).contains("INVALID")) {
            response = Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE).entity(validationResult);
        } else {
            response = Response.ok().type(MediaType.TEXT_PLAIN_TYPE).entity(validationResult);
        }

        return response.build();
    }

    @POST
    @Path("/getLogicoleAuthToken")
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED, MediaType.APPLICATION_JSON, "application/x-www-form-url-encoded"})
    @ApiOperation(value = "Get a LogiColeAuthToken object. Note: This must be a POST since DMLSS and MAXIMO both use POST to get the token.")
    public LogiColeAuthToken getLogicoleAuthToken() {
        return service.getLogicoleAuthToken();
    }


    @AroundInvoke
    public Object aroundRestMethods(InvocationContext ctx) {

        Object result = null;

        IRestLogger restLogger = getLogger();
        HttpEndpointLogRecord logRecord = new HttpEndpointLogRecord();

        try {
            restLogger.preCall(logRecord, ctx);

            result = ctx.proceed();

            restLogger.postCall(logRecord, result);

        } catch (Exception exception) {
            // FORTIFY NOTE: ctx.proceed() causes compile error
            // if java.lang.Exception is not caught here
            restLogger.exception(logRecord, exception);
            throw new RuntimeException(exception);

        } finally {
            restLogger.wrapUp(logRecord);
        }

        return result;
    }

    @Override
    public void preCall(HttpEndpointLogRecord logRecord, InvocationContext ctx) throws IOException {
        logRecord.requestUrl = (requestUtil.getUrl().toString());
        logRecord.pkiDn = service.getCurrentUser().profile.pkiDn;
        logRecord.actionDate = new Date();
        Object[] params = ctx.getParameters();

        if ((params != null) && (params.length > 0)) {
            Object request = ctx.getParameters()[0];
            String requestString = xmlUtil.serialize(request, true);
            logRecord.request = requestString;
            logRecord.requestSize = requestString.length();
        }
    }

    @Override
    public void postCall(HttpEndpointLogRecord logRecord, Object result) throws IOException {
        String response = null;

        if (result instanceof Response) {
            response = ((Response) result).getEntity().toString();
            logRecord.httpResponseCode = ((Response) result).getStatus();
        } else {
            response = jsonUtil.serialize(result);
            logRecord.httpResponseCode = 200;
        }

        if (response != null) {
            logRecord.response = response;
            logRecord.responseSize = response.length();
        }
    }

    @Override
    public void exception(HttpEndpointLogRecord logRecord, Exception exception) {
        logRecord.errorMessage = StringUtil.getExceptionText(exception);
        logRecord.httpResponseCode = 500;
    }

    @Override
    public void wrapUp(HttpEndpointLogRecord logRecord) {
        maximoIncomingTrafficService.insertIncomingTrafficRecord(logRecord);
    }


    public IRestLogger getLogger() {
        return this;
    }

}
