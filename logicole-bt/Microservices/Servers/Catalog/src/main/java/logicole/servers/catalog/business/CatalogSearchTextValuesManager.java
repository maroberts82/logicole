package logicole.servers.catalog.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class CatalogSearchTextValuesManager {
    public void updateSearchTextValues(Catalog record) {
        record.searchTextValues = new ArrayList<>();

        if (Objects.nonNull(record.sellerProductIdentifier)) {
            String result = StringUtil.stripLeadingZerosAndNonAlphaNumerics(record.sellerProductIdentifier);
            updateSearchTextValuesIfDifferent(record.sellerProductIdentifier, result, record.searchTextValues);
        }

        if (Objects.nonNull(record.catalogItemIdentifier)) {
            String result = StringUtil.stripLeadingZerosAndNonAlphaNumerics(record.catalogItemIdentifier);
            updateSearchTextValuesIfDifferent(record.catalogItemIdentifier, result, record.searchTextValues);
        }

        if (Objects.nonNull(record.pricingAgreementIdentifier)) {
            String result = StringUtil.stripLeadingZerosAndNonAlphaNumerics(record.pricingAgreementIdentifier);
            updateSearchTextValuesIfDifferent(record.pricingAgreementIdentifier, result, record.searchTextValues);
        }

        if ((Objects.nonNull(record.additionalCatalogItemIdentifiers)) && (record.additionalCatalogItemIdentifiers.size() > 0)) {
            record.additionalCatalogItemIdentifiers.forEach((additionalCatalogItemIdentifier) -> {
                String result = StringUtil.stripLeadingZerosAndNonAlphaNumerics(additionalCatalogItemIdentifier);
                updateSearchTextValuesIfDifferent(additionalCatalogItemIdentifier, result, record.searchTextValues);
            });
        }
    }

    public List<String> getSearchTextValuesFieldList() {
        List<String> fieldList = new ArrayList<>();
        fieldList.add("sellerProductIdentifier");
        fieldList.add("catalogItemIdentifier");
        fieldList.add("pricingAgreementIdentifier");
        fieldList.add("additionalCatalogItemIdentifiers");
        return fieldList;
    }

    private void updateSearchTextValuesIfDifferent(String originalStr, String editedStr, List<String> searchTextValues) {
        if ((!StringUtil.isEmptyOrNull(originalStr)) &&
                (!StringUtil.isEmptyOrNull(editedStr)) &&
                (!originalStr.equals(editedStr))) {
            if (!searchTextValues.contains(editedStr)) {
                searchTextValues.add(editedStr);
            }
        }
    }
}
