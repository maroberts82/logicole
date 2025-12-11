package logicole.gateway.services.dmlss;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.product.SiteCatalogRecordRef;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.abi.AbiStagingService;
import logicole.gateway.services.product.ProductService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Named("Critical Item Inventory Pull")
public class CriticalItemInventoryPullProcessor extends DmlssFunctionProcessor {

    @Inject
    AbiStagingService abiStagingService;

    @Inject
    ProductService productService;

    @Inject
    CriticalItemInventoryPullServerProcessor criticalItemInventoryPullServerProcessor;

    @Override
    public DmlssFunctionRequest createRequest(RecurringFunction recurringFunction) {
        return new CriticalItemInventoryPullRequest(recurringFunction);
    }

    @Override
    public DmlssFunctionRequest executeSpecificFunctionality(DmlssFunctionRequest dmlssFunctionRequest) {
       CriticalItemInventoryPullRequest ciipRequest = (CriticalItemInventoryPullRequest) dmlssFunctionRequest;

        List<DmlssServer> dmlssServers = dmlssService.getDmlssServersForFunction(ciipRequest.dmlssFunctionDefinition.id);

        List<ABiCatalogRecordRef> abiCriticalItems = abiStagingService.getAbiStagingCatalogRecordRefListforCriticalItems();
        List<SiteCatalogRecordRef> siteCatalogRecordRefs = productService.getSiteCatalogRecordRefsforAbiCatalogRecords(abiCriticalItems);

        List<CriticalItemInventoryPullServerRequest> serverRequests = dmlssServers.stream()
                                                                                  .map(ds -> new CriticalItemInventoryPullServerRequest(ds.getRef(),
                                                                                                  ciipRequest,
                                                                                                  siteCatalogRecordRefs.stream()
                                                                                                                       .filter(s -> StringUtil.safeEquals(s.siteDodaac, ds.dodaac))
                                                                                                                       .collect(Collectors.toList())
                                                                                          )
                                                                                  )
                                                                                  .collect(Collectors.toList());


        criticalItemInventoryPullServerProcessor.executeServerRequests(serverRequests);

        return dmlssFunctionRequest;
    }

}
