package logicole.servers.abi;

import logicole.apis.abi.referencedata.IBusinessMicroserviceApi;
import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.BusinessSummary;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.abi.MergeBusinessInfo;
import logicole.common.datamodels.general.search.SimpleSearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.referencedata.BusinessManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;

@ApplicationScoped
public class BusinessMicroservice extends Microservice implements IBusinessMicroserviceApi {

    @Inject
    private BusinessManager businessManager;

    public BusinessMicroservice() {
        super("ABi Package Unit Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = businessManager;
    }

    @Override
    public Business getBusinessById(String id) {
        return businessManager.getBusinessById(id);
    }

    @Override
    public Business saveBusiness(Business business) {
        return businessManager.saveBusiness(business);
    }

    @Override
    public Integer deleteBusiness(Business business) {
        return businessManager.deleteBusiness(business);
    }

    @Override
    public SimpleSearchResult<BusinessSummary> getBusinessSearchResults(String searchText) {
        return businessManager.getBusinessSearchResults(searchText);
    }

    @Override
    public List<BusinessSummary> getAllBusinesses() {
        return businessManager.getAllBusinesses();
    }

    @Override
    public List<BusinessSummary> getBusinessesNeedingReview() {
        return businessManager.getBusinessesNeedingReview();
    }

    @Override
    public SearchResult<Business> searchForBusinesses(SearchInput searchInput) {
        return businessManager.searchForBusinesses(searchInput);
    }

    @Override
    public Business mergeBusinesses(MergeBusinessInfo info){
        return businessManager.mergeBusinesses(info);
    }

    @Override
    public List<Business> getBusinessesByIds(List<String> ids){
        return businessManager.getBusinessesByIds(ids);
    }

    @Override
    public Business checkManufacturerName(String businessName){
        return businessManager.checkManufacturerName(businessName);
    }
}

