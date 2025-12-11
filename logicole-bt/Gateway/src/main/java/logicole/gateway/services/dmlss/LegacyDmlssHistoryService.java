package logicole.gateway.services.dmlss;

import logicole.apis.dmlss.ILegacyDmlssHistoryMicroserviceApi;
import logicole.common.datamodels.dmlss.LegacyDmlssHistory;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyMaterialManagementHistory;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.datamodels.dmlss.transactionhistory.TransactionHistorySearchInput;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.ArchiveOrganization;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.search.SearchService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class LegacyDmlssHistoryService extends BaseGatewayService<ILegacyDmlssHistoryMicroserviceApi> {

    public LegacyDmlssHistoryService() {
        super("LegacyDmlssHistory");
    }

    @Inject
    private OrganizationService organizationService;
    @Inject
    private SearchService searchService;
    @Inject
    private JSONUtil jsonUtil;

    private static final String SEARCH_LENGTH_ERROR_MESSAGE = "Search criteria must be at least 3 characters";
    private static final String ELASTIC_NOT_SUPPORTED_MESSAGE = "Elastic Search is not supported at this time.";

    public String findArchiveECNsByTransactionSerial(String transactionSerial, String dodaac, String documentNumber) {
        DmlesSearchRequest dmlesSearchRequest = microservice.buildFindEquipmentArchiveTransactionBySerial(transactionSerial, dodaac, documentNumber);
        String searchResults = "";
        try {
            DmlesSearchResponse searchResponse = searchService.getSearchResponse(dmlesSearchRequest);
            searchResults = jsonUtil.serialize(searchResponse.hits.fields);
        } catch (IOException e) {
            throw new ApplicationException("Error retrieving Legacy Equipment transaction details");
        }

        return searchResults;
    }

    public LegacyDmlssHistory findById(String id) {
        return microservice.findById(id);
    }

    public SearchResult<LegacyDmlssHistory> getSearchResults(SearchInput searchInput) {
        if (StringUtil.isEmptyOrNull(searchInput.searchText) || searchInput.searchText.trim().length() < 3) {
            throw new ApplicationException(SEARCH_LENGTH_ERROR_MESSAGE);
        }

        ESearchEngine searchEngine = microservice.getSearchEngine();
        if (searchEngine.equals(ESearchEngine.ELASTIC)) {
            throw new ApplicationException(ELASTIC_NOT_SUPPORTED_MESSAGE);
        }

        return microservice.getSearchResults(searchInput);
    }

    public String getEquipmentArchiveTransactionsSearchResults(TransactionHistorySearchInput searchInput) {
        if (StringUtil.isEmptyOrNull(searchInput.queryString) || searchInput.queryString.trim().length() < 3) {
            throw new ApplicationException("Search criteria must be at least 3 characters");
        }

        DmlesSearchRequest dmlesSearchRequest = microservice.buildEquipmentArchiveTransactionsESSearchRequest(searchInput, false);
        String searchResponse = "";
        try {
            searchResponse = searchService.getSearchResults(dmlesSearchRequest);
        } catch (IOException e) {
            throw new ApplicationException("Error searching Legacy Equipment transactions");
        }

        return searchResponse;
    }

    public LegacyTransactionCode findTransactionCodeByCode(String transactionCode) {
        return microservice.findTransactionCodeByCode(transactionCode);
    }

    public List<LegacyTransactionCode> getTransactionCodes() {
        return microservice.getTransactionCodes();
    }

    public ArchiveOrganization getArchiveOrganizationByIdentifier(@NotNull String identifier) {
        return organizationService.getArchiveOrganizationByIdentifier(identifier);
    }

    public String getMaterielManagementArchiveTransactionsSearchResults(TransactionHistorySearchInput searchInput) {
        if (StringUtil.isEmptyOrNull(searchInput.queryString) || searchInput.queryString.trim().length() < 3) {
            throw new ApplicationException(SEARCH_LENGTH_ERROR_MESSAGE);
        }

        DmlesSearchRequest dmlesSearchRequest =
                microservice.buildMaterielManagementArchiveTransactionsESSearchRequest(searchInput, false);

        String searchResponse = "";

        try {
            searchResponse = searchService.getSearchResults(dmlesSearchRequest);
        } catch (IOException e) {
            logger.error(e.getMessage());
        }

        return searchResponse;
    }

    public LegacyMaterialManagementHistory getMaterielManagementArchiveTransactionDetailResultById(String id) {
        DmlesSearchRequest dmlesSearchRequest = microservice.buildMaterielManagementArchiveTransactionESSearchRequestForIdSearch(id);
        DmlesSearchResponse searchResponse;
        List<LegacyMaterialManagementHistory> legacyMMHistories = new ArrayList<>();
        LegacyMaterialManagementHistory idHistory = new LegacyMaterialManagementHistory();
        try {
            searchResponse = searchService.getSearchResponse(dmlesSearchRequest);
            String resultsString = jsonUtil.serialize(searchResponse.hits.fields);
            legacyMMHistories = jsonUtil.deserializeList(resultsString, LegacyMaterialManagementHistory[].class);

            if (!legacyMMHistories.isEmpty()) {
                idHistory = legacyMMHistories.get(0);
            }
        } catch (IOException e) {
            logger.error(e.getMessage());
        }

        return idHistory;
    }
}
