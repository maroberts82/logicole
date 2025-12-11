package logicole.servers.abi.business.search;

import logicole.common.datamodels.abi.AbiBarcodeInformation;
import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.datamodels.abi.staging.SearchAbiInput;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.DmlesSearchSource;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.SortField;
import logicole.common.datamodels.search.request.ESortOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.barcodes.BarcodeParser;
import logicole.servers.abi.dao.ProductNounDao;
import logicole.servers.abi.dao.ProductTypeDao;
import logicole.servers.abi.dao.search.AbiSearchDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@ApplicationScoped
public class AbiSearchManager extends BaseManager {

    @Inject
    private AbiSearchDao abiSearchDao;
    @Inject
    private BarcodeParser barcodeParser;
    @Inject
    private ProductNounDao productNounDao;
    @Inject
    private ProductTypeDao productTypeDao;

    private static final List<String> NUMERIC_FIELDS;
    private static final List<SortField> SORT_FIELDS;
    private static final String[] SEARCH_FIELDS = {
            "_searchall",
            "_searchitemnumbers"
    };

    private static final String[] RESPONSE_FIELDS = {
            "id",
            "age",
            "brandGeneric",
            "catalogSource",
            "clinicalDescription",
            "color",
            "commodityType",
            "commonModel",
            "deaCode",
            "deviceClassCode",
            "deviceClassText",
            "deviceCode",
            "deviceText",
            "diameter",
            "disposableReusable",
            "dosageForm",
            "drugCategory",
            "drugStrength",
            "drugUnit",
            "equipmentCount",
            "enterpriseProductIdentifier",
            "enterpriseProductIdentifierType",
            "flavor",
            "fragrance",
            "fullDescription",
            "gender",
            "genericId",
            "genericName",
            "ghxManufacturer",
            "ghxProductIdentifier",
            "hazardCode",
            "hcpcsCode",
            "hcpcsDescription",
            "hcpcsStatus",
            "inUseIndicator",
            "latexCode",
            "lengthWidthHeight",
            "lengthWidthHeight2",
            "locations",
            "longItemDescription",
            "manufacturer",
            "manufacturerCatalogNumber",
            "miscellaneous",
            "mmcPreferredProductIdentifier",
            "mmcProductIdentifiers",
            "netContentText",
            "netContentQuantity",
            "ndc",
            "packaging",
            "packagingDescription",
            "preferredProductIndicator",
            "productComposition",
            "productDocumentation",
            "productGroup",
            "productImages",
            "productLine",
            "productNoun",
            "productProperties",
            "productStatus",
            "productSubstituteGroup",
            "productType",
            "productUrl",
            "scriptproManufacturer",
            "secondaryProductIdentifiers",
            "shortItemDescription",
            "siteCount",
            "sizeShape",
            "spDrugCode",
            "sterileNonsterile",
            "storageType",
            "trademarkBrandnames",
            "unspscClass",
            "unspscCode",
            "unspscCommodity",
            "unspscFamily",
            "unspscSegment",
            "volume",
            "weight"
    };

    static {
        SORT_FIELDS = new ArrayList<>();
        SORT_FIELDS.add(new SortField("preferredProductIndicator", ESortOrder.DESC));
        SORT_FIELDS.add(new SortField("siteCount", ESortOrder.DESC));
        SORT_FIELDS.add(new SortField("equipmentCount", ESortOrder.DESC));

        NUMERIC_FIELDS = new ArrayList<>();
        NUMERIC_FIELDS.add("siteCount");
        NUMERIC_FIELDS.add("equipmentCount");
    }

    @Inject
    private AbiAggregations abiAggregations;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  abiSearchDao;
    }

    public DmlesSearchRequest buildAbiSearchRequest(SearchAbiInput searchAbiInput) {
        DmlesSearchRequest searchRequest = new DmlesSearchRequest();

        if (searchAbiInput != null) {

            searchRequest.queryString = searchAbiInput.queryString;
            searchRequest.filters = searchAbiInput.filters;
            searchRequest.searchWithinResults = searchAbiInput.searchWithinResults;
            searchRequest.numericSearchSortFields = NUMERIC_FIELDS;
            searchRequest.responseFields = Arrays.asList(RESPONSE_FIELDS);
            searchRequest.aggregations = abiAggregations.getAggregations();
            searchRequest.source = new DmlesSearchSource("abicatalog");
            if (searchAbiInput.searchFields != null && searchAbiInput.searchFields.size() > 0) {
                searchRequest.searchFields = searchAbiInput.searchFields;
            } else {
                searchRequest.searchFields = Arrays.asList(SEARCH_FIELDS);
            }
            searchRequest.sortFields = SORT_FIELDS;
            if (searchAbiInput.operator == null) {
                searchRequest.searchOperator = ESearchOperator.AND;
            } else {
                searchRequest.searchOperator = ESearchOperator.getValue(searchAbiInput.operator);
            }
            searchRequest.wholeWordsOnly = false;
            searchRequest.trailingWildcardOnly = true;
            searchRequest.escapeSpecialCharacters = false;
            searchRequest.resultSetOffset = 0;
            searchRequest.resultSetSize = 250;

        }
        return searchRequest;
    }

    public String parseBarcodeSearchString(String barcodeString) throws ApplicationException {
        try {
            String returnValue = barcodeString;
            AbiBarcodeInformation bi = BarcodeParser.parse(barcodeString);
            if (bi.hasGtin14) {
                returnValue = bi.gtin14;
            } else if (bi.hasBarcodes) {
                returnValue = bi.barcodes.get(0);
            }
            return returnValue;
        } catch (Exception ex) {
            throw new ApplicationException("An error occurred while parsing the barcodes string.", ex);
        }
    }

    public BarcodeInformation parseBarcodeString(String barcodeString) throws ApplicationException {
        try {
            return barcodeParser.parseBarcode(barcodeString);
        } catch (Exception ex) {
            throw new ApplicationException("An error occurred while parsing the barcodes string.", ex);
        }
    }

    public List<String> getCommodityTypes() {
        return abiSearchDao.getCommodityTypes();
    }

    public List<String> getProductNouns() {
        return productNounDao.getProductNounList();
    }

    public List<String> getProductNounList() {
        return productNounDao.getProductNounList();
    }

    public List<String> getProductTypes() {
        return productTypeDao.getProductTypeList();
    }

    public List<String> getProductTypeList() {
        return productTypeDao.getProductTypeList();
    }

    public List<String> getUnspscSegments() {
        return abiSearchDao.getUnspscSegments();
    }

}

