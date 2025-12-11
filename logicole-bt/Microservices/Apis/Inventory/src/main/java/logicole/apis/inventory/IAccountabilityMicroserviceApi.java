package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Return.InventoryReturn;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/accountability")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAccountabilityMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getGainTypes")
    List<GainType> getGainTypes();

    @POST
    @Path("/recordGain")
    Integer recordGain(AccountabilityRecord accountabilityRecord);

    @GET
    @Path("/getAccountabilityLogsByItemLocationId")
    List<AccountabilityLog> getAccountabilityLogsByItemLocationId(@QueryParam("itemLocationId") String itemLocationId);

    @GET
    @Path("/getLossTypes")
    List<LossType> getLossTypes();

    @POST
    @Path("/recordLoss")
    Integer recordLoss(AccountabilityRecord accountabilityRecord);

    @POST
    @Path("/recordCommercialReturn")
    InventoryReturn recordCommercialReturn(AccountabilityRecord accountabilityRecord);

    @GET
    @Path("/getDestructionMethods")
    List<DestructionMethod> getDestructionMethods();

    @POST
    @Path("/recordDestruction")
    Integer recordDestruction(AccountabilityRecord accountabilityRecord);

    @POST
    @Path("/transferQuantity")
    InventoryRecord transferQuantity(AccountabilityRecord accountabilityRecord);

    @POST
    @Path("/recordCustomerReturn")
    Integer recordCustomerReturn(AccountabilityRecord accountabilityRecord);

    @POST
    @Path("/saveAccountabilityLog")
    AccountabilityLog saveAccountabilityLog(AccountabilityLog accountabilityLog);

    @POST
    @Path("/issueNonRoutine")
    AccountabilityRecordDTO issueNonRoutine(AccountabilityRecord accountabilityRecord);


}
