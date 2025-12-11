package logicole.servers.order;

import logicole.apis.order.IOrderMicroserviceApi;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.order.buyer.BuyerDTO;
import logicole.common.datamodels.order.order.*;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.servers.Microservice;
import logicole.servers.order.business.OrderIngestManager;
import logicole.servers.order.business.OrderManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class OrderMicroservice extends Microservice implements IOrderMicroserviceApi {

    @Inject
    private OrderManager orderManager;

    @Inject
    private OrderIngestManager orderIngestManager;

    public OrderMicroservice() {
        super("Order");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = orderManager;
    }

    @Override
    public OrderDTO addOrder(boolean processOrder, OrderDTO order) {
        return orderManager.addOrder(order, processOrder);
    }

    @Override
    public void deleteOrder(OrderDTO order) {
        orderManager.deleteOrder(order);
    }

    @Override
    public void createInternalReferenceConfig(BuyerDTO buyerDTO) {
        orderManager.createInternalReferenceConfig(buyerDTO);
    }

    @Override
    public List<OrderItem> getOrdersByBuyerId(String buyerId) {
        return orderManager.getOrdersByBuyerId(buyerId);
    }

    @Override
    public List<BuyerOrderItems> getOrdersForReviewBySite(){
        return orderManager.getOrdersForReviewBySite();
    }

    @Override
    public List<OrderItem> getOrdersByUserId(String userId) {
        return orderManager.getOrdersByUserId(userId);
    }

    @Override
    public List<OrderItem> getOrdersByItemIds(List<String> itemIds) {
        return orderManager.getOrdersByItemIds(itemIds);
    }

    @Override
    public List<OrderItem> getOrderItemsByAssemblageAndItemId(String assemblageId, String itemId) {
        return orderManager.getOrderItemsByAssemblageAndItemId(assemblageId, itemId);
    }

    @Override
    public OrderItem receiveOrderLineItem(String orderId, String orderLineItemId, Integer quantity, Boolean IsIssuedtoInventory) {
        return orderManager.receiveOrderLineItem(orderId, orderLineItemId, quantity, IsIssuedtoInventory);
    }

    @Override
    public OrderItem changeQuantityOrderLineItem(String orderId, String orderLineItemId, Integer quantity) {
        return orderManager.changeQuantityOrderLineItem(orderId, orderLineItemId, quantity);
    }

    @Override
    public OrderDTO cancelOrder(String id) {
        return orderManager.cancelOrder(id);
    }

    @Override
    public OrderItem updateItemRemainingQuantity(String orderId, String orderLineItemId, Integer quantity) {
        return orderManager.updateItemRemainingQuantity(orderId, orderLineItemId, quantity);
    }

    @Override
    public OrderItem updateItemPrice(String orderId, String orderLineItemId, MonetaryValue price) {
        return orderManager.updateItemPrice(orderId, orderLineItemId, price);
    }

    @Override
    public OrderItem sendItemFollowUp(String orderId, String orderLineItemId) {
        return orderManager.sendItemFollowUp(orderId, orderLineItemId);
    }

    @Override
    public String getInternalReferenceId(String nodeID) {
        return orderManager.getInternalReferenceId(nodeID);

    }

    @Override
    public ExternalOrderConfiguration getExternalOrderConfiguration(String id) {
        return orderManager.getExternalOrderConfiguration(id);

    }

    @Override
    public ExternalOrderConfiguration getExternalOrderConfigurationByOrganizationLabel(String label) {
        return orderManager.getExternalOrderConfigurationByOrganizationLabel(label);

    }

    @Override
    public ExternalVendor getExternalVendorByOrganizationLabelAndVendorCode(String label, String vendorCode) {
        return orderManager.getExternalVendorByOrganizationLabelAndVendorCode(label, vendorCode);

    }

    @Override
    public OrderDTO getOrderById(String orderId) {
        return orderManager.getOrderById(orderId);
    }

    @Override
    public OrderInformation getOrderInformationById(String orderId) {
        return orderManager.getOrderInformationById(orderId);
    }

    @Override
    public OrderItem getOrderItemById(String orderItemId) {
        return orderManager.getOrderItemById(orderItemId);
    }

    @Override
    public OrderDTO addNoteToOrder(String orderId, Note note) {
        return orderManager.addNoteToOrder(orderId, note);
    }

    @Override
    public OrderDTO removeNoteFromOrder(String orderId, String noteId) {
        return orderManager.removeNoteFromOrder(orderId, noteId);
    }

    @Override
    public OrderInformation updateOrderInformation(OrderInformation orderInformation) {
        return orderManager.updateOrderInformation(orderInformation);
    }

    @Override
    public OrderItem updateOrderItemDetails(OrderItem orderItem) {
        return orderManager.updateOrderItemDetails(orderItem);
    }

    @Override
    public OrderDTO updateOrder(OrderDTO order) {
        return orderManager.updateOrder(order);
    }

    @Override
    public OrderItem updateOrderItem(OrderItem orderItem) {
        return orderManager.updateOrderItem(orderItem);
    }

    @Override
    public ESearchEngine getOrderItemSearchEngine() {
        return orderManager.getOrderItemSearchEngine();
    }

    @Override
    public SearchResult<OrderItem> getOrderItemSearchResults(SearchInput searchInput) {
        return orderManager.getOrderItemSearchResults(searchInput);
    }

    @Override
    public List<OrderInformation> getDlaGsaOrderList() {
        return orderManager.getDlaGsaOrderList();
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        orderManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    @Override
    public List<PurchasingStatus> ingestOrderItemStatus(PurchasingStatusWrapper purchasingStatusWrapper) {
        return orderIngestManager.ingestOrderItemStatus(purchasingStatusWrapper);
    }

    @Override
    public OrderItem rejectOrderItemRemainingQuantity(String orderItemId, String orderReviewStatus){
        return orderManager.rejectOrderItemRemainingQuantity(orderItemId, orderReviewStatus);
    }

    @Override
    public OrderItem getOrderItemByDocumentNumber(String documentNumber) {
        return orderManager.getOrderItemByDocumentNumber(documentNumber);
    }

    @Override
    public Integer deleteOrderItemsForAssemblages(List<String> assemblageIds) {
        return orderManager.deleteOrderItemsForAssemblages(assemblageIds);
    }

    @Override
    public List<OrderItem> getOrderItemsByAssemblageId(String assemblageId) {
        return orderManager.getOrderItemsByAssemblageId(assemblageId);
    }

    @Override
    public void removeOrderItemRef(OrderItemRef orderItemRef) {
        orderManager.removeOrderItemRef(orderItemRef);
    }

    @Override
    public void deleteOrderInformationById(String orderInformationId) {
        orderManager.deleteOrderInformationById(orderInformationId);
    }

    @Override
    public boolean updateReceiptQuantity(List<OrderItem> orderItems) {
        return orderManager.updateReceiptQuantity(orderItems);
    }
}
