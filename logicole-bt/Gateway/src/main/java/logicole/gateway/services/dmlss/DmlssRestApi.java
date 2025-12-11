package logicole.gateway.services.dmlss;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.common.datamodels.dmlss.SearchInputDmlesInventoryRecord;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.List;

@Api(tags = {"Dmlss"})
@ApplicationScoped
@Path("/dmlss")

public class DmlssRestApi extends ExternalRestApi<DmlssService> {




    //region Dmlss Server Function
    @GET
    @Path("/setAllowAllDmlssServerFunction")
    public List<DmlssServer> setAllowAllDmlssServerFunction(@QueryParam("dmlssFunctionId") String dmlssFunctionId,
                                                            @QueryParam("isAllowed") boolean isAllowed){
        return service.setAllowAllDmlssServerFunction(EDmlssFunctionDefinition.getById(dmlssFunctionId), isAllowed);
    }

    @GET
    @Path("/setAllowDmlssServerFunction")
    public DmlssServerFunction.Configuration setAllowDmlssServerFunction(@QueryParam("dmlssServerId") String dmlssServerId,
                                                                            @QueryParam("dmlssFunctionId") String dmlssFunctionId,
                                                                            @QueryParam("isAllowed") boolean isAllowed){
        return service.setAllowDmlssServerFunction(dmlssServerId, EDmlssFunctionDefinition.getById(dmlssFunctionId), isAllowed);
    }

    @POST
    @Path("/saveDmlssServerFunctionConfiguration")
    public DmlssServerFunction.Configuration saveDmlssServerFunctionConfiguration(DmlssServerFunction dmlssServerFunction, @QueryParam("dmlssServerId") String dmlssServerId){
        return service.saveDmlssServerFunctionConfiguration(dmlssServerId, dmlssServerFunction);
    }

    //endregion

    //region Critical Item Inventory Pull



    @GET
    @Path("/clearCriticalItemInventoryRecords")
    @ApiOperation(value = "Clears Critical Item Inventory Records for selected DMLSS site")
    public void clearCriticalItemInventoryRecords(@QueryParam("dmlssServerId") String dmlssServerId) {
        service.clearCriticalItemInventoryRecords(dmlssServerId);
    }

    //endregion



//region Dmlss Server Management

    @GET
    @Path("/getAllDmlssServers")
    public List<DmlssServer> getAllDmlssServers() {
        return service.getAllDmlssServers();
    }

    @POST
    @Path("/saveDmlssServer")
    public DmlssServer saveDmlssServer(DmlssServer dmlssServer) {
        return service.saveDmlssServer(dmlssServer);
    }

    @GET
    @Path("/deleteDmlssServer")
    public boolean deleteDmlssServer(@QueryParam("id") String id) {
        return service.deleteDmlssServer(id);
    }

    //endregion

    @GET
    @Path("/checkDmlssServerConnectivity")
    @ApiOperation(value = "Checks connections for selected DMLSS site")
    public void checkDmlssServerConnectivity(@QueryParam("id") String id) {
        service.checkDmlssServerConnectivity(id);
    }

    @GET
    @Path("/checkAllDmlssServersConnectivity")
    @ApiOperation(value = "Checks connections for all DMLSS sites")
    public void checkAllDmlssServersConnectivity() {
        service.checkAllDmlssServersConnectivity();
    }

}
