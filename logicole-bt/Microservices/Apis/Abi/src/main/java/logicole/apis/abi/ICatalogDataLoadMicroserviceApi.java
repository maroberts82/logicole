package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.item.Item;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/dataLoad")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICatalogDataLoadMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/updateItem")
    Item updateItem(Item item);

    @GET
    @Path("/loadBusinesses")
    void loadBusinesses();

    @POST
    @Path("/loadSiteBusinesses")
    void loadSiteBusinesses(List<String> manufacturers);

    @GET
    @Path("/populateBusinessRefs")
    void populateBusinessRefs();

    @GET
    @Path("/processUdrTransactions")
    void processUdrTransactions();

}
