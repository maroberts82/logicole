package logicole.servers.assemblage.business;

import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.*;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.assemblage.dao.*;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class AllowanceManager extends BaseManager {

    @Inject
    private ConfigurationDao configDao;

    @Inject
    private AssemblageDao assemblageDao;

    @Inject
    private AssemblageItemDao assemblageItemDao;

    @Inject
    private SearchHelper searchHelper;

    @Override
    public ESearchEngine getSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("allowanceSearchEngine")));
    }

    public SearchResult<AssemblageItem> getAssemblagesWithItem(SearchInput searchInput) {

        SearchResult<AssemblageItem> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("allowanceAssemblageWithItemSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("allowanceAssemblageWithItemSearchFacetCategories"));
        List<String> searchFieldNames = searchHelper.getSearchConfigValue(getConfigValue("allowanceTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("allowanceProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("allowanceSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("allowanceSearchResultLimit"));
        List<Document> returnDocuments = assemblageItemDao.aggregateSearch(searchInput, searchFieldNames, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, AssemblageItem.class, searchResult);

        return searchResult;
    }

    public SearchResult<AssemblageItem> getAssemblagesWithoutItem(SearchInput searchInput) {

        SearchResult<Assemblage> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("allowanceAssemblageWithoutItemSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("allowanceAssemblageWithoutItemSearchFacetCategories"));
        List<String> searchFieldNames = searchHelper.getSearchConfigValue(getConfigValue("allowanceTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("allowanceProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("allowanceSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("allowanceSearchResultLimit"));
        List<Document> returnDocuments = assemblageDao.aggregateSearch(searchInput, searchFieldNames, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, Assemblage.class, searchResult);

        SearchResult<AssemblageItem> searchResultAssemblageItem = new SearchResult<>();
        searchResultAssemblageItem.aggregations = searchResult.aggregations;
        searchResultAssemblageItem.limit = searchResult.limit;
        searchResultAssemblageItem.total = searchResult.total;

        AssemblageItem assemblageItem;
        for (Assemblage assemblage : searchResult.results) {

            assemblageItem = new AssemblageItem();
            assemblageItem.assemblageRef = assemblage.getRef();
            searchResultAssemblageItem.results.add(assemblageItem);
        }

        return searchResultAssemblageItem;
    }

    public AssemblageItem getAssemblageItemById(String id) {
        return assemblageItemDao.getAssemblageItemById(id);
    }

    public void updateAssemblageItem(AssemblageItem assemblageItem) {
        assemblageItemDao.update(assemblageItem);
    }

    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        assemblageItemDao.delete(assemblageItem);
    }

    public List<AssemblageItem> addAssemblageItems(List<AssemblageItem> assemblageItemsToAdd) {
        List<HashMap<String, String>> foundItems = assemblageItemDao.getExistingAssemblageItems(assemblageItemsToAdd);
        List<AssemblageItem> itemsToAdd = new ArrayList<>();
        List<AssemblageItem> itemsToUpdate = new ArrayList<>();
        List<AssemblageItem> allItems = new ArrayList<>();
        boolean foundItem = false;
        for (AssemblageItem item : assemblageItemsToAdd) {
            for (HashMap<String, String> hm: foundItems) {
                if (hm.get("assemblageId").equals(item.assemblageRef.id) &&
                hm.get("catalogItemIdentifier").equals(item.catalogRef.catalogItemIdentifier) &&
                hm.get("enterpriseProductIdentifier").equals(item.itemRef.enterpriseProductIdentifier)) {
                    item.id = hm.get("id");
                    itemsToUpdate.add(item);
                    foundItem = true;
                }
            }
            if (!foundItem) {
                itemsToAdd.add(item);
            }
            foundItem = false;
        }
        if (!itemsToAdd.isEmpty()) {
            assemblageItemDao.addAssemblageItems(itemsToAdd);
            allItems.addAll(itemsToAdd);
        }
        if (!itemsToUpdate.isEmpty()) {
            assemblageItemDao.updateItemsAllowance(itemsToUpdate);
            allItems.addAll(itemsToUpdate);
        }

        return allItems;
    }

    private String getConfigValue(String name) {
        Configuration config = configDao.getConfigProperty(name);
        return (config != null ? config.value : null);
    }
}
