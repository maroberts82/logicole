package logicole.servers.dmlss;

import logicole.apis.dmlss.IDmlssMicroserviceApi;
import logicole.common.datamodels.dmlss.*;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.dmlss.business.DmlssInventoryManager;
import logicole.servers.dmlss.business.DmlssServerManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class DmlssMicroservice  extends Microservice implements IDmlssMicroserviceApi {

    @Inject
    DmlssInventoryManager dmlssInventoryManager;

    @Inject
    private DmlssServerManager dmlssServerManager;
 
    public DmlssMicroservice(){
        super("Dmlss");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = dmlssInventoryManager;
    }

    //endregion

    //region Dmlss Function Operation
    @Override
    public DmlssFunction getDmlssFunction(String id) {
        return dmlssServerManager.getDmlssFunction(id);
    }

    @Override
    public List<DmlssFunction> getAllDmlssFunctions() {
        return dmlssServerManager.getAllDmlssFunctions();
    }

    @Override
    public DmlssFunction.Transaction initiateDmlssFunction(String dmlssFunctionId) {
        return dmlssServerManager.initiateDmlssFunction(dmlssFunctionId);
    }

    @Override
    public DmlssFunction.Transaction recordDmlssFunctionCompletion(DmlssFunction.Transaction dmlssFunctionTransaction) {
        return dmlssServerManager.recordDmlssFunctionCompletion(dmlssFunctionTransaction);
    }

    //endregion


    //region Dmlss Server Function Configuration

    @Override
    public DmlssServerFunction.Configuration setAllowDmlssServerFunction(String dmlssServerId, String dmlssFunctionId, Boolean isAllowed) {
        return dmlssServerManager.setAllowDmlssServerFunction(dmlssServerId, dmlssFunctionId, isAllowed);
    }

    @Override
    public List<DmlssServer> setAllowAllDmlssServerFunction(String dmlssFunctionId, Boolean isAllowed) {
        return dmlssServerManager.setAllowAllDmlssServerFunction(dmlssFunctionId, isAllowed);
    }

    @Override
    public DmlssServerFunction.Configuration saveDmlssServerFunctionConfiguration(String dmlssServerId, DmlssServerFunction dmlssServerFunction) {
        return dmlssServerManager.saveDmlssServerFunctionConfiguration(dmlssServerId, dmlssServerFunction);
    }

    //endregion


 
    @Override
    public List<DmlssServer> getDmlssServersForCriticalItemInventory() {
        return dmlssServerManager.getDmlssServersForCriticalItemInventory();
    }

    @Override
    public void clearCriticalItemInventoryRecords(String dmlssServerId) {
        DmlssServer dmlssServer = dmlssServerManager.getDmlssServer(dmlssServerId);
        dmlssInventoryManager.clearDmlssInventoryRecordsByDodaac(dmlssServer.dodaac);
    }

    @Override
    public List<DmlssInventoryRecord> getDmlssInventoryRecords() {
        return dmlssInventoryManager.getDmlssInventoryRecords();
    }

    @Override
    public void updateDmlssInventoryRecords(String dodaac, List<DmlssInventoryRecord> dmlssInventoryRecords) {
        dmlssInventoryManager.updateDmlssInventoryRecords(dodaac, dmlssInventoryRecords);
    }







    @Override
    public List<DmlssServer> getAllDmlssServers() {
        return dmlssServerManager.getAllDmlssServers();
    }

    @Override
    public DmlssServer saveDmlssServer(DmlssServer dmlssServer) {
        return dmlssServerManager.saveDmlssServer(dmlssServer);
    }

    @Override
    public boolean deleteDmlssServer(String id) {
        return dmlssServerManager.deleteDmlssServer(id);
    }

    @Override
    public DmlssServer getDmlssServer(String id) {
        return dmlssServerManager.getDmlssServer(id);
    }

    @Override
    public void recordDmlssServerCommunicationSuccess(String dmlssServerId) {
        dmlssServerManager.recordDmlssServerCommunicationSuccess(dmlssServerId);
    }

    @Override
    public void recordDmlssServerCommunicationFailure(String dmlssServerId, String message) {
        dmlssServerManager.recordDmlssServerCommunicationFailure(dmlssServerId, message);
    }

    @Override
    public List<DmlssServer> getDmlssServersForFunction(String id) {
        return dmlssServerManager.getDmlssServerForFunction(id);
    }

    @Override
    public DmlssServerFunction.Transaction initiateDmlssServerFunction(DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef, String dmlssServerId) {
        return dmlssServerManager.initiateDmlssServerFunction(dmlssFunctionTransactionRef, dmlssServerId);
    }

    @Override
    public DmlssServerFunction.Transaction recordDmlssServerFunctionCompletion(DmlssServerFunction.Transaction dmlssServerFunctionTransaction) {
        return dmlssServerManager.recordDmlssServerFunctionCompletion(dmlssServerFunctionTransaction);
    }

    @Override
    public InitializationRoutineResult createDmlssFunctions(List<DmlssFunction> dmlssFunctions) {
        return dmlssServerManager.createDmlssFunctions(dmlssFunctions);
    }

    @Override
    public void ensureDmlssFunctionExists(String functionId, String name) {
        dmlssServerManager.ensureDmlssFunctionExists(functionId, name);
    }
}
