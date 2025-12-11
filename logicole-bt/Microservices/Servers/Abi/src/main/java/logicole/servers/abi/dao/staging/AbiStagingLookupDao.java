package logicole.servers.abi.dao.staging;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class AbiStagingLookupDao extends BaseAbiDao<AbiCatalogStaging> {

    @Inject
    private ListUtil listUtil;

    public AbiStagingLookupDao() {
        super(AbiCatalogStaging.class, "abiCatalogStaging");
    }

    public List<String> getProductStatusList() {
        String[] valueArray = {"Active", "Inactive", "Obsolete", "Replaced", "Off Market", "Discontinued"};
        return buildSortedStringList(getValueList("productStatus", valueArray));
    }

    public List<String> getDisposableReusableList() {
        String[] valueArray = {"Disposable", "Reusable"};
        return buildSortedStringList(getValueList("disposableReusable", valueArray));
    }

    public List<String> getSterileNonSterileList() {
        String[] valueArray = {"Sterile", "Nonsterile"};
        return buildSortedStringList(getValueList("sterileNonsterile", valueArray));
    }

    private List<String> buildSortedStringList(List<String> valueList) {
        if (null != valueList && !(valueList.isEmpty())) {
            valueList.sort((p1, p2) -> p1.compareTo(p2));
        }
        return valueList;
    }

    public List<String> getHazardCodeList() {
        String[] valueArray = {"Hazardous", "Nonhazardous"};
        return buildSortedStringList(getValueList("hazardCode", valueArray));
    }

    private List<String> getValueList(String attributeName, String[] requiredValues) {

        List<String> valueList = getQuery().distinct(attributeName, new BasicDBObject());
        valueList = listUtil.removeBlankValuesFromStringList(valueList);
        if (requiredValues != null) {
            addIfNotInCollection(valueList, requiredValues);
        }
        return valueList;
    }

    public List<String> getLatexCodeList() {
        String[] valueArray = {"Latex", "Latex-Free"};
        return buildSortedStringList(getValueList("latexCode", valueArray));
    }

    private void addIfNotInCollection(List<String> stringList, String[] itemArray) {
        for (String item : itemArray) {
            if (!stringList.contains(item) && !StringUtil.isBlankOrNull(item)) {
                stringList.add(item);
            }
        }
    }

    public List<String> getGenderList() {
        String[] valueArray = {"Male", "Female", "Unisex"};
        return buildSortedStringList(getValueList("gender", valueArray));
    }

    public List<String> getDrugCategoryCodeList() {
        String[] valueArray = {"ATC", "RX"};
        return buildSortedStringList(getValueList("drugCategory", valueArray));
    }

    public List<String> getManufacturerTypeaheadList() {
        return distinct(String.class,"manufacturer");
    }
}
