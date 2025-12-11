package logicole.apis.abi.referencedata;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/referenceData")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IReferenceDataMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getCriticalItemCategoryByUnspscCode")
    CriticalItemCategoryRef getCriticalItemCategoryByUnspscCode(@QueryParam("unspscCode") Integer unspscCode);
}
