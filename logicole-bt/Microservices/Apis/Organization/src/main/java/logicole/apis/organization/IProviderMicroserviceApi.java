package logicole.apis.organization;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.organization.Provider;
import logicole.common.datamodels.organization.ProviderRef;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/provider")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IProviderMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/findProviderById")
    Provider findProviderById(@QueryParam("id") String id);

    @GET
    @Path("/getAllProviders")
    List<Provider> getAllProviders();

    @GET
    @Path("/getFinancialServiceProviders")
    List<Provider> getFinancialServiceProviders();

    @POST
    @Path("/saveProvider")
    Provider saveProvider(Provider provider);

    @POST
    @Path("/deleteProvider")
    void deleteProvider(String providerId);

    @GET
    @Path("hasProviderTypeBeenUsed")
    boolean hasProviderTypeBeenUsed(@QueryParam("providerType") String providerType);

    @GET
    @Path("getProviderRefsByType")
    List<ProviderRef> getProviderRefsByType(@QueryParam("providerType") String providerType);


}
