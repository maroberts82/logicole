package logicole.gateway.services.dmlss;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.restserver.http.RequestUtil;
import logicole.gateway.rest.ExternalRestApi;
import logicole.gateway.services.communications.IncomingTrafficService;
import logicole.gateway.services.ehr.IRestLogger;
import org.apache.commons.io.IOUtils;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInputImpl;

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
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Api(tags = {"DmlssExternal"})
@ApplicationScoped
@Path("/dmlss/external")
public class DmlssExternalRestApi extends ExternalRestApi<DmlssExternalService> implements IRestLogger {
    @Inject
    private IncomingTrafficService incomingTrafficService;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private RequestUtil requestUtil;
    @Inject
    private MultiPartFormUtil uploadUtil;

    @POST
    @Path("/sendDmlssStatus")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_PLAIN)
    @ApiOperation(value = "Upload a REACHBACK status file (XML) from DMLSS. " +
            "The multipart form will have two pieces of data: The target file name and the file")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "Target file name",
                    name = "name",
                    paramType = "formData", required = true),
            @ApiImplicitParam(value = "Select a file to upload",
                    dataType = "java.io.File", name = "file",
                    paramType = "formData", required = true)
    })
    public Response sendDmlssStatus(@ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {
        String fileContentString;
        String targetNameContentString;
        InputPart inputPartFile = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPartFile.getHeaders());

        try {
            fileContentString = getFileContent(form);
            targetNameContentString = getNameContent(form);
        } catch (IOException ioe) {
            throw new ApplicationException("Unable to upload file " + uploadedFileName);
        }

        String validationResult = service.acceptStatusFromDmlss(targetNameContentString, fileContentString);
        Response.ResponseBuilder response;

        if (StringUtil.isEmptyOrNull(validationResult) || StringUtil.safeToUppercase(validationResult).contains("INVALID")) {
            response = Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE).entity(validationResult);
        } else {
            response = Response.ok().type(MediaType.TEXT_PLAIN_TYPE).entity(validationResult);
        }

        return response.build();
    }

    private String getFileContent(MultipartFormDataInput form) throws IOException {
        byte[] fileContent;
        InputPart inputPartFile = uploadUtil.getInputPart(form, "file");

        InputStream inputStreamFile = inputPartFile.getBody(InputStream.class, null);
        fileContent = IOUtils.toByteArray(inputStreamFile);
        return (new String(fileContent, StandardCharsets.UTF_8));
    }

    private String getNameContent(MultipartFormDataInput form) throws IOException {
        byte[] targetNameContent;
        InputPart inputPartName = uploadUtil.getInputPart(form, "name");

        InputStream inputStreamName = inputPartName.getBody(InputStream.class, null);
        targetNameContent = IOUtils.toByteArray(inputStreamName);
        return (new String(targetNameContent, StandardCharsets.UTF_8));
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
            Object request = params[0];
            String requestString = request.toString();

            if (request instanceof MultipartFormDataInputImpl) {
                MultipartFormDataInput form = (MultipartFormDataInputImpl) request;

                requestString = String.format("Target name = %s. Content = %s", getNameContent(form), getFileContent(form));
            }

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
        incomingTrafficService.insertIncomingTrafficRecord(logRecord);
    }

    public IRestLogger getLogger() {
        return this;
    }
}
