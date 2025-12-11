package logicole.gateway.services.abi;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.staging.MoveRecordsResponse;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import java.util.List;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi/staging/moveRecords")
public class AbiStagingMoveRecordsRestApi extends ExternalRestApi<AbiStagingMoveRecordsService> {

    @POST
    @Path("/moveStagingRecordsToProduction")
    public MoveRecordsResponse moveStagingRecordsToProduction(List<String> idList) {
        return service.moveStagingRecordsToProduction(idList);
    }

    @GET
    @Path("/moveApprovedStagingRecordsToProduction")
    public MoveRecordsResponse moveApprovedStagingRecordsToProduction() {
        return service.moveApprovedStagingRecordsToProduction();
    }
}
