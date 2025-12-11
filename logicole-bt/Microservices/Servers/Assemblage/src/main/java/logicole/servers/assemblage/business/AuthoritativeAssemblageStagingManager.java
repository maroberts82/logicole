package logicole.servers.assemblage.business;

import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.assemblage.MoveStageAuthoritativeAssemblageResponse;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.assemblage.dao.AssemblageDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageProductDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageProductStagingDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageStagingDao;
import logicole.servers.assemblage.dao.ConfigurationDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class AuthoritativeAssemblageStagingManager extends BaseManager {
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private AuthoritativeAssemblageStagingDao authoritativeAssemblageStagingDao;
    @Inject
    private AuthoritativeAssemblageProductStagingDao authoritativeAssemblageProductStagingDao;
    @Inject
    private AuthoritativeAssemblageDao authoritativeAssemblageDao;
    @Inject
    private AuthoritativeAssemblageProductDao authoritativeAssemblageProductDao;
    @Inject
    private AssemblageDao assemblageDao;

    public AuthoritativeAssemblage addAuthoritativeAssemblageToStage(AuthoritativeAssemblage authoritativeAssemblage) {
        StringBuilder errMsg = new StringBuilder("Failed to create ! Missing");
        if (!validateRequiredFieldsForCreate(authoritativeAssemblage, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }
        authoritativeAssemblageStagingDao.insert(authoritativeAssemblage);
        return authoritativeAssemblage;
    }

    public AuthoritativeAssemblage updateAuthoritativeAssemblageToStage(AuthoritativeAssemblage authoritativeAssemblage) {
        StringBuilder errMsg = new StringBuilder("Failed to create ! Missing");
        if (!validateRequiredFieldsForCreate(authoritativeAssemblage, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }
        authoritativeAssemblageStagingDao.update(authoritativeAssemblage);
        return authoritativeAssemblageStagingDao.findById(authoritativeAssemblage.getId());
    }

    public AuthoritativeAssemblage addRejectComments(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageStagingDao.addRejectComments(authoritativeAssemblage.getId(), authoritativeAssemblage.rejectComments);
    }

    public AuthoritativeAssemblage removeRejectComments(AuthoritativeAssemblage authoritativeAssemblage) {
        return authoritativeAssemblageStagingDao.removeRejectComments(authoritativeAssemblage.getId());
    }

    public void deleteAuthoritativeAssemblageStagingItems(String authoritativeAssemblageId) {
        authoritativeAssemblageProductStagingDao.deleteByAuthoritativeAssemblageId(authoritativeAssemblageId);
    }

    public int addAuthoritativeAssemblageProductsToStage(List<AuthoritativeAssemblageProduct> items) {
        return authoritativeAssemblageProductStagingDao.addAuthoritativeAssemblageProductsToStage(items);
    }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsInStageByIdIn(String id)
    {
        return authoritativeAssemblageProductStagingDao.getAuthoritativeAssemblageProductsInStageByIdIn(id);
    }

    private boolean validateRequiredFieldsForCreate(AuthoritativeAssemblage authoritativeAssemblage, StringBuilder errMsg) {
        boolean isValid = true;

        if (StringUtil.isEmptyOrNull(authoritativeAssemblage.associatedOrganization)) {
            errMsg.append(" Associated Organization");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(authoritativeAssemblage.identifier)) {
            errMsg.append(" Identifier");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(authoritativeAssemblage.increment)) {
            errMsg.append(" Increment");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(authoritativeAssemblage.subAssemblage)) {
            errMsg.append(" Sub Assemblage");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(authoritativeAssemblage.description)) {
            errMsg.append(" Description");
            isValid = false;
        }
        return isValid;
    }

    public ESearchEngine getAuthoritativeAssemblageStagingSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("authoritativeAssemblageStagingSearchEngine")));
    }

    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageStagingSearchResults(SearchInput searchInput) {
        SearchResult<AuthoritativeAssemblage> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("authoritativeAssemblageStagingSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("authoritativeAssemblageStagingSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageStagingTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageStagingProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("authoritativeAssemblageStagingSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("authoritativeAssemblageStagingSearchResultLimit"));
        List<Document> returnDocuments = authoritativeAssemblageStagingDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, AuthoritativeAssemblage.class, searchResult);

        return searchResult;
    }

    public String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        return (config != null ? config.value : null);
    }

    public AuthoritativeAssemblage findStageAuthoritativeAssemblageById(String authoritativeAssemblageId) {
        return authoritativeAssemblageStagingDao.findById(authoritativeAssemblageId);
    }

    public void publishAuthoritativeAssemblageToProduction(AuthoritativeAssemblage authoritativeAssemblage) {
        updateAuthoritativeAssemblageToProduction(authoritativeAssemblage);
    }

    public MoveStageAuthoritativeAssemblageResponse moveApprovedStagingAuthoritativeAssemblagesToProduction() {
        MoveStageAuthoritativeAssemblageResponse response = new MoveStageAuthoritativeAssemblageResponse();
        List<AuthoritativeAssemblage> approvedStagingAuthoritativeAssemblages = authoritativeAssemblageStagingDao.getApprovedAuthoritativeAssemblagesInStage();
        approvedStagingAuthoritativeAssemblages.forEach(approved -> {
            response.idsThatWereMoved.add(approved.getId());
            updateAuthoritativeAssemblageToProduction(approved);
        });
        return response;
    }

    public List<AuthoritativeAssemblage> getApprovedAuthoritativeAssemblagesInStage() {
        return authoritativeAssemblageStagingDao.getApprovedAuthoritativeAssemblagesInStage();
    }


        private void updateAuthoritativeAssemblageToProduction(AuthoritativeAssemblage authoritativeAssemblage) {
        String stageId = authoritativeAssemblage.getId();
        authoritativeAssemblage.publishedDate = new Date();
        authoritativeAssemblage.source = stageId;

        AuthoritativeAssemblage existingRecord = authoritativeAssemblageDao.doesStageAuthoritativeAssemblageExistInProd(authoritativeAssemblage);
        if (existingRecord == null) {
            authoritativeAssemblageDao.insert(authoritativeAssemblage);

            List<AuthoritativeAssemblageProduct> products = authoritativeAssemblageProductStagingDao.getAuthoritativeAssemblageProductsInStageByIdIn(stageId);
            if (!products.isEmpty()) {
                products.forEach(p -> p.authoritativeAssemblageRef.id = authoritativeAssemblage.getId());
                authoritativeAssemblageProductDao.addAuthoritativeAssemblageProducts(products);
            }
        }
        else
        {
            authoritativeAssemblage.setId(existingRecord.getId());
            authoritativeAssemblageDao.update(authoritativeAssemblage);

            List<AuthoritativeAssemblageProduct> newProductList = authoritativeAssemblageProductStagingDao.getAuthoritativeAssemblageProductsInStageByIdIn(stageId);
            List<AuthoritativeAssemblageProduct> existingProductList = authoritativeAssemblageProductDao.getAuthoritativeAssemblageProductsById(authoritativeAssemblage.getId());

            for(AuthoritativeAssemblageProduct newProduct : newProductList)
            {
                newProduct.authoritativeAssemblageRef.id = existingRecord.getId();

                List<AuthoritativeAssemblageProduct> foundProduct = existingProductList.stream().filter(product -> product.productIdentifier.equals(newProduct.productIdentifier)).collect(Collectors.toList());

                if(!foundProduct.isEmpty())
                {
                    newProduct.setId(foundProduct.get(0).getId());
                    authoritativeAssemblageProductDao.update(newProduct);
                }
                else
                {
                    authoritativeAssemblageProductDao.insert(newProduct);
                }
            }

            for(AuthoritativeAssemblageProduct existingProduct : existingProductList)
            {
                List<AuthoritativeAssemblageProduct> foundProduct = newProductList.stream().filter(product -> product.productIdentifier.equals(existingProduct.productIdentifier)).collect(Collectors.toList());

                if(foundProduct.isEmpty())
                {
                    authoritativeAssemblageProductDao.delete(existingProduct);
                }
            }
        }

    }

    public void markOutOfDateInstances(AuthoritativeAssemblage authoritativeAssemblage) {
        List<Assemblage> assemblages = assemblageDao.getAssemblages(authoritativeAssemblage.identifier, authoritativeAssemblage.increment, authoritativeAssemblage.subAssemblage);
        for (Assemblage assemblage: assemblages) {
            assemblage.outOfDateFlag = true;
            assemblageDao.update(assemblage);
        }
    }
}
