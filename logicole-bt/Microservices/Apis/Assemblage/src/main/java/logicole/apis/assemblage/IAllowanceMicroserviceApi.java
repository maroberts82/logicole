package logicole.apis.assemblage;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/allowance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAllowanceMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("getSearchEngine")
    ESearchEngine getSearchEngine();

    @POST
    @Path("/getAssemblagesWithItem")
    SearchResult<AssemblageItem> getAssemblagesWithItem(SearchInput searchInput);

    @POST
    @Path("/getAssemblagesWithoutItem")
    SearchResult<AssemblageItem> getAssemblagesWithoutItem(SearchInput searchInput);

    @POST
    @Path("/getAssemblageItemById")
    AssemblageItem getAssemblageItemById(String id);

    @POST
    @Path("/updateAssemblageItem")
    void updateAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/deleteAssemblageItem")
    void deleteAssemblageItem(AssemblageItem assemblageItem);

    @POST
    @Path("/addAssemblageItems")
    List<AssemblageItem> addAssemblageItems(List<AssemblageItem> assemblageItemsToAdd);
}
