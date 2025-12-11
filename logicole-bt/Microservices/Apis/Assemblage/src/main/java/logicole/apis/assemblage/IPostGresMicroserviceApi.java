package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.postgres.NsnProductDetail;
import logicole.common.datamodels.assemblage.postgres.PostGresProduct;
import logicole.common.datamodels.general.search.SearchResult;

import javax.ws.rs.*;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

@Path("/postgres")
@Produces(APPLICATION_JSON)
@Consumes(APPLICATION_JSON)
public interface IPostGresMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getProductData")
    PostGresProduct getProductData(@QueryParam("itemIdentifier") String itemIdentifier);

    @POST
    @Path("/getAssemblageProductData")
    SearchResult<NsnProductDetail> getAssemblageProductData(@QueryParam("nsn") String nsn);
}
