package logicole.gateway.services.dmlss;

import logicole.apis.dmlss.IDmlssMicroserviceApi;
import logicole.common.datamodels.dmlss.*;
import logicole.common.datamodels.product.SiteCatalogRecordRef;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.system.InitializationRoutineRef;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.exception.CommunicationException;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.communications.DmlssCommunicationsService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.DataloadService;
import logicole.gateway.services.search.SearchService;
import org.bson.types.ObjectId;

import javax.annotation.Resource;
import javax.enterprise.concurrent.ManagedExecutorService;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.IOException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Named("DmlssService")
@ApplicationScoped
public class DmlssService extends BaseGatewayService<IDmlssMicroserviceApi> {

    @Inject
    private ListUtil listUtil;
    @Inject
    private CdiUtil cdiUtil;
    @Inject
    private DmlssCommunicationsService dmlssCommunicationsService;
    @Inject
    private SearchService searchService;

    @Resource
    private ManagedExecutorService managedExecutorService;

    public DmlssService() {
        super("Dmlss");
    }

    //region Dmlss Function Configuration
    public void executeDmlssFunction(RecurringFunction recurringFunction) {
        DmlssFunctionProcessor dmlssFunctionProcessor = cdiUtil.getNamedClass(recurringFunction.name, DmlssFunctionProcessor.class);
        dmlssFunctionProcessor.execute(recurringFunction);
    }

    Date getLastTransactionCompleted(List<DmlssServerFunction.Transaction.Ref> dmlssServerTransactions) {
        Date returnValue = null;

        for (int i = dmlssServerTransactions.size() - 1; i >= 0; i--) {
            if (dmlssServerTransactions.get(i).completionDate != null) {
                returnValue = dmlssServerTransactions.get(i).completionDate;
            }
        }
        return returnValue;
    }
    //endregion

    //region Dmlss Function Operation
    DmlssFunction.Transaction initiateDmlssFunction(String dmlssFunctionId) {
        return microservice.initiateDmlssFunction(dmlssFunctionId);
    }

    DmlssFunction.Transaction recordDmlssFunctionCompletion(DmlssFunction.Transaction dmlssFunctionTransaction) {
        return microservice.recordDmlssFunctionCompletion(dmlssFunctionTransaction);
    }

    //endregion

    //region Dmlss Server Function Configuration
    public DmlssServerFunction.Configuration setAllowDmlssServerFunction(String dmlssServerId, EDmlssFunctionDefinition dmlssFunction, Boolean isAllowed) {
        return microservice.setAllowDmlssServerFunction(dmlssServerId, dmlssFunction.id, isAllowed);
    }

    public List<DmlssServer> setAllowAllDmlssServerFunction(EDmlssFunctionDefinition dmlssFunction, Boolean isAllowed) {
        return microservice.setAllowAllDmlssServerFunction(dmlssFunction.id, isAllowed);
    }

    public DmlssServerFunction.Configuration saveDmlssServerFunctionConfiguration(String dmlssServerId, DmlssServerFunction dmlssServerFunction) {
        return microservice.saveDmlssServerFunctionConfiguration(dmlssServerId, dmlssServerFunction);
    }
    //endregion

    //region Dmlss Server Function Operation
    public DmlssServerFunction getDmlssServerFunction(String dmlssServerId, String dmlssFunctionId) {
        DmlssServer dmlssServer = microservice.getDmlssServer(dmlssServerId);
        DmlssServerFunction dmlssServerFunction = dmlssServer.dmlssServerFunctions.stream()
                                                                                  .filter(dsf -> dsf.dmlssFunctionRef.id.equals(dmlssFunctionId))
                                                                                  .findFirst()
                                                                                  .orElse(null);
        return dmlssServerFunction;
    }

    DmlssServerFunction.Transaction initiateDmlssServerFunction(DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef, String dmlssServerId) {
        return microservice.initiateDmlssServerFunction(dmlssFunctionTransactionRef, dmlssServerId);
    }

    List<DmlssServer> getDmlssServersForFunction(String functionId) {
        return microservice.getDmlssServersForFunction(functionId);
    }

    DmlssServerFunction.Transaction recordDmlssServerFunctionCompletion(DmlssServerFunction.Transaction dmlssServerFunctionTransaction) {
        return microservice.recordDmlssServerFunctionCompletion(dmlssServerFunctionTransaction);
    }

    //endregion

    //region Critical Item Inventory Specifics
    public void clearCriticalItemInventoryRecords(String dmlssServerId) {
        microservice.clearCriticalItemInventoryRecords(dmlssServerId);
    }

    CriticalItemInventoryPullServerRequest getCriticalInventoryItemsFromDmlss(CriticalItemInventoryPullServerRequest criticalItemInventoryPullServerRequest) {
        try {
            Map<Integer, SiteCatalogRecordRef> recordMap = criticalItemInventoryPullServerRequest.siteCatalogRecords
                    .stream()
                    .filter(listUtil.distinctByKey((scr) -> scr.itemSerial))
                    .collect(Collectors.toMap(r -> r.itemSerial, Function.identity()));


            Map.Entry<DmlssServerRef, Set<Integer>> dodaacSerialMapEntry = new AbstractMap.SimpleEntry<>(criticalItemInventoryPullServerRequest.serverTransaction.dmlssServerRef, recordMap.keySet());
            int timeoutInSeconds = criticalItemInventoryPullServerRequest.dmlssFunctionRequest.recurringFunction.configuration.timeout;
            criticalItemInventoryPullServerRequest.dmlssInventoryRecords = dmlssCommunicationsService.getDmlssInventoryRecords(dodaacSerialMapEntry, timeoutInSeconds / 60);

            criticalItemInventoryPullServerRequest.dmlssInventoryRecords.stream()
                                                                        .forEach(r -> {
                                                                            SiteCatalogRecordRef siteCatalogRecordRef = recordMap.get(r.itemSerial);
                                                                            r.siteCatalogRecordRef = siteCatalogRecordRef;
                                                                            r.packQuantity = r.packQuantity == null ? 1 : r.packQuantity;
                                                                            r.dueInQty = r.dueInQty == null ? 0 : r.dueInQty * r.packQuantity;
                                                                            r.dueOutQty = r.dueOutQty == null ? 0 : r.dueOutQty * r.packQuantity;
                                                                            r.fdaQty = r.fdaQty == null ? 0 : r.fdaQty * r.packQuantity;
                                                                            r.operationalLevel = r.operationalLevel == null ? 0 : r.operationalLevel * r.packQuantity;
                                                                            r.reparableQty = r.reparableQty == null ? 0 : r.reparableQty * r.packQuantity;
                                                                            r.serviceableQty = r.serviceableQty == null ? 0 : r.serviceableQty * r.packQuantity;
                                                                            r.specialProjectsDueInQty = r.specialProjectsDueInQty == null ? 0 : r.specialProjectsDueInQty * r.packQuantity;
                                                                            r.specialProjectsOnHandQty = r.specialProjectsOnHandQty == null ? 0 : r.specialProjectsOnHandQty * r.packQuantity;
                                                                            r.suspendedQty = r.suspendedQty == null ? 0 : r.suspendedQty * r.packQuantity;
                                                                            r.unserviceableQty = r.unserviceableQty == null ? 0 : r.unserviceableQty * r.packQuantity;
                                                                            r.useQuantity = r.useQuantity == null ? 0 : r.useQuantity * r.packQuantity;
                                                                        });

            recordCommunicationSuccess(criticalItemInventoryPullServerRequest.serverTransaction.dmlssServerRef.id);
        } catch (CommunicationException communicationException) {
            recordCommunicationFailure(criticalItemInventoryPullServerRequest.serverTransaction.dmlssServerRef.id, communicationException.getMessage());
            throw communicationException;
        }
        return criticalItemInventoryPullServerRequest;
    }

    CriticalItemInventoryPullServerRequest updateCriticalItemInventoryRecords(CriticalItemInventoryPullServerRequest criticalItemInventoryPullServerRequest) {
        logger.info("CIP - start - saving records to database for {}", criticalItemInventoryPullServerRequest.serverTransaction.dmlssServerRef.dodaac);
        microservice.updateDmlssInventoryRecords(criticalItemInventoryPullServerRequest.dmlssServerRef.dodaac, criticalItemInventoryPullServerRequest.dmlssInventoryRecords);
        logger.info("CIP - done - saving records to database for {}", criticalItemInventoryPullServerRequest.serverTransaction.dmlssServerRef.dodaac);
        return criticalItemInventoryPullServerRequest;
    }



    //endregion

    //region Communication Processing

    private void recordCommunicationSuccess(String dmlssServerId) {
        microservice.recordDmlssServerCommunicationSuccess(dmlssServerId);
    }

    private void recordCommunicationFailure(String dmlssServerId, String errorMessage) {
        microservice.recordDmlssServerCommunicationFailure(dmlssServerId, errorMessage);
    }

    private CompletableFuture<Void> checkDmlssServerConnectivity(DmlssServerRef dmlssServerRef) {
        return CompletableFuture
                .runAsync(() -> testDmlssServerConnectivity(dmlssServerRef), managedExecutorService)
                .whenCompleteAsync(this::logConnectivityStatusComplete, managedExecutorService);
    }

    private void testDmlssServerConnectivity(DmlssServerRef dmlssServerRef) {
        DmlssServerConnectivityResult dmlssServerConnectivityResult = dmlssCommunicationsService.testDmlssServerConnectivity(dmlssServerRef);
        if (dmlssServerConnectivityResult.status == DmlssServerConnectivityResult.EStatus.Succeeded) {
            recordCommunicationSuccess(dmlssServerRef.id);
        } else {
            recordCommunicationFailure(dmlssServerRef.id, dmlssServerConnectivityResult.errorMessage);
        }
    }

    private void logConnectivityStatusComplete(Void aVoid, Throwable throwable) {
        if (throwable != null) {
            logger.error("DSC - Connectivity Test Completed with an Error. {}", throwable.getMessage());
        } else {
            logger.info("DSC - Connectivity Test complete.");
        }
    }

    //endregion

    //region Dmlss Server Operations
    public List<DmlssServer> getAllDmlssServers() {
        return microservice.getAllDmlssServers();
    }

    public DmlssServer saveDmlssServer(DmlssServer dmlssServer) {
        return microservice.saveDmlssServer(dmlssServer);
    }

    public boolean deleteDmlssServer(String id) {
        return microservice.deleteDmlssServer(id);
    }

    public void checkDmlssServerConnectivity(String id) {
        DmlssServer dmlssServer = microservice.getDmlssServer(id);
        checkDmlssServerConnectivity(dmlssServer.getRef());
    }

    public void checkAllDmlssServersConnectivity() {
        List<DmlssServer> allDmlssServers = microservice.getAllDmlssServers();
        List<CompletableFuture<Void>> allFutures = new ArrayList<>();

        for (DmlssServer dmlssServer : allDmlssServers) {
            allFutures.add(checkDmlssServerConnectivity(dmlssServer.getRef()));
        }

        CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[allFutures.size()])).whenComplete((v, t) -> logger.info("DSC  - ALL of the connectivity checks are complete"));
    }

    //endregion

    public InitializationRoutineResult createDmlssFunctions(InitializationRoutineRef initializationRoutineRef) {
        List<DmlssFunction> dmlssFunctions = Arrays.stream(EDmlssFunctionDefinition.values()).map(v -> {
            DmlssFunction dmlssFunction = new DmlssFunction();
            dmlssFunction.name = v.displayText;
            if (StringUtil.isEmptyOrNull(v.id)) {
                dmlssFunction._id = new ObjectId();
            } else {
                dmlssFunction._id = new ObjectId(v.id);
            }
            return dmlssFunction;
        }).collect(Collectors.toList());

        return microservice.createDmlssFunctions(dmlssFunctions);
    }

    public void ensureDmlssFunctionExists(String functionId, String name) {
        microservice.ensureDmlssFunctionExists(functionId, name);
    }
}
