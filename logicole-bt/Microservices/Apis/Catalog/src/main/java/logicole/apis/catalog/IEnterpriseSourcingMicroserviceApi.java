package logicole.apis.catalog;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.catalog.EnterpriseSourceSummary;
import logicole.common.datamodels.catalog.EnterpriseSourcing;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/enterpriseSourcing")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEnterpriseSourcingMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getById")
    EnterpriseSourcing getById(@QueryParam("id") String id);

    @POST
    @Path("/findByIds")
    List<EnterpriseSourcing> findByIds(List<String> ids);

    @POST
    @Path("/saveEnterpriseSourcing")
    EnterpriseSourcing saveEnterpriseSourcing(EnterpriseSourcing enterpriseSourcing);

    @POST
    @Path("/getEnterpriseSourcingSearchResults")
    SearchResult<EnterpriseSourceSummary> getEnterpriseSourcingSearchResults(SearchInput searchInput);

    @GET
    @Path("/getEnterpriseSourcingByItemId")
    List<EnterpriseSourcing> getEnterpriseSourcingByItemId(@QueryParam("itemId") String itemId);
}
