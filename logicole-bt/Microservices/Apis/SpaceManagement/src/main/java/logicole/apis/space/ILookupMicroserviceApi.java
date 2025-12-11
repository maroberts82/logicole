package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.space.lookupdata.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ILookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAttributeTypeById")
    AttributeType getAttributeTypeById(@QueryParam("id") String id);

    @GET
    @Path("/getAttributeTypeList")
    List<String> getAttributeTypeList();

    @GET
    @Path("/getAttributeTypeByType")
    List<AttributeType> getAttributeTypeByType(@QueryParam("type") String type);

    @GET
    @Path("/getAllAttributeType")
    List<AttributeType> getAllAttributeType();

    @POST
    @Path("/createNewAttributeType")
    AttributeType createNewAttributeType(AttributeType attributeType);

    @POST
    @Path("/saveAttributeType")
    AttributeType saveAttributeType(AttributeType attributeType);

    @GET
    @Path("/deleteAttributeType")
    boolean deleteAttributeType(@QueryParam("id") String id);

    @GET
    @Path("/getCleaningRequirementById")
    CleaningRequirement getCleaningRequirementById(@QueryParam("id") String id);

    @GET
    @Path("/getAllCleaningRequirement")
    List<CleaningRequirement> getAllCleaningRequirement();

    @POST
    @Path("/createNewCleaningRequirement")
    CleaningRequirement createNewCleaningRequirement(CleaningRequirement cleaningRequirement) ;

    @GET
    @Path("/getCleaningRequirementByCode")
    CleaningRequirement getCleaningRequirementByCode(@QueryParam("code") String code);

    @POST
    @Path("/saveCleaningRequirement")
    CleaningRequirement saveCleaningRequirement(CleaningRequirement cleaningRequirement);

    @GET
    @Path("/deleteCleaningRequirement")
    boolean deleteCleaningRequirement(@QueryParam("id") String id) ;

    @GET
    @Path("/getHazardTypeById")
    HazardType getHazardTypeById(@QueryParam("id") String id);

    @GET
    @Path("/getHazardTypeByName")
    HazardType getHazardTypeByName(@QueryParam("name") String name);

    @GET
    @Path("/getAllHazardType")
    List<HazardType> getAllHazardType();

    @POST
    @Path("/createNewHazardType")
    HazardType createNewHazardType(HazardType hazardType) ;

    @POST
    @Path("/saveHazardType")
    HazardType saveHazardType(HazardType hazardType) ;

    @GET
    @Path("/deleteHazardType")
    boolean deleteHazardType(@QueryParam("id") String id);

    @GET
    @Path("/getRoomTypeByName")
    SpaceType getRoomTypeByName(@QueryParam("name") String name);

    @GET
    @Path("/getRoomTypeById")
    SpaceType getRoomTypeById(@QueryParam("id") String id);

    @GET
    @Path("/getRoomTypeBySubtypeCode")
    SpaceType getRoomTypeBySubtypeCode(@QueryParam("subtypeCode") String subtypeCode);

    @GET
    @Path("/getAllRoomType")
    List<SpaceType> getAllRoomType();

    @POST
    @Path("/createNewRoomType")
    SpaceType createNewRoomType(SpaceType roomType) ;

    @POST
    @Path("/saveRoomType")
    SpaceType saveRoomType(SpaceType roomType) ;

    @GET
    @Path("/deleteRoomType")
    public boolean deleteRoomType(@QueryParam("id") String id) ;

    @GET
    @Path("/getAllZoneType")
    List<ZoneType> getAllZoneType();

    @GET
    @Path("/getZoneTypeByName")
    ZoneType getZoneTypeByName(@QueryParam("name") String name);

    @GET
    @Path("/getZoneTypeById")
    ZoneType getZoneTypeById(@QueryParam("id") String id);

    @POST
    @Path("/createNewZoneType")
    ZoneType createNewZoneType(ZoneType zoneType);

    @POST
    @Path("/saveZoneType")
    ZoneType saveZoneType(ZoneType zoneType) ;

    @GET
    @Path("/deleteZoneType")
    boolean deleteZoneType(@QueryParam("id") String id);
}
