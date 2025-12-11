package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.GfebsWrapper;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/wbs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceIngestMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/ingestWbs")
    void ingestWbs(GfebsWrapper gfebsWrapper);
}
