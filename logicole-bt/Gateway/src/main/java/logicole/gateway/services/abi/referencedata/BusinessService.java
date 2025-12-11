package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IBusinessMicroserviceApi;
import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.abi.MergeBusinessInfo;
import logicole.common.datamodels.general.search.SimpleSearchResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.AbiStagingService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class BusinessService extends BaseGatewayService<IBusinessMicroserviceApi> {

    @Inject
    private AbiStagingService abiStagingService;

    public BusinessService() {
        super("Abi");
    }

    public Business getBusinessById(@QueryParam("id") String id) {
        return microservice.getBusinessById(id);
    }

    public Business saveBusiness(Business business) {
        return microservice.saveBusiness(business);
    }

    public Integer deleteBusiness(Business business) {
        return microservice.deleteBusiness(business);
    }

    public SimpleSearchResult<BusinessSummary> getBusinessSearchResults(String searchText) {
        return microservice.getBusinessSearchResults(searchText);
    }

    public List<BusinessSummary> getAllBusinesses() {
        return microservice.getAllBusinesses();
    }

    public List<BusinessSummary> getBusinessesNeedingReview() {
        return microservice.getBusinessesNeedingReview();
    }

    public SearchResult<Business> searchForBusinesses(SearchInput searchInput) {
        return microservice.searchForBusinesses(searchInput);
    }

    public Business mergeBusinesses(MergeBusinessInfo info){
        return microservice.mergeBusinesses(info);
    }

    public List<Business> getBusinessesByIds(List<String> ids){
        return microservice.getBusinessesByIds(ids);
    }

    public Business checkManufacturerName(String businessName) {
        return checkManufacturerName(businessName, false);
    }

    public Business checkManufacturerName(String businessName, boolean applyCasingAndSubstitutionRules) {
        if (applyCasingAndSubstitutionRules) {
            businessName = abiStagingService.applyCasingAndSubstitutionRules(businessName);
        }
        return microservice.checkManufacturerName(businessName);
    }

}
