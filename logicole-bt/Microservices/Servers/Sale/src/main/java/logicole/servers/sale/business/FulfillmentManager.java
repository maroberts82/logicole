package logicole.servers.sale.business;

import logicole.common.datamodels.order.order.*;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.datamodels.sale.fulfillment.FulfillmentHistory;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.sale.dao.FulfillmentDao;
import logicole.common.datamodels.general.PackageUnit;

import java.util.*;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class FulfillmentManager extends BaseManager {


    @Inject
    private FulfillmentDao fulfillmentDao;
    @Inject
    private StringUtil stringUtil;


    public List<Fulfillment> acceptOrder(String inventoryOwnerId, OrderDTO order) {

        List<OrderItem> orderItemList = order.orderItems;
//        List<String> cartItemIds = orderItemList.stream().map(orderItem -> orderItem.id).collect(Collectors.toList());
        //add Order validation call here
        List<Fulfillment> fulfillmentList = new ArrayList<>();

        for (OrderItem orderItem : orderItemList){
            Fulfillment fulfillment = new Fulfillment();
            fulfillment.orderInformationRef = orderItem.orderInformationRef;
            fulfillment.orderLineItemId = orderItem.getId();
            fulfillment.quantity = orderItem.requestedQuantity;
            fulfillment.catalog = orderItem.catalogPurchase.catalog;
            fulfillment.enterpriseProductIdentifier = orderItem.catalogPurchase.catalog.itemRef.enterpriseProductIdentifier;
            fulfillment.buyerRef = order.buyerRef;
            fulfillment.sellerRef = order.sellerRef;
            fulfillment.inventoryOwnerId = inventoryOwnerId;
            fulfillment.packageUnit = new PackageUnit(orderItem.catalogPurchase.catalog.itemPackaging.packageUnitDescription,
                    orderItem.catalogPurchase.catalog.itemPackaging.packageQuantity, orderItem.catalogPurchase.catalog.itemPackaging.packageUnit);
            fulfillment.productDescription = orderItem.catalogPurchase.catalog.itemRef.shortItemDescription;
            fulfillment.documentNumber = orderItem.documentNumber;
            fulfillment.unitPrice = orderItem.price;
            fulfillment.priorityCodeRef = orderItem.priorityCodeRef;
            FulfillmentHistory orderItemHistory = new FulfillmentHistory();
            orderItemHistory.id = stringUtil.getUUID();
            orderItemHistory.userRef = requestData.getCurrentUserRef();
            orderItemHistory.createdDate = new Date();
            orderItemHistory.quantity = orderItem.requestedQuantity;
            orderItemHistory.price = orderItem.price;
            orderItemHistory.reason = "Item Accepted";

            fulfillment.histories.add(orderItemHistory);
            fulfillmentList.add(fulfillment);
            fulfillmentDao.insert(fulfillment);
        }

        return fulfillmentList;
        //return fulfillmentDao.getFulfillmentListByOrderId(order.id);
    }


    public Fulfillment addFulfillmentHistory(String id, FulfillmentHistory history){

        Fulfillment fulfillment = fulfillmentDao.findById(id);
        if(history.id == null)
        {
            history.id = stringUtil.getUUID();
            history.userRef = requestData.getCurrentUserRef();
            history.createdDate = new Date();
        }
        fulfillment.histories.add(history);
        fulfillmentDao.update(fulfillment);

        return fulfillment;
    }

    public List<Fulfillment> getFulfillmentActivity(String inventoryOwnerId){
        List<? extends Fulfillment> fulfillmentList = fulfillmentDao.getFulfillmentList(inventoryOwnerId);
        fulfillmentList.forEach(this::setLatestHistoryUpdate);
        return (List<Fulfillment>) fulfillmentList;

    }

    private void setLatestHistoryUpdate(Fulfillment fulfillment) {
        List<Date> listHistoryDates = fulfillment.histories.stream().map(history -> history.createdDate).collect(Collectors.toList());
        fulfillment.lastUpdatedDate = Collections.max(listHistoryDates);
        if (fulfillment.packageUnit == null) {
            fulfillment.packageUnit = new PackageUnit(fulfillment.catalog.itemPackaging.packageUnitDescription,
                    fulfillment.catalog.itemPackaging.packageQuantity, fulfillment.catalog.itemPackaging.packageUnit);
        }
    }

}

