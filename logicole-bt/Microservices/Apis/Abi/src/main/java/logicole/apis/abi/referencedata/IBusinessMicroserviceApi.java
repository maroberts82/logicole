package logicole.apis.abi.referencedata;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.abi.MergeBusinessInfo;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.general.search.SimpleSearchResult;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/business")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IBusinessMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getBusinessById")
    Business getBusinessById(@QueryParam("id") String id);

    @POST
    @Path("/saveBusiness")
    Business saveBusiness(Business business);

    @POST
    @Path("/deleteBusiness")
    Integer deleteBusiness(Business business);

    @POST
    @Path("/getBusinessSearchResults")
    SimpleSearchResult<BusinessSummary> getBusinessSearchResults(String searchText);

    @GET
    @Path("/getAllBusinesses")
    List<BusinessSummary> getAllBusinesses();

    @GET
    @Path("/getBusinessesNeedingReview")
    List<BusinessSummary> getBusinessesNeedingReview();

    @POST
    @Path("/searchForBusinesses")
    SearchResult<Business> searchForBusinesses(SearchInput searchInput);

    @POST
    @Path("/mergeBusinesses")
    Business mergeBusinesses(MergeBusinessInfo info);

    @POST
    @Path("/getBusinessesByIds")
    List<Business> getBusinessesByIds(List<String> ids);

    @POST
    @Path("/checkManufacturerName")
    Business checkManufacturerName(String businessName);
}
