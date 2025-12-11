package logicole.servers.asset.business;

import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.servers.asset.dao.AssetConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class AssetHelper {
    
    @Inject
    private AssetConfigurationDao configurationDao;

    String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }
    
    void customizedfacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
        SearchCategory capacityUnit = facetCategoryMap.get("capacityUnit");
        capacityUnit.customizedBson = "{$unwind: {path:\"$features.capacity\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.capacity.capacityUnit\"}";
        
        SearchCategory capacityValue = facetCategoryMap.get("capacityValue");
        capacityValue.customizedBson = "{$unwind: {path:\"$features.capacity\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.capacity.capacityValue\"}";
        
        SearchCategory hazards = facetCategoryMap.get("hazards");
        hazards.customizedBson = "{$unwind: {path:\"$features.hazards\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.hazards\"}";
        
        SearchCategory specificationUnit = facetCategoryMap.get("specificationUnit");
        specificationUnit.customizedBson = "{$unwind: {path:\"$features.specifications\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.specifications.specificationUnit\"}";
        
        SearchCategory specificationValue = facetCategoryMap.get("specificationValue");
        specificationValue.customizedBson = "{$unwind: {path:\"$features.specifications\", preserveNullAndEmptyArrays:true}}, {$sortByCount:\"$features.specifications.specificationValue\"}";
    }
    
    SearchCriterion createSearchCriterionForAssetType(EAssetType assetType) {
        SearchCriterion searchCriterion = new SearchCriterion();
        searchCriterion.propName = "type";
        searchCriterion.method = SearchCriterion.SEARCH_METHOD_IN;
        List<String> assetTypes = new ArrayList<>();
        assetTypes.add(assetType.name());
        searchCriterion.propValues = assetTypes.toArray();
        return searchCriterion;
    }
    
    
}
