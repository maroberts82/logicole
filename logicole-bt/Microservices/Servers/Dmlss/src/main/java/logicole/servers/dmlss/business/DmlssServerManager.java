package logicole.servers.dmlss.business;

import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.dmlss.DmlssServerConnectivityResult;
import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.common.datamodels.dmlss.DmlssTransaction;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.dmlss.dao.DmlssFunctionDao;
import logicole.servers.dmlss.dao.DmlssFunctionRequestDao;
import logicole.servers.dmlss.dao.DmlssServerDao;
import logicole.servers.dmlss.dao.DmlssServerFunctionRequestDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class DmlssServerManager extends BaseManager {
    @Inject
    private DmlssServerDao dmlssServerDao;
    @Inject
    private DmlssFunctionDao dmlssFunctionDao;
    @Inject
    private DmlssFunctionRequestDao dmlssFunctionRequestDao;
    @Inject
    private DmlssServerFunctionRequestDao dmlssServerFunctionRequestDao;

    public List<DmlssServer> getDmlssServersForCriticalItemInventory() {
        return dmlssServerDao.getDmlssServerForCriticalItemInventory();
    }

    public List<DmlssServer> getAllDmlssServers() {
        return dmlssServerDao.findAll();

    }

    public DmlssServer saveDmlssServer(DmlssServer dmlssServer) {
        if (StringUtil.isEmptyOrNull(dmlssServer.dodaac)) {
            throw new ApplicationException("A dodaac is required");
        } else if (StringUtil.isEmptyOrNull(dmlssServer.getId())) {
            if (dmlssServerDao.findByDodaac(dmlssServer.dodaac) != null) {
                throw new ApplicationException("A server already exists with this dodaac");
            }
        }

        List<DmlssFunction> allDmlssServerFunctions = dmlssFunctionDao.findAll();
        for (DmlssFunction dmlssFunction : allDmlssServerFunctions) {
            if (getDmlssServerFunctionByFunctionId(dmlssServer, dmlssFunction.getId()) == null) {
                DmlssServerFunction dmlssServerFunction = new DmlssServerFunction(dmlssFunction.getRef());
                dmlssServer.dmlssServerFunctions.add(dmlssServerFunction);
            }
        }

        return dmlssServerDao.save(dmlssServer);
    }

    public boolean deleteDmlssServer(String id) {
        dmlssServerDao.deleteById(id);
        return true;
    }

    public DmlssServer getDmlssServer(String id) {
        return dmlssServerDao.findById(id);
    }

    public void recordDmlssServerCommunicationSuccess(String dmlssServerId) {
        DmlssServer dmlssServer = getDmlssServer(dmlssServerId);
        dmlssServer.lastConnectivityResult = new DmlssServerConnectivityResult(DmlssServerConnectivityResult.EStatus.Succeeded);
        dmlssServerDao.updateServerConnectityResults(dmlssServer);
    }

    public void recordDmlssServerCommunicationFailure(String dmlssServerId, String message) {
        DmlssServer dmlssServer = getDmlssServer(dmlssServerId);
        dmlssServer.lastConnectivityResult = new DmlssServerConnectivityResult(DmlssServerConnectivityResult.EStatus.Failed, message);
        dmlssServerDao.updateServerConnectityResults(dmlssServer);
    }

    public DmlssFunction getDmlssFunction(String id) {
        return dmlssFunctionDao.findById(id);
    }

    public List<DmlssFunction> getAllDmlssFunctions() {
        return dmlssFunctionDao.findAll();
    }

    public DmlssFunction.Transaction initiateDmlssFunction(String dmlssFunctionId) {
        DmlssFunction dmlssFunction = dmlssFunctionDao.findById(dmlssFunctionId);
        DmlssFunction.Transaction dmlssFunctionTransaction = new DmlssFunction.Transaction(dmlssFunction.getRef());

        dmlssFunctionTransaction.status = DmlssTransaction.EStatus.Initiated;

        dmlssFunctionRequestDao.insert(dmlssFunctionTransaction);

        dmlssFunctionDao.setLastTransaction(dmlssFunctionTransaction, true);
        return dmlssFunctionTransaction;
    }

    public DmlssFunction.Transaction recordDmlssFunctionCompletion(DmlssFunction.Transaction dmlssFunctionTransaction) {
        dmlssFunctionTransaction.completionDate = new Date();
        dmlssFunctionRequestDao.update(dmlssFunctionTransaction);
        dmlssFunctionDao.setLastTransaction(dmlssFunctionTransaction, false);
        return dmlssFunctionTransaction;
    }

    private DmlssServerFunction getDmlssServerFunctionByFunctionId(DmlssServer dmlssServer, String dmlssFunctionId) {
        return dmlssServer.dmlssServerFunctions.stream().filter(dsf -> dsf.dmlssFunctionRef.id.equals(dmlssFunctionId)).findFirst().orElse(null);
    }

    public List<DmlssServer> getDmlssServerForFunction(String id) {
        List<DmlssServer> results = new ArrayList<>();
        List<DmlssServer> all = dmlssServerDao.findAll();

        all.forEach(s -> {
            DmlssServerFunction dmlssServerFunction = getDmlssServerFunctionByFunctionId(s, id);
            if (dmlssServerFunction != null && dmlssServerFunction.serverConfiguration.isAllowed) {
                results.add(s);
            }
        });

        return results;
    }

    public DmlssServerFunction.Transaction initiateDmlssServerFunction(DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef, String dmlssServerId) {
        DmlssServer dmlssServer = dmlssServerDao.findById(dmlssServerId);

        DmlssServerFunction.Transaction transaction = new DmlssServerFunction.Transaction(dmlssFunctionTransactionRef, dmlssServer.getRef());
        transaction.status = DmlssTransaction.EStatus.Initiated;
        dmlssServerFunctionRequestDao.insert(transaction);
        updateDmlssServerFunctionLastTransaction(transaction);
        return transaction;
    }

    public DmlssServerFunction.Transaction recordDmlssServerFunctionCompletion(DmlssServerFunction.Transaction dmlssServerFunctionTransaction) {
        dmlssServerFunctionTransaction.completionDate = new Date();
        dmlssServerFunctionRequestDao.update(dmlssServerFunctionTransaction);
        updateDmlssServerFunctionLastTransaction(dmlssServerFunctionTransaction);
        return dmlssServerFunctionTransaction;
    }

    public void setServerFunctionRequest(DmlssServer dmlssServer, DmlssServerFunction.Transaction.Ref dmlssServerFunctionTransaction) {
        DmlssServerFunction dmlssServerFunction = dmlssServer.dmlssServerFunctions.stream()
                                                                                  .filter(dsf -> dsf.dmlssFunctionRef.id.equals(dmlssServerFunctionTransaction.dmlssFunctionTransactionRef.dmlssFunctionRef.id))
                                                                                  .findFirst().orElse(null);
        if (dmlssServerFunction == null) return;

        dmlssServerFunction.lastTransaction = dmlssServerFunctionTransaction;
        if (dmlssServerFunctionTransaction.status == DmlssTransaction.EStatus.Succeeded) {
            dmlssServerFunction.lastSuccessfullTransaction = dmlssServerFunctionTransaction;
            dmlssServerFunction.serverConfiguration.startingPullDate = dmlssServerFunctionTransaction.requestDate;
        }
    }


    private void updateDmlssServerFunctionLastTransaction(DmlssServerFunction.Transaction dmlssServerFunctionTransaction) {
        DmlssServer dmlssServer = dmlssServerDao.findById(dmlssServerFunctionTransaction.dmlssServerRef.id);
        setServerFunctionRequest(dmlssServer, dmlssServerFunctionTransaction.getRef());
        dmlssServerDao.updateDmlssServerFunctions(dmlssServer);
    }

    public DmlssServerFunction.Configuration setAllowDmlssServerFunction(String dmlssServerId, String dmlssFunctionId, Boolean isAllowed) {
        DmlssServer dmlssServer = dmlssServerDao.findById(dmlssServerId);

        DmlssServerFunction dmlssServerFunction = getDmlssServerFunctionByFunctionId(dmlssServer, dmlssFunctionId);
        dmlssServerFunction.serverConfiguration.isAllowed = isAllowed;
        dmlssServerDao.updateDmlssServerFunctions(dmlssServer);

        return dmlssServerFunction.serverConfiguration;
    }

    public List<DmlssServer> setAllowAllDmlssServerFunction(String dmlssFunctionId, Boolean isAllowed) {
        getAllDmlssServers().stream()
                            .map(d -> setAllowDmlssServerFunction(d.getId(), dmlssFunctionId, isAllowed))
                            .collect(Collectors.toList());
        return getAllDmlssServers();
    }

    public InitializationRoutineResult createDmlssFunctions(List<DmlssFunction> dmlssFunctions) {
        List<DmlssServer> dmlssServers = dmlssServerDao.findAll();

        dmlssFunctions.forEach(f -> {
            String dmlssFunctionId = f.getId();
            if (dmlssFunctionDao.findById(dmlssFunctionId) == null) {
                dmlssFunctionDao.insert(f, false);
            }

            DmlssFunction.Ref dmlssFunctionRef = f.getRef();

            dmlssServers.forEach(s -> {
                DmlssServerFunction dmlssServerFunction = getDmlssServerFunctionByFunctionId(s, dmlssFunctionRef.id);
                if (dmlssServerFunction == null) {
                    dmlssServerFunction = new DmlssServerFunction();
                    dmlssServerFunction.dmlssFunctionRef = dmlssFunctionRef;
                    s.dmlssServerFunctions.add(dmlssServerFunction);
                    dmlssServerDao.updateDmlssServerFunctions(s);
                }
            });
        });

        return new InitializationRoutineResult(InitializationRoutineResult.EStatus.Completed);
    }

    public DmlssServerFunction.Configuration saveDmlssServerFunctionConfiguration(String dmlssServerId, DmlssServerFunction dmlssServerFunction) {
        DmlssServer dmlssServer = dmlssServerDao.findById(dmlssServerId);

        DmlssServerFunction existingDmlssServerFunction = getDmlssServerFunctionByFunctionId(dmlssServer, dmlssServerFunction.dmlssFunctionRef.id);
        existingDmlssServerFunction.serverConfiguration = dmlssServerFunction.serverConfiguration;
        dmlssServerDao.updateDmlssServerFunctions(dmlssServer);

        return existingDmlssServerFunction.serverConfiguration;
    }

    public void ensureDmlssFunctionExists(String functionId, String name) {
        DmlssFunction dmlssFunction = dmlssFunctionDao.findById(functionId);
        if (dmlssFunction == null){
            dmlssFunction = new DmlssFunction();
            dmlssFunction.setId(functionId);
            dmlssFunction.name = name;
            dmlssFunction = dmlssFunctionDao.insert(dmlssFunction, false);
        }

        DmlssFunction.Ref dmlssFunctionRef = dmlssFunction.getRef();

        List<DmlssServer> dmlssServers = dmlssServerDao.findAll();
        for(DmlssServer dmlssServer : dmlssServers){
            boolean functionExists = dmlssServer.dmlssServerFunctions.stream().filter(s -> s.dmlssFunctionRef.id.equals(functionId)).findFirst().isPresent();
            if (functionExists == false){
                DmlssServerFunction dmlssServerFunction = new DmlssServerFunction(dmlssFunctionRef);
                dmlssServerFunction.serverConfiguration = DmlssServerFunction.Configuration.createDefault();
                dmlssServer.dmlssServerFunctions.add(dmlssServerFunction);
                dmlssServer = dmlssServerDao.update(dmlssServer);
            }
        }


    }
}
