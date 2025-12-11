package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;

import java.util.Date;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICommunicationsAdminMicroserviceApi extends IMicroserviceApi  {

    @GET
    @Path("/getProcessCodeList")
    List<ProcessCode> getProcessCodeList();

    @GET
    @Path("/getProcessCodeListByProcessCode")
    List<ProcessCode> getProcessCodeListByProcessCode(@QueryParam("processCode") String processCode);

    @GET
    @Path("/getProcessCodeByProcessCode")
    ProcessCode getProcessCodeByProcessCode(@QueryParam("processCode") String processCode);

    @GET
    @Path("/getProcessCodeById")
    ProcessCode getProcessCodeById(@QueryParam("id") String id);

    @GET
    @Path("/getImageDataById")
    ImageData getImageDataById(
            @QueryParam("id") String id);

    @GET
    @Path("/getImageDataByResponseUuid")
    ImageData getImageDataByResponseUuid(
        @QueryParam("responseUuid") String responseUuid);

    @POST
    @Path("/saveImageData")
    ImageData saveImageData(ImageData imageData);

    @GET
    @Path("/getNextSequenceForOrgId")
    CommunicationsSequence getNextSequenceForOrgId(
        @QueryParam("orgIdentifier") String orgIdentifier,
        @QueryParam("sequencePrefix") String sequencePrefix);

    @GET
    @Path("/getNextUniqueIdForOrgId")
    CommunicationsSequence getNextUniqueIdForOrgId(
        @QueryParam("orgIdentifier") String orgIdentifier);

    @GET
    @Path("/getNextCallNumberForOrgId")
    CommunicationsSequence getNextCallNumberForOrgId(
        @QueryParam("orgIdentifier") String orgIdentifier);

    @GET
    @Path("/getImageDataList")
    List<ImageData> getImageDataList(@QueryParam("startDate") Date startDate,
                                     @QueryParam("endDate") Date endDate,
                                     @QueryParam("type") String type,
                                     @QueryParam("subtype") String subtype,
                                     @QueryParam("nodes") List<String> nodes);
}
