package logicole.servers.communications.business;

import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SapTranslationManager extends BaseManager {
    @Inject
    private CommunicationsTranslationManager communicationsTranslationManager;

    public synchronized PurchaseOrderSubmitRequest translateSapOrderObject(PurchaseOrderSubmitRequest orderSubmitRequest) {
        return communicationsTranslationManager.translateCommonPurchaseOrder(orderSubmitRequest);
    }
}
