package logicole.servers.dmlss;

import logicole.apis.dmlss.ILegacyDmlssHistoryMicroserviceApi;
import logicole.common.datamodels.dmlss.LegacyDmlssHistory;
import logicole.common.datamodels.dmlss.transactionhistory.EquipmentArchiveTransactions;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.datamodels.dmlss.transactionhistory.TransactionHistorySearchInput;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.servers.servers.Microservice;
import logicole.servers.dmlss.business.EquipmentArchiveTransactionsManager;
import logicole.servers.dmlss.business.LegacyDmlssHistoryManager;
import logicole.servers.dmlss.business.LegacyMaterialManagementHistoryManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class LegacyDmlssHistoryMicroservice extends Microservice implements ILegacyDmlssHistoryMicroserviceApi {
    @Inject
    private EquipmentArchiveTransactionsManager equipmentArchiveTransactionsManager;
    @Inject
    private LegacyDmlssHistoryManager legacyDmlssHistoryManager;
    @Inject
    private LegacyMaterialManagementHistoryManager legacyMaterialManagementHistoryManager;

    public LegacyDmlssHistoryMicroservice() {
        super("LegacyDmlssHistory");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = legacyDmlssHistoryManager;
    }

    @Override
    public LegacyDmlssHistory findById(String id) {
        return legacyDmlssHistoryManager.findById(id);
    }

    @Override
    public SearchResult<LegacyDmlssHistory> getSearchResults(SearchInput searchInput) {
        return legacyDmlssHistoryManager.getSearchResults(searchInput);
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return legacyDmlssHistoryManager.getSearchEngine();
    }

    @Override
    public SearchResult<EquipmentArchiveTransactions> getEquipmentArchiveTransactionsSearchResults(SearchInput searchInput) {
        return equipmentArchiveTransactionsManager.getSearchResults(searchInput);
    }

    @Override
    public DmlesSearchRequest buildEquipmentArchiveTransactionsESSearchRequest(TransactionHistorySearchInput searchInput, boolean projectAll) {
        return equipmentArchiveTransactionsManager.buildEquipmentArchiveTransactionsESSearchRequest(searchInput, projectAll);
    }

    @Override
    public LegacyTransactionCode findTransactionCodeByCode(String transactionCode) {
        return legacyMaterialManagementHistoryManager.findTransactionCodeByCode(transactionCode);
    }

    @Override
    public List<LegacyTransactionCode> getTransactionCodes() {
        return legacyMaterialManagementHistoryManager.getTransactionCodes();
    }

    @Override
    public DmlesSearchRequest buildFindEquipmentArchiveTransactionBySerial(String transactionSerial, String dodaac, String documentNumber) {
        return equipmentArchiveTransactionsManager.buildFindEquipmentArchiveTransactionBySerial(transactionSerial, dodaac, documentNumber);
    }

    @Override
    public DmlesSearchRequest buildMaterielManagementArchiveTransactionsESSearchRequest(
            TransactionHistorySearchInput searchInput,
            boolean projectAll) {
        return legacyMaterialManagementHistoryManager.buildMaterielManagementArchiveTransactionsESSearchRequest(searchInput, projectAll);
    }

    @Override
    public DmlesSearchRequest buildMaterielManagementArchiveTransactionESSearchRequestForIdSearch(String id) {
        return legacyMaterialManagementHistoryManager.buildMaterielManagementArchiveTransactionESSearchRequestForIdSearch(id);
    }
}
