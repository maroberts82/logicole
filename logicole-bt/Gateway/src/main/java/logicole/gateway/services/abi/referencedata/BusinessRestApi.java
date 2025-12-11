package logicole.gateway.services.abi.referencedata;

import io.swagger.annotations.Api;
import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.abi.MergeBusinessInfo;
import logicole.common.datamodels.general.search.SimpleSearchResult;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"Abi"})
@ApplicationScoped
@Path("/abi")
public class BusinessRestApi extends ExternalRestApi<BusinessService> {
    @GET
    @Path("/getBusinessById")
    public Business getBusinessById(@QueryParam("id") String id) {
        return service.getBusinessById(id);
    }

    @POST
    @Path("/saveBusiness")
    public Business saveBusiness(Business business) {
        return service.saveBusiness(business);
    }

    @POST
    @Path("/deleteBusiness")
    public Integer deleteBusiness(Business business) {
        return service.deleteBusiness(business);
    }

    @POST
    @Path("/getBusinessSearchResults")
    public SimpleSearchResult<BusinessSummary> getBusinessSearchResults(String searchText) {
        return service.getBusinessSearchResults(searchText);
    }

    @GET
    @Path("/getAllBusinesses")
    public List<BusinessSummary> getAllBusinesses() {
        return service.getAllBusinesses();
    }

    @GET
    @Path("/getBusinessesNeedingReview")
    public List<BusinessSummary> getBusinessesNeedingReview() {
        return service.getBusinessesNeedingReview();
    }

    @POST
    @Path("/searchForBusinesses")
    public SearchResult<Business> searchForBusinesses(@NotNull SearchInput searchInput) {
        return service.searchForBusinesses(searchInput);
    }

    @POST
    @Path("/mergeBusinesses")
    public Business mergeBusinesses(MergeBusinessInfo info) {
        return service.mergeBusinesses(info);
    }

    @POST
    @Path("/getBusinessesByIds")
    public List<Business> getBusinessesByIds(List<String> ids) {
        return service.getBusinessesByIds(ids);
    }

    @POST
    @Path("/checkManufacturerName")
    public Business checkManufacturerName(@QueryParam("applyCasingAndSubstitutionRules") Boolean applyCasingAndSubstitutionRules,
                                          String businessName) {
        return service.checkManufacturerName(businessName, applyCasingAndSubstitutionRules);
    }

}
