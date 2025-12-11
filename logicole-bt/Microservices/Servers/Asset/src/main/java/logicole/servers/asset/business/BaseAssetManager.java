package logicole.servers.asset.business;

import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.asset.dao.AssetConfigurationDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class BaseAssetManager extends BaseManager {

    @Inject
    protected AssetConfigurationDao assetConfigurationDao;
    @Inject
    protected JSONUtil jsonUtil;

    @PostConstruct
    public void postConstruct() {
        setDatabaseProperties("asset");
    }

    Map<String, SearchCategory> getSearchCategoryMap(String configName) {
        Configuration config = assetConfigurationDao.getConfigProperty(configName);
        List<String> categories = StringUtil.convertCsvToList(config.value, StringUtil.EIncludeEmpty.No);
        Map<String, SearchCategory> categoryMap = new HashMap<>();

        if (!ListUtil.isEmpty(categories)) {
            String[] categoryItem = null;
            SearchCategory categoryObj;
            for (String category : categories) {
                categoryItem = category.trim().split(":");
                if (categoryItem != null && categoryItem.length >= 2) {
                    categoryObj = new SearchCategory();
                    categoryObj.name = categoryItem[1].trim();  // internal name
                    if (categoryItem.length == 3 && !StringUtil.isEmptyOrNull(categoryItem[2].trim()))
                        categoryObj.dataType = categoryItem[2].trim();
                    categoryMap.put(categoryItem[0].trim(), categoryObj);
                }
            }
        }

        return categoryMap;

    }

    List<String> getTextSearchFields(String configName) {
        return getSearchConfigValue(configName);
    }

    List<String> getSearchConfigValue(String configName) {
        Configuration config = assetConfigurationDao.getConfigProperty(configName);
        List<String> fields = StringUtil.convertCsvToList(config.value, StringUtil.EIncludeEmpty.No);
        if (fields == null)
            fields = new ArrayList<>(0);
        return fields;
    }

    public ESearchEngine getSearchEngine(String searchEngineName) {
        Configuration config = assetConfigurationDao.getConfigProperty(searchEngineName);
        ESearchEngine searchEngine = ESearchEngine.MONGO;
        if (config.value.equalsIgnoreCase(ESearchEngine.ELASTIC.getJsonValue())) {
            searchEngine = ESearchEngine.ELASTIC;
        } else if (config.value.equalsIgnoreCase(ESearchEngine.MONGO.getJsonValue())) {
            searchEngine = ESearchEngine.MONGO;
        }
        return searchEngine;
    }

    int getSearchResultLimit() {
        Configuration config = assetConfigurationDao.getConfigProperty("searchResultLimit");
        return Integer.valueOf(config.value);
    }

    @SuppressWarnings("rawtypes")
    Class getCategoryDataType(String categoryName, Map<String, SearchCategory> categoryMap) {
        Class clazz = String.class;

        SearchCategory category = categoryMap.get(categoryName);

        if (category.dataType.equalsIgnoreCase("Boolean"))
            clazz = Boolean.class;
        else if (category.dataType.equalsIgnoreCase("Date"))
            clazz = Date.class;
        else if (category.dataType.equalsIgnoreCase("Integer"))
            clazz = Integer.class;
        else if (category.dataType.equalsIgnoreCase("Long"))
            clazz = Long.class;
        else if (category.dataType.equalsIgnoreCase("Float"))
            clazz = Float.class;

        return clazz;
    }

    protected void includeAssetTypeInSearchCriteria(SearchInput searchInput, EAssetType assetType) {
        if (searchInput.searchCriteria == null) {
            searchInput.searchCriteria = new ArrayList<>();
        }

        SearchCriterion assetTypeCriteria = new SearchCriterion();
        assetTypeCriteria.propName = "assetType";
        assetTypeCriteria.propValues = new String[]{EAssetType.MEDICAL_EQUIPMENT.toString()};
        assetTypeCriteria.method = SearchCriterion.SEARCH_METHOD_IN;
        searchInput.searchCriteria.add(assetTypeCriteria);
    }
}
