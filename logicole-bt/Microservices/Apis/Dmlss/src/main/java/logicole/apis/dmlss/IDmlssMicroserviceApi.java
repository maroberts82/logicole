package logicole.apis.dmlss;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.DmlssInventoryRecord;
import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.common.datamodels.dmlss.SearchInputDmlesInventoryRecord;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.system.InitializationRoutineResult;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/dmlss")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDmlssMicroserviceApi extends IMicroserviceApi {

    //region Dmlss Function Configuration

    @GET
    @Path("/getDmlssFunction")
    DmlssFunction getDmlssFunction(@QueryParam("dmlssFunctionId") String dmlssFunctionId);

    @GET
    @Path("/getAllDmlssFunctions")
    List<DmlssFunction> getAllDmlssFunctions();

    //endregion


    //region Dmlss Server Function Configuration

    @GET
    @Path("/setAllowDmlssServerFunction")
    DmlssServerFunction.Configuration setAllowDmlssServerFunction(@QueryParam("dmlssServerId") String dmlssServerId, @QueryParam("dmlssFunctionId") String dmlssFunctionId, @QueryParam("isAllowed") Boolean isAllowed);

    @GET
    @Path("/setAllowAllDmlssServerFunction")
    List<DmlssServer> setAllowAllDmlssServerFunction(@QueryParam("dmlssFunctionId") String dmlssFunctionId, @QueryParam("isAllowed") Boolean isAllowed);

    @POST
    @Path("/saveDmlssServerFunctionConfiguration")
    DmlssServerFunction.Configuration saveDmlssServerFunctionConfiguration(@QueryParam("dmlssServerId") String dmlssServerId, DmlssServerFunction dmlssServerFunction);

    //endregion

    @GET
    @Path("/getDmlssServersForCriticalItemInventory")
    List<DmlssServer> getDmlssServersForCriticalItemInventory();

    @GET
    @Path("/getDmlssInventoryRecords")
    List<DmlssInventoryRecord> getDmlssInventoryRecords();

    @POST
    @Path("/updateDmlssInventoryRecords")
    void updateDmlssInventoryRecords(@QueryParam("dodaac") String dodaac, List<DmlssInventoryRecord> dmlssInventoryRecords);



    @GET
    @Path("/getAllDmlssServers")
    List<DmlssServer> getAllDmlssServers();

    @POST
    @Path("/saveDmlssServer")
    DmlssServer saveDmlssServer(DmlssServer dmlssServer);

    @GET
    @Path("/deleteDmlssServer")
    boolean deleteDmlssServer(@QueryParam("id") String id);


    @GET
    @Path("/getDmlssServer")
    DmlssServer getDmlssServer(@QueryParam("id") String id);

    @GET
    @Path("/recordDmlssServerCommunicationSuccess")
    void recordDmlssServerCommunicationSuccess(@QueryParam("dmlssServerId") String dmlssServerId);

    @GET
    @Path("/recordDmlssServerCommunicationFailure")
    void recordDmlssServerCommunicationFailure(@QueryParam("dmlssServerId") String dmlssServerId, @QueryParam("message") String message);

    @GET
    @Path("/clearCriticalItemInventoryRecords")
    void clearCriticalItemInventoryRecords(@QueryParam("dmlssServerId") String dmlssServerId);

    @POST
    @Path("/initiateDmlssFunction")
    DmlssFunction.Transaction initiateDmlssFunction(String dmlssFunctionId);

    @POST
    @Path("/recordDmlssFunctionCompletion")
    DmlssFunction.Transaction recordDmlssFunctionCompletion(DmlssFunction.Transaction dmlssFunctionTransaction);

    @GET
    @Path("/getDmlssServersForFunction")
    List<DmlssServer> getDmlssServersForFunction(@QueryParam("id") String id);

    @POST
    @Path("/initiateDmlssServerFunction")
    DmlssServerFunction.Transaction initiateDmlssServerFunction(DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef, @QueryParam("dmlssServerId") String dmlssServerId);

    @POST
    @Path("/recordDmlssServerFunctionCompletion")
    DmlssServerFunction.Transaction recordDmlssServerFunctionCompletion(DmlssServerFunction.Transaction dmlssServerFunctionTransaction);

    @POST
    @Path("/createDmlssFunctions")
    InitializationRoutineResult createDmlssFunctions(List<DmlssFunction> dmlssFunctions);

    @GET
    @Path("/ensureDmlssFunctionExists")
    void ensureDmlssFunctionExists(@QueryParam("functionId") String functionId, @QueryParam("name") String name);
}
