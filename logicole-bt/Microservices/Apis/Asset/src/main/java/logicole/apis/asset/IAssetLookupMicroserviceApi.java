package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.asset.lookup.AuthoritativeSpaceEquipmentCriteria;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691Summary;
import logicole.common.datamodels.asset.lookup.SpaceEquipmentCriteria;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/assetLookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAllAuthoritativeSpaceEquipmentCriteria")
    List<AuthoritativeSpaceEquipmentCriteria> getAllAuthoritativeSpaceEquipmentCriteria();

    @POST
    @Path("/getAllSpaceEquipmentCriteria")
    List<SpaceEquipmentCriteria> getAllSpaceEquipmentCriteria(OrganizationRef currentNodeRef);

    @GET
    @Path("/getSpaceEquipmentCriteriaById")
    SpaceEquipmentCriteria getSpaceEquipmentCriteriaById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getSpaceEquipmentRooms")
    List<SpaceEquipmentCriteria> getSpaceEquipmentRooms();

    @POST
    @Path("/addSpaceEquipmentCriteria")
    SpaceEquipmentCriteria addSpaceEquipmentCriteria(SpaceEquipmentCriteria sec);

    @POST
    @Path("/updateSpaceEquipmentCriteria")
    SpaceEquipmentCriteria updateSpaceEquipmentCriteria(SpaceEquipmentCriteria sec);

    @POST
    @Path("/deleteSpaceEquipmentCriteria")
    void deleteSpaceEquipmentCriteria(String secId);

    @GET
    @Path("/getSpaceEquipmentCriteriaByJsnAndRoomCode")
    SpaceEquipmentCriteria getSpaceEquipmentCriteriaByJsnAndRoomCode(@NotNull @QueryParam("jsn") String jsn,
                                                         @NotNull @QueryParam("roomCode") String roomCode);

    @GET
    @Path("/getAllMilitaryStandard1691")
    List<MilitaryStandard1691Summary> getAllMilitaryStandard1691();

    @GET
    @Path("/getMilitaryStandard1691ById")
    MilitaryStandard1691 getMilitaryStandard1691ById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getMilitaryStandard1691ByJsn")
    MilitaryStandard1691 getMilitaryStandard1691ByJsn(@NotNull @QueryParam("jsn") String jsn);
}
