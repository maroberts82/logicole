package logicole.servers.receipt.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.receipt.ManifestDetail;
import logicole.common.datamodels.receipt.Receipt;
import logicole.common.datamodels.receipt.ReceiptBusinessEvent;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.receipt.dao.ReceiptDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ReceiptManager extends BaseManager {

    @Inject
    private ReceiptDao receiptDao;

    @Inject
    private DueInManager dueInManager;

    @Inject
    private BusinessEventProcessor businessEventProcessor;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = receiptDao;
    }

    @Override
    protected void addInitializationRoutines() {
        this.setDatabaseProperties("receipt");
    }

    public Receipt addReceipt(Receipt receipt) {
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Receipt;
            businessEvent.businessEventType = EBusinessEventType.RECEIPT;
            receipt.userRef = requestData.getCurrentUserRef();
            receipt.createdDate = new Date();
            int sum = 0;
            for (ManifestDetail item : receipt.manifestItems) {
                sum += item.quantity;
            }
            sum += receipt.cancelledQuantity;
            MonetaryValue originalPriceForDueIn = receipt.dueIn.price;
            dueInManager.changeDueInQuantity(receipt.dueIn.getId(), sum * -1);
            if (!receipt.price.equals(originalPriceForDueIn)) {
               receipt.dueIn = dueInManager.updateDueInPrice(receipt.dueIn.getId(), receipt.price);
            }

            String action = "";
            if (sum == receipt.cancelledQuantity) {
                    action = "Duein quantity cancelled";
            } else if (receipt.cancelledQuantity == 0) {
                    action = "Full Duein quantity received";
            } else {
                    action = "Partial Duein quantity received";
            }
            Receipt eventReceipt = updateBusinessEvent(receipt, businessEvent, action);
            return receiptDao.insert(eventReceipt);
        });
    }

    public List<Receipt> addReceipts(List<Receipt> receipts) {
        List<Receipt> receiptsResponse = new ArrayList<>();
        for (Receipt receipt : receipts) {
            Receipt receiptResponse = addReceipt(receipt);
            receiptsResponse.add(receiptResponse);
        }
        return receiptsResponse;
    }

    public List<Receipt> getReceiptsByBuyerId(String id) {
        return receiptDao.getDueInsByBuyerId(id);
    }

    public List<Receipt> getReceiptsBySellerId(String id) {
        return receiptDao.getDueInsBySellerId(id);
    }

    public List<Receipt> getReceiptsByPartialEnterpriseProductIdentifier(String partialProductIdentifier) {
        return receiptDao.getDueInsByPartialEnterpriseProductIdentifier(partialProductIdentifier);
    }


    public Receipt addReceiptByDueInId(String dueInId, Integer quantity, MonetaryValue price) {
        Receipt receipt = new Receipt();
        receipt.price = price;
        receipt.dueIn = dueInManager.getDueInById(dueInId);
        receipt.manifestItems = new ArrayList<>();
        ManifestDetail item = new ManifestDetail();
        item.quantity = quantity;
        receipt.manifestItems.add(item);
        return addReceipt(receipt);
    }

    public Receipt addReceiptEvent(Receipt receipt, String action) {
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Receipt;
            businessEvent.businessEventType = EBusinessEventType.RECEIPT;

            Receipt eventReceipt = updateBusinessEvent(receipt, businessEvent, action);
            return receiptDao.update(eventReceipt);
        });
    }

    private Receipt updateBusinessEvent(Receipt receipt, BusinessEventHistory businessEvent, String action) {
        businessEvent.documentId = receipt.dueIn.documentNumber;
        businessEvent.itemRef = receipt.dueIn.catalog.itemRef;
        ReceiptBusinessEvent receiptBusinessEvent = new ReceiptBusinessEvent();
        receiptBusinessEvent.action = action;
        receiptBusinessEvent.receipt = receipt;
        businessEvent.receiptBusinessEvent = receiptBusinessEvent;
        return receipt;
    }

    public Receipt getReceiptByDueInId(String id) {
        return receiptDao.getReceiptByDueInId(id);
    }
}

