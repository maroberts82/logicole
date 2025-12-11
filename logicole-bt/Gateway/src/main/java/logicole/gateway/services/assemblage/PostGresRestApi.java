package logicole.gateway.services.assemblage;

import io.swagger.annotations.Api;
import logicole.common.datamodels.assemblage.postgres.NsnProductDetail;
import logicole.common.datamodels.assemblage.postgres.PostGresProduct;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;

@Api(tags = {"AssemblageStaging"})
@ApplicationScoped
@Path("/assemblageStaging")
public class PostGresRestApi extends ExternalRestApi<PostGresService> {

    @GET
    @Path("/getProductData")
    public PostGresProduct getProductData(@QueryParam("itemIdentifier") String itemIdentifier) {
        return service.getProductData(itemIdentifier);
    }

    @GET
    @Path("/getAssemblageProductData")
    public SearchResult<NsnProductDetail> getAssemblageProductData(@QueryParam("nsn") String nsn){
        return service.getAssemblageProductData(nsn);
    }
}
