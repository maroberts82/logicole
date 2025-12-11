package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;
import logicole.common.datamodels.communications.response.ResponseDisplayRecord;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.rest.ExternalRestApi;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;

@Api(tags = {"CommunicationsAdmin"})
@ApplicationScoped
@Path("/communicationsAdmin")
public class CommunicationsAdminRestApi extends ExternalRestApi<CommunicationsAdminService> {

    @GET
    @Path("/getCurrentUser")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    @GET
    @Path("/getProcessCodeList")
    public List<ProcessCode> getProcessCodeList() {
        return service.getProcessCodeList();
    }

    @GET
    @Path("/getProcessCodeListByProcessCode")
    public List<ProcessCode> getProcessCodeListByProcessCode(
        @QueryParam("processCode") String processCode) {
        return service.getProcessCodeListByProcessCode(processCode);
    }

    @GET
    @Path("/getProcessCodeByProcessCode")
    public ProcessCode getProcessCodeByProcessCode(
        @QueryParam("processCode") String processCode) {
        return service.getProcessCodeByProcessCode(processCode);
    }

    @GET
    @Path("/getProcessCodeById")
    public ProcessCode getProcessCodeById(@QueryParam("id") String id) {
        return service.getProcessCodeById(id);
    }

    @GET
    @Path("/getImageDataById")
    public ImageData getImageDataById(
        @QueryParam("id") String id) {
        return service.getImageDataById(id);
    }

    @GET
    @Path("/getImageDataByResponseUuid")
    public ImageData getImageDataByResponseUuid(
        @QueryParam("responseUuid") String responseUuid) {
        return service.getImageDataByResponseUuid(responseUuid);
    }

    @POST
    @Path("/saveImageData")
    public ImageData saveImageData(ImageData imageData) {
        return service.saveImageData(imageData);
    }

    @GET
    @Path("/getNextSequenceForOrgId")
    @ApiOperation(value = "Get next sequence value",
       notes = "Increment an existing sequence or create the sequence if it does not exist.  " +
            "Enter a organization label to specify a particular organization. Leave it blank to default to " +
            "the current organization." +
            "Enter a sequencePrefix value to specify the sequence name to increment or leave blank to use " +
            "the default. Examples of sequencePrefix values are 'sps', 'extout', 'maximo' and 'vai'.")
    public CommunicationsSequence getNextSequenceForOrgId(
        @QueryParam("orgIdentifier") String orgIdentifier,
        @QueryParam("sequencePrefix") String sequencePrefix) {

        return service.getNextSequenceForOrgId(orgIdentifier, sequencePrefix);
    }

    @GET
    @Path("/getNextUniqueIdForOrgId")
    @ApiOperation(value = "Get next unique id value",
        notes = "Increment an existing unique id or create the unique id if it does not exist.  " +
            "Enter a organization id to specify a particular organization.")
    public CommunicationsSequence getNextUniqueIdForOrgId(
        @QueryParam("orgId") String orgId) {
        return service.getNextUniqueIdForOrgId(orgId);
    }

    @GET
    @Path("/getNextCallNumberForOrgId")
    @ApiOperation(value = "Get next call number value",
        notes = "Increment an existing call number or create the call number if it does not exist.  " +
            "Enter a organization label to specify a particular organization. Leave it blank to default to " +
            "the current organization.")
    public CommunicationsSequence getNextCallNumberForOrgId(
        @QueryParam("orgIdentifier") String orgIdentifier) {
        return service.getNextCallNumberForOrgId(orgIdentifier);
    }

    @GET
    @Path("/getResponseDisplayList")
    @ApiOperation(value = "Consolidates response data by startDate, endDate, type and subType. Example date format: Mon Jan 6 2020")
    public List<ResponseDisplayRecord> getResponseDisplayList(@QueryParam("startDate") Date starDate,
                                                              @QueryParam("endDate") Date endDate,
                                                              @QueryParam("type") String type,
                                                              @QueryParam("subtype") String subtype) {
        return service.getResponseDisplayList(starDate, endDate, type, subtype);
    }

    @POST
    @Path("/dismissResponseAuditRecord")
    @ApiOperation(value = "Sets the dismiss values for a ResponseAudit record based on a ResponseDisplayRecord coming from the UI")
    public ResponseDisplayRecord dismissResponseAuditRecord(ResponseDisplayRecord responseDisplayRecord) {
        return service.dismissResponseAuditRecord(responseDisplayRecord);
    }


    @GET
    @Path("/getRequestTypes")
    public List<String> getRequestTypes() {
        return service.getRequestTypes();
    }

    @GET
    @Path("/getRequestSubtypes")
    public List<String> getRequestSubtypes() {
        return service.getRequestSubtypes();
    }

}
