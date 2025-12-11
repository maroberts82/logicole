package logicole.gateway.services.system.businessevent;

import io.swagger.annotations.Api;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"BusinessEventHistory"})
@ApplicationScoped
@Path("/businessEventHistory")
public class BusinessEventRestApi extends ExternalRestApi<BusinessEventHistoryService> {

    @GET
    @Path("searchBusinessEventHistory")
    public List<BusinessEventHistory> searchBusinessEventHistory (
            @QueryParam("subsystem") String subsystem,
            @QueryParam("searchString") String searchString) {
        return service.searchBusinessEventHistory(subsystem, searchString);
    }

    @GET
    @Path("getBusinessEventHistoryServices")
    public List<String> getBusinessEventHistoryServices () {
        return service.getBusinessEventHistoryServices();
    }

    @GET
    @Path("findByReferencObjectId")
    public List<BusinessEventHistory> findByReferencObjectId(@QueryParam("id") String id) {
        return service.findByReferencObjectId(id);
    }

    @GET
    @Path("getBusinessEventById")
    public BusinessEventHistory getBusinessEventById(@QueryParam("id") String id, @QueryParam("area") String area) {
        return service.getBusinessEventById(id, area);
    }

    @POST
    @Path("getTransactionHistorySearchResults")
    public SearchResult<BusinessEventHistory> getTransactionHistorySearchResults(@QueryParam("subsystem") String subsystem,
                                                                                 SearchInput searchInput) {
        return service.getTransactionHistorySearchResults(subsystem, searchInput);
    }

}
