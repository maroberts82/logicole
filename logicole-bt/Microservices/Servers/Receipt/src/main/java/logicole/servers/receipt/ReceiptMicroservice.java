package logicole.servers.receipt;


import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.receipt.Receipt;
import logicole.common.servers.servers.Microservice;
import logicole.apis.receipt.IReceiptMicroserviceApi;
import logicole.servers.receipt.business.ReceiptManager;
import logicole.common.datamodels.MonetaryValue;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;


@ApplicationScoped
public class ReceiptMicroservice extends Microservice implements IReceiptMicroserviceApi {

    @Inject
    private ReceiptManager receiptManager;

    public ReceiptMicroservice() {
        super("Receipt");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = receiptManager;
    }

    @Override
    public Receipt addReceipt(Receipt receipt) {
        return receiptManager.addReceipt(receipt);
    }

    @Override
    public List<Receipt> addReceipts(List<Receipt> receipts) {
        return receiptManager.addReceipts(receipts);
    }

    @Override
    public List<Receipt> getReceiptsByBuyerId(String id) {
        return receiptManager.getReceiptsByBuyerId(id);
    }

    @Override
    public List<Receipt> getReceiptsBySellerId(String id) {
        return receiptManager.getReceiptsBySellerId(id);
    }

    @Override
    public List<Receipt> getReceiptsByPartialEnterpriseProductIdentifier(String partialProductIdentifier) {
        return receiptManager.getReceiptsByPartialEnterpriseProductIdentifier(partialProductIdentifier);
    }

    @Override
    public Receipt addReceiptByDueInId(String dueInId, Integer quantity, MonetaryValue price) {
        return receiptManager.addReceiptByDueInId(dueInId, quantity, price);
    }

    @Override
    public Receipt getReceiptByDueInId(String id) {
        return receiptManager.getReceiptByDueInId(id);
    }

    //    @Override
    //    public PutAway createPutAway(PutAway putAway) {
    //        return putAwayManager.createPutAway(putAway);
    //    }

    @Override
    public Receipt addReceiptEvent(Receipt receipt, String action) {
        return receiptManager.addReceiptEvent(receipt, action);
    }

}
