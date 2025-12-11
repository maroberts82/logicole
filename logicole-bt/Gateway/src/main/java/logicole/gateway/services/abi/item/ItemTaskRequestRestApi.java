package logicole.gateway.services.abi.item;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi/item/taskrequests")
public class ItemTaskRequestRestApi extends ExternalRestApi<ItemTaskRequestService> {
    @GET
    @Path("/getAllItemTaskRequests")
    public List<ItemTaskRequest> getAllItemTaskRequests() {
        return service.getAllItemTaskRequests();
    }

    @GET
    @Path("/deleteTaskRequest")
    public Integer deleteTaskRequest(@QueryParam("id") String id) { return service.deleteTaskRequest(id); }
}
