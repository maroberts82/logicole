package logicole.apis.abi;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.MoveRecordsResponse;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/staging/moveRecords")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiStagingMoveRecordsMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/publishRecordToProduction")
    ABiCatalogRecordUpdate publishRecordToProduction(AbiCatalogStaging abiCatalogStaging);

    @GET
    @Path("/moveApprovedStagingRecordsToProduction")
    MoveRecordsResponse moveApprovedStagingRecordsToProduction();
}
