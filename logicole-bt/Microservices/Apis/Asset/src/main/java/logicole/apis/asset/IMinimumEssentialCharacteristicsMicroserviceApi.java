package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristics;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/assetMec")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMinimumEssentialCharacteristicsMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getAllMinimumEssentialCharacteristics")
    List<MinimumEssentialCharacteristics> getAllMinimumEssentialCharacteristics(OrganizationRef currentNodeRef);

    @GET
    @Path("/getMinimumEssentialCharacteristicById")
    MinimumEssentialCharacteristics getMinimumEssentialCharacteristicById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/addMinimumEssentialCharacteristic")
    MinimumEssentialCharacteristics addMinimumEssentialCharacteristic(MinimumEssentialCharacteristics mec);

    @POST
    @Path("/updateMinimumEssentialCharacteristic")
    MinimumEssentialCharacteristics updateMinimumEssentialCharacteristic(MinimumEssentialCharacteristics mec);

    @POST
    @Path("/deleteMinimumEssentialCharacteristic")
    void deleteMinimumEssentialCharacteristic(String mecId);

    @POST
    @Path("/getMinimumEssentialCharacteristicByJsn")
    MinimumEssentialCharacteristics getMinimumEssentialCharacteristicByJsn(@NotNull @QueryParam("jsn") String jsn, OrganizationRef currentNodeRef);

    @POST
    @Path("/getMinimumEssentialCharacteristicsByDeviceCode")
    List<MinimumEssentialCharacteristics> getMinimumEssentialCharacteristicsByDeviceCode(@NotNull @QueryParam("deviceCode") String deviceCode, OrganizationRef currentNodeRef);
}
