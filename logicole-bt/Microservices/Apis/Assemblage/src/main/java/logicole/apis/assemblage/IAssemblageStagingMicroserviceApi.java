package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.assemblage.MoveStageAuthoritativeAssemblageResponse;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/assemblageStaging")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssemblageStagingMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addAuthoritativeAssemblageToStage")
    AuthoritativeAssemblage addAuthoritativeAssemblageToStage(AuthoritativeAssemblage authoritativeassemblage);

    @POST
    @Path("/updateAuthoritativeAssemblageToStage")
    AuthoritativeAssemblage updateAuthoritativeAssemblageToStage(AuthoritativeAssemblage authoritativeassemblage);

    @POST
    @Path("/deleteAuthoritativeAssemblageStagingItems")
    void deleteAuthoritativeAssemblageStagingItems(String authoritativeAssemblageId);

    @POST
    @Path("/addAuthoritativeAssemblageProductsToStage")
    int addAuthoritativeAssemblageProductsToStage(List<AuthoritativeAssemblageProduct> items);

    @POST
    @Path("/addRejectComments")
    AuthoritativeAssemblage addRejectComments(AuthoritativeAssemblage authoritativeassemblage);

    @POST
    @Path("/removeRejectComments")
    AuthoritativeAssemblage removeRejectComments(AuthoritativeAssemblage authoritativeassemblage);

    @GET
    @Path("/getAuthoritativeAssemblageProductsInStageByIdIn")
    List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsInStageByIdIn(@QueryParam("id") String id);

    @GET
    @Path("getAuthoritativeAssemblageStagingSearchEngine")
    ESearchEngine getAuthoritativeAssemblageStagingSearchEngine();

    @POST
    @Path("/getAuthoritativeAssemblageStagingSearchResults")
    SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageStagingSearchResults(SearchInput searchInput);

    @POST
    @Path("/getAssemblageStagingNotifications")
    ApplicationNotificationWrapper getAssemblageStagingNotifications(ApplicationNotificationWrapper wrapper);

    @GET
    @Path("/moveApprovedStagingAuthoritativeAssemblagesToProduction")
    MoveStageAuthoritativeAssemblageResponse moveApprovedStagingAuthoritativeAssemblagesToProduction();

    @GET
    @Path("/getApprovedAuthoritativeAssemblagesInStage")
    public List<AuthoritativeAssemblage> getApprovedAuthoritativeAssemblagesInStage();


        @POST
    @Path("/publishAuthoritativeAssemblageToProduction")
    void publishAuthoritativeAssemblageToProduction(AuthoritativeAssemblage authoritativeAssemblage);

    @POST
    @Path("/markOutOfDateInstances")
    void markOutOfDateInstances(AuthoritativeAssemblage authoritativeAssemblage);

    @POST
    @Path("/findStageAuthoritativeAssemblageById")
    AuthoritativeAssemblage findStageAuthoritativeAssemblageById(String authoritativeAssemblageId);

    @POST
    @Path("/getAssemblageConfigurationValue")
    String getAssemblageConfigurationValue(String configurationPropertyName);
}
