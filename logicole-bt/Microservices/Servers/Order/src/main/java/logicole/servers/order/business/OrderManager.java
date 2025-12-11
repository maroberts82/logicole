package logicole.servers.order.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.order.buyer.BuyerDTO;
import logicole.common.datamodels.order.order.BuyerOrderItems;
import logicole.common.datamodels.order.order.ExternalOrderConfiguration;
import logicole.common.datamodels.order.order.ExternalVendor;
import logicole.common.datamodels.order.order.InternalReferenceIdConfig;
import logicole.common.datamodels.order.order.OrderBusinessEvent;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.order.order.OrderInformation;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.order.order.OrderItem;
import logicole.common.datamodels.order.order.OrderItemHistory;
import logicole.common.datamodels.order.order.OrderItemRef;
import logicole.common.datamodels.order.order.OrderReviewStatus;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.order.dao.ExternalOrderConfigurationDao;
import logicole.servers.order.dao.InternalReferenceIdConfigDao;
import logicole.servers.order.dao.OrderBusinessEventHistoryDao;
import logicole.servers.order.dao.OrderInformationDao;
import logicole.servers.order.dao.OrderItemDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class OrderManager extends BaseManager {
    @Inject
    private InternalReferenceIdConfigDao internalReferenceIdConfigDao;
    @Inject
    private OrderItemDao orderItemDao;
    @Inject
    private OrderInformationDao orderInformationDao;
    @Inject
    private ExternalOrderConfigurationDao externalOrderConfigurationDao;
    @Inject
    private OrderBusinessEventHistoryDao orderBusinessEventHistoryDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private ObjectMapper mapper;
    @Inject
    private SearchHelper searchHelper;

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseProperties("order");
    }

    private String getConfigValue(String property) {
        Configuration config = configurationDao.getConfigurationByName(property);
        return config != null ? config.value : ESearchEngine.MONGO.name();
    }

    public OrderDTO addOrder(OrderDTO order, boolean processOrder) {
        OrderInformation orderInformation = createOrderInformation(order);
        if (Objects.nonNull(order.orderItems) && !order.orderItems.isEmpty()) {
            orderInformation.createdBy = requestData.getCurrentUserRef();
            orderInformation.createdDate = new Date();
            orderInformation.orderIdentifier = order.orderIdentifier;
            orderInformation.callNumber = order.callNumber;
            orderInformation.shippingCommodityCodeRef= order.shippingCommodityCodeRef;
            orderInformation.shippingFundingNodeRef = order.shippingFundingNodeRef;
            if (processOrder) {
                orderInformation = orderInformationDao.insert(orderInformation, true);
                for (OrderItem orderItem : order.orderItems) {
                    orderItem.orderInformationRef = orderInformation.getRef();
                    orderItem = createBusinessEvent(orderItem, orderInformation, orderItem.requestedQuantity, orderItem.price, EBusinessEventType.DUE_IN_ESTABLISH);
                    if (order.seller.reviewSubmittedOrders) {
                        orderItemDao.update(orderItem);
                    } else {
                        orderItemDao.insert(orderItem);
                    }
                }

                List<OrderItemRef> orderItemRefs = new ArrayList<>();
                order.orderItems.forEach(orderItem -> orderItemRefs.add(orderItem.getRef()));
                orderInformation.orderItemRefs = orderItemRefs;
                orderInformationDao.update(orderInformation);
            } else {
                List<OrderItem> pendingOrderItems = orderItemDao.getPendingOrderItemsByBuyerAndSeller(order.buyerRef.id, order.sellerRef.id);
                List<OrderItem> itemsToRemove = new ArrayList<>();
                if (Objects.nonNull(pendingOrderItems) && !pendingOrderItems.isEmpty()) {
                    for (OrderItem pendingItem: pendingOrderItems) {
                        for (OrderItem newItem: order.orderItems) {
                            if(newItem.catalogPurchase.catalog.getId().equals(pendingItem.catalogPurchase.catalog.getId())){
                                pendingItem.requestedQuantity = pendingItem.requestedQuantity + newItem.requestedQuantity;
                                pendingItem.remainingQuantity = pendingItem.requestedQuantity;
                                orderItemDao.update(pendingItem);
                                itemsToRemove.add(newItem);
                            }
                        }
                    }
                }

                if (!itemsToRemove.isEmpty()) {
                    order.orderItems.removeAll(itemsToRemove);
                }

                for (OrderItem newItem: order.orderItems) {
                    newItem.orderReviewStatus = OrderReviewStatus.PENDING.displayText;
                    orderItemDao.insert(newItem);
                }
            }
        }
        return populateOrderDTO(orderInformation, order.orderItems);
    }

    public void deleteOrder(OrderDTO order) {
        if (Objects.nonNull(order) && Objects.nonNull(order.orderItems) && !order.orderItems.isEmpty()){
            OrderInformation orderInformation = orderInformationDao.findById(order.orderItems.get(0).orderInformationRef.id);
            if(order.seller.reviewSubmittedOrders) {
                List<OrderItem> orderItems = orderItemDao.getOrderItemsByOrderInformationId(orderInformation.getId());
                orderInformationDao.delete(orderInformation, true);
                for (OrderItem orderItem : orderItems) {
                    orderItem.orderInformationRef = null;
                    orderItem.documentNumber = null;
                    orderItem.orderReviewStatus = OrderReviewStatus.PENDING.displayText;
                    orderItemDao.update(orderItem);
                }
            } else {
                orderInformationDao.delete(orderInformation);
                for (OrderItem orderItem : order.orderItems) {
                    orderItemDao.delete(orderItem);
                }
            }
        }
    }

    public void createInternalReferenceConfig(BuyerDTO buyerDTO) {
        InternalReferenceIdConfig config = internalReferenceIdConfigDao.getInternalReferenceIdConfig(buyerDTO.managedByNodeRef.id);
        if (Objects.isNull(config)) {
            config = new InternalReferenceIdConfig();
            config.description = "Document Number configuration for Orders";
            config.end = 7700;
            config.nodeRef = buyerDTO.managedByNodeRef;
            config.start = 4200;
            config.last = 4200;
            config.type = "ORDER";
            internalReferenceIdConfigDao.save(config);
        }
    }

    public List<OrderItem> getOrdersByBuyerId(String buyerId) {
        return orderItemDao.getOrdersByBuyerId(buyerId);
    }

    public List<BuyerOrderItems> getOrdersForReviewBySite(){
        List<BuyerOrderItems> buyerOrderItemsList = new ArrayList<>();
        List<OrderItem> orderItems = orderItemDao.getPendingOrderItems();
        if(Objects.nonNull(orderItems) && !orderItems.isEmpty()){
            List<String> buyerIds = orderItems.stream().map(orderItem -> orderItem.catalogPurchase.catalog.buyerRef.id).distinct().collect(Collectors.toList());
            for (String buyerId : buyerIds) {
                BuyerOrderItems buyerOrderItems = new BuyerOrderItems();
                buyerOrderItems.buyerId = buyerId;

                for (OrderItem orderItem: orderItems) {
                    if (orderItem.catalogPurchase.catalog.buyerRef.id.equals(buyerId)) {
                        buyerOrderItems.items.add(orderItem);
                        buyerOrderItems.buyerName = orderItem.catalogPurchase.catalog.buyerRef.currentNodeRef.name;
                    }
                }
                buyerOrderItemsList.add(buyerOrderItems);
            }
        }
        return buyerOrderItemsList;
    }

    public List<OrderItem> getOrdersByUserId(String userId) {
        return orderItemDao.getOrdersByUserId(userId);
    }

    public List<OrderItem> getOrdersByItemIds(List<String> itemIds) {
        return orderItemDao.getOrdersByItemIds(itemIds);
    }

    public List<OrderItem> getOrderItemsByAssemblageAndItemId(String assemblageId, String itemId) {
        return orderItemDao.getOrderItemsByAssemblageAndItemId(assemblageId, itemId);
    }


    public OrderItem receiveOrderLineItem(String orderId, String orderLineItemId, Integer quantity, Boolean IsIssuedtoInventory) {
        OrderItem orderItemToUpdate = orderItemDao.findById(orderLineItemId);

        if (orderItemToUpdate != null) {
            orderItemToUpdate.remainingQuantity = orderItemToUpdate.remainingQuantity - quantity;
            orderItemToUpdate.receivedQuantity = orderItemToUpdate.receivedQuantity + quantity;
            OrderItemHistory orderItemHistory = new OrderItemHistory();
            orderItemHistory.id = stringUtil.getUUID();
            orderItemHistory.quantity = quantity;
            orderItemHistory.price = orderItemToUpdate.price;
            orderItemHistory.userRef = requestData.getCurrentUserRef();
            orderItemHistory.createdDate = new Date();
            orderItemHistory.reason = "Item Received";
            orderItemHistory.isIssuedtoInventory = IsIssuedtoInventory;
            orderItemToUpdate.histories.add(orderItemHistory);
        }

        orderItemDao.update(orderItemToUpdate);
        return orderItemToUpdate;
    }


    public OrderItem updateOrderItem(OrderItem orderItem, Integer cancelledQuantity, Integer increasedQuantity, Integer receivedQuantity) {
        OrderItemHistory orderItemHistory = new OrderItemHistory();
        orderItemHistory.id = stringUtil.getUUID();
        orderItemHistory.userRef = requestData.getCurrentUserRef();
        orderItemHistory.createdDate = new Date();
        orderItemHistory.reason = "";  // initialize in case none of the three values below are set, so that the reason check further down works

        int transactionQuantity = 0;

        if (cancelledQuantity > 0) {
            orderItem.remainingQuantity = orderItem.remainingQuantity - cancelledQuantity;
            orderItem.cancelledQuantity = orderItem.cancelledQuantity + cancelledQuantity;
            orderItemHistory.quantity = cancelledQuantity;
            transactionQuantity = cancelledQuantity;
            orderItemHistory.price = orderItem.price;
            orderItemHistory.reason = "Item Quantity Cancelled";
        }

        if (increasedQuantity > 0) {
            orderItem.remainingQuantity = orderItem.remainingQuantity + increasedQuantity;
            orderItem.increasedQuantity = orderItem.increasedQuantity + increasedQuantity;
            orderItemHistory.quantity = increasedQuantity;
            transactionQuantity = increasedQuantity;
            orderItemHistory.price = orderItem.price;
            orderItemHistory.reason = "Item Quantity Increased";
        }

        if (receivedQuantity > 0) {
            orderItem.remainingQuantity = orderItem.remainingQuantity - receivedQuantity;
            orderItem.receivedQuantity = orderItem.receivedQuantity + receivedQuantity;
            orderItemHistory.quantity = receivedQuantity;
            transactionQuantity = receivedQuantity;
            orderItemHistory.price = orderItem.price;
            orderItemHistory.reason = "Item Received";
        }

        orderItem.histories.add(orderItemHistory);
        if (Objects.nonNull(orderItem.orderInformationRef)) {
            OrderInformation orderInformation = orderInformationDao.findById(orderItem.orderInformationRef.id);
            String eventType = "";
            if (orderItemHistory.reason.equals("Item Quantity Increased")) {
                eventType = EBusinessEventType.DUE_IN_QUANTITY_INCREASE.toString();
            } else if (orderItemHistory.reason.equals("Item Quantity Cancelled")){
                eventType = EBusinessEventType.DUE_IN_DECREASE_DUE_TO_CANCELLATION.toString();
            } else if (orderItemHistory.reason.equals("Item Received")){
                eventType = EBusinessEventType.RECEIPT.toString();
            } else {
                eventType = EBusinessEventType.ORDER_ITEMS_UPDATE.toString();
            }

            if (transactionQuantity > 0) {
                orderItem = createBusinessEvent(orderItem, orderInformation, transactionQuantity, orderItem.price, EBusinessEventType.valueOf(eventType));
            }
        }

        return orderItem;
    }

    public OrderItem changeQuantityOrderLineItem(String orderId, String orderLineItemId, Integer quantity) {
        OrderItem orderItemToUpdate = orderItemDao.findById(orderLineItemId);
        Integer cancelledQuantity = 0;
        Integer increasedQuantity = 0;

        if (quantity > 0) {
            increasedQuantity = quantity;
        } else
            cancelledQuantity = quantity;

        if (orderItemToUpdate != null) {
            orderItemToUpdate = updateOrderItem(orderItemToUpdate, cancelledQuantity, increasedQuantity, 0);
        }

        orderItemDao.update(orderItemToUpdate);
        return orderItemToUpdate;
    }

    public OrderDTO cancelOrder(String id) {
        List<OrderItem> orderItems = orderItemDao.getOrderItemsByOrderInformationId(id);
        List<OrderItemRef> orderItemRefs = new ArrayList<>();
        for (OrderItem orderItem : orderItems) {
            if (orderItem.remainingQuantity > 0) {
                orderItem = updateOrderItem(orderItem, orderItem.remainingQuantity, 0, 0);
                orderItemDao.update(orderItem);
                orderItemRefs.add(orderItem.getRef());
            }
        }
        OrderInformation orderInformation = orderInformationDao.findById(id);
        orderInformation.orderItemRefs = orderItemRefs;
        orderInformation = orderInformationDao.update(orderInformation);
        return getOrderById(id);
    }

    public OrderItem updateItemRemainingQuantity(String orderId, String orderLineItemId, Integer quantity) {
        OrderItem orderItemToUpdate = orderItemDao.findById(orderLineItemId);
        if (Objects.nonNull(orderItemToUpdate)) {
            Integer remainingQuantity = orderItemToUpdate.remainingQuantity;
            Integer cancelledQuantity = 0;
            Integer increasedQuantity = 0;

            if (remainingQuantity < quantity) {
                increasedQuantity = quantity - remainingQuantity;
            }
            else if (remainingQuantity > quantity) {
                cancelledQuantity = remainingQuantity - quantity;
            } else if (quantity == 0) {
                cancelledQuantity = remainingQuantity;
            }
            orderItemToUpdate = updateOrderItem(orderItemToUpdate, cancelledQuantity, increasedQuantity, 0);
            orderItemDao.update(orderItemToUpdate);
        }
        return orderItemToUpdate;
    }

    public OrderItem updateItemPrice(String orderId, String orderLineItemId, MonetaryValue price) {
        OrderItem orderItemToUpdate = orderItemDao.findById(orderLineItemId);

        MonetaryValue priceChange = price.subtract(orderItemToUpdate.price);

        orderItemToUpdate.price = price;
        orderItemToUpdate.extendedPrice = orderItemToUpdate.price;
        OrderItemHistory orderItemHistory = new OrderItemHistory();
        orderItemHistory.id = stringUtil.getUUID();
        orderItemHistory.userRef = requestData.getCurrentUserRef();
        orderItemHistory.createdDate = new Date();
        orderItemHistory.reason = "Item Price Changed";
        orderItemHistory.price = priceChange;
        orderItemHistory.quantity = orderItemToUpdate.remainingQuantity;

        orderItemToUpdate.histories.add(orderItemHistory);
        OrderInformation orderInformation = orderInformationDao.findById(orderId);

        orderItemToUpdate = createBusinessEvent(orderItemToUpdate, orderInformation, orderItemToUpdate.remainingQuantity, priceChange, EBusinessEventType.DUE_IN_PRICE_CHANGE);

        orderItemDao.update(orderItemToUpdate);
        return orderItemToUpdate;
    }

    public OrderItem sendItemFollowUp(String orderId, String orderLineItemId) {
        OrderItem orderItemToUpdate = orderItemDao.findById(orderLineItemId);

        OrderItemHistory orderItemHistory = new OrderItemHistory();
        orderItemHistory.id = stringUtil.getUUID();
        orderItemHistory.userRef = requestData.getCurrentUserRef();
        orderItemHistory.createdDate = new Date();
        orderItemHistory.reason = "Item followup requested";
        orderItemHistory.quantity = orderItemToUpdate.remainingQuantity;
        orderItemHistory.price = orderItemToUpdate.price;

        orderItemToUpdate.histories.add(orderItemHistory);
        orderItemDao.update(orderItemToUpdate);
        return orderItemToUpdate;
    }

    public String getInternalReferenceId(String nodeID) {

        //TODO need to revist this logic.
        String internalReferenceId;
        Integer lastUsed;
        Integer nextValue = 1;
        DateFormat df = new SimpleDateFormat("yy") ;
        String formattedDate = df.format(Calendar.getInstance().getTime());
        formattedDate = formattedDate.toString();
        formattedDate = formattedDate.substring(1);
        int year = getYearFromDate(new Date());
//        String julianDate = new SimpleDateFormat("D").format(new Date());
//        String julianDate = dateUtil.getJulianDay();
        LocalDate localDate =LocalDate.now();
        int ju = localDate.getDayOfYear();
        String julianDate = String.format("%03d",ju);
        nextValue = internalReferenceIdConfigDao.getInternalReferenceIdentifierNextNumber(nodeID);
        //internalReferenceId = nodeID + formattedDate + julianDate + nextValue;
        internalReferenceId = formattedDate + julianDate + nextValue;
        return internalReferenceId;

    }

    public ExternalOrderConfiguration getExternalOrderConfiguration(String id) {
        return externalOrderConfigurationDao.findById(id);
    }

    public ExternalOrderConfiguration getExternalOrderConfigurationByOrganizationLabel(String label) {
        return externalOrderConfigurationDao.findByOrganizationLabel(label);
    }

    public ExternalVendor getExternalVendorByOrganizationLabelAndVendorCode(String label, String vendorCode) {
        ExternalOrderConfiguration externalOrder = externalOrderConfigurationDao.findByOrganizationLabel(label);
        ExternalVendor vendor = null;
        if (externalOrder != null) {
            for (ExternalVendor eVendor : externalOrder.externalVendors) {
                if (eVendor.externalVendorCode.equals(vendorCode)) {
                    vendor = eVendor;
                    break;
                }
            }
        }
        return vendor;
    }

    private static int getYearFromDate(Date date) {
        int year = -1;
        if (date != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            year = cal.get(Calendar.YEAR);
        }
        return year;
    }

    public OrderDTO getOrderById(String orderId) {
        List<OrderItem> orderItems = orderItemDao.getOrderItemsByOrderInformationId(orderId);
        OrderInformation orderInformation = orderInformationDao.findById(orderId);
        return populateOrderDTO(orderInformation, orderItems);
    }

    public OrderInformation getOrderInformationById(String orderId) {
        return orderInformationDao.findById(orderId);
    }

    public OrderItem getOrderItemById(String orderItemId){
        return orderItemDao.findById(orderItemId);
    }

    public OrderItem getOrderItemByDocumentNumber(String documentNumber){
        return orderItemDao.getOrderItemByDocumentNumber(documentNumber);
    }

    public List<OrderItem> getPendingOrderItems(){
        return orderItemDao.getPendingOrderItems();
    }

    public OrderDTO addNoteToOrder(String orderId, Note note){
        OrderInformation orderInformation = orderInformationDao.findById(orderId);
        List<OrderItem> orderItems = new ArrayList();
        if (Objects.nonNull(orderInformation)) {
            List<Note> notes = new ArrayList<>();
            if(Objects.isNull(note.noteId) || note.noteId.isEmpty()){
                note.noteId = stringUtil.getUUID();
                if(Objects.isNull(orderInformation.notes)){
                    notes.add(note);
                    orderInformation.notes = notes;
                }
                else{
                    orderInformation.notes.add(note);
                }
            }else{
                Note noteToUpdate = orderInformation.notes.stream().filter(n -> n.noteId.equals(note.noteId)).findAny().orElse(null);
                if(!Objects.isNull(noteToUpdate)){
                    orderInformation.notes.remove(noteToUpdate);
                    orderInformation.notes.add(note);
                }
            }
            orderInformation = orderInformationDao.update(orderInformation);
            orderItems = orderItemDao.getOrderItemsByOrderInformationId(orderId);
            if (Objects.nonNull(orderItems) && !orderItems.isEmpty()) {
                for(OrderItem orderItem: orderItems){
                    orderItem.orderInformationRef = orderInformation.getRef();
                }
            }

        }
        return populateOrderDTO(orderInformation, orderItems);
    }

    public OrderDTO removeNoteFromOrder(String orderId, String noteId){
        OrderInformation orderInformation = orderInformationDao.findById(orderId);
        List<OrderItem> orderItems = new ArrayList();
        if(Objects.nonNull(orderInformation)){
            Note noteToRemove = orderInformation.notes.stream().filter(note -> note.noteId.equals(noteId)).findAny().orElse(null);
            if(!Objects.isNull(noteToRemove)){
                orderInformation.notes.remove(noteToRemove);
                orderInformation = orderInformationDao.update(orderInformation);
            }
            orderItems = orderItemDao.getOrderItemsByOrderInformationId(orderId);
            for (OrderItem orderItem: orderItems) {
                orderItem.orderInformationRef = orderInformation.getRef();
                orderItemDao.update(orderItem);
            }
        }

        return populateOrderDTO(orderInformation, orderItems);
    }

    public OrderInformation updateOrderInformation(OrderInformation orderInformation) {
        return orderInformationDao.update(orderInformation);
    }

    public OrderItem updateOrderItemDetails(OrderItem orderItem){
        orderItem = orderItemDao.update(orderItem);
        return orderItem;
    }

    private OrderItem createBusinessEvent(OrderItem orderItem, OrderInformation orderInformation, Integer quantity, MonetaryValue price, EBusinessEventType eventType) {
        return businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Order;
            businessEvent.businessEventType = eventType;
            businessEvent.documentId = orderItem.documentNumber;
            businessEvent.itemRef = orderItem.catalogPurchase.catalog.itemRef;
            businessEvent.fiscalYear = orderItem.fundingNodeRef.fiscalYear;
            businessEvent.managedByNodeRef = orderItem.orderInformationRef.buyerRef.currentNodeRef;
            businessEvent.customerItemIdentifier = orderItem.catalogPurchase.catalog.catalogItemIdentifier;
            OrderBusinessEvent orderBusinessEvent = new OrderBusinessEvent();
            orderBusinessEvent.createdDate = orderInformation.createdDate;
            orderBusinessEvent.documentNumber = orderItem.documentNumber;
            orderBusinessEvent.leadDocumentNumber = orderInformation.orderIdentifier;
            orderBusinessEvent.externalDocumentNumber = orderItem.externalDocumentNumber;
            orderBusinessEvent.financeDocumentNumber = orderItem.financeDocumentNumber;
            orderBusinessEvent.longItemDescription = orderItem.catalogPurchase.catalog.itemRef.longItemDescription;
            orderBusinessEvent.quantity = quantity;
            orderBusinessEvent.packageUnit = orderItem.catalogPurchase.catalog.itemPackaging.packageUnit;
            orderBusinessEvent.price = price;
            orderBusinessEvent.sellerName = orderItem.orderInformationRef.sellerRef.sellerName;
            orderBusinessEvent.sellerType = orderItem.orderInformationRef.sellerRef.sellerType;
            orderBusinessEvent.callNumber = orderItem.orderInformationRef.callNumber;
            orderBusinessEvent.ecatCallNumber = orderInformation.ecatCallNumber;
            orderBusinessEvent.contractNumber = orderItem.orderInformationRef.contractNumber;
            orderBusinessEvent.fundCode = orderItem.fundCode;
            orderBusinessEvent.refundCode = orderItem.refundCode;
            orderBusinessEvent.demandCodeRef = orderItem.demandCodeRef;
            orderBusinessEvent.shipmentStatusCode = orderItem.shipmentStatusCode;
            orderBusinessEvent.fundingNodeRef = orderItem.fundingNodeRef;
            orderBusinessEvent.purchaseCardRef = orderItem.orderInformationRef.purchaseCardRef;
            orderBusinessEvent.customerIdentifier = orderInformation.buyer.nodeRef.nodeIdentifier;
            orderBusinessEvent.legacyTransactionCode = eventType.legacyCode;
            orderBusinessEvent.businessEventDisplayText = eventType.displayText;
            businessEvent.orderBusinessEvent = orderBusinessEvent;
            return orderItem;
        });
    }

    public OrderDTO updateOrder(OrderDTO order){
        if (Objects.nonNull(order.orderItems) && !order.orderItems.isEmpty()){
            for (OrderItem item: order.orderItems) {
                orderItemDao.update(item);
            }
        }
        return getOrderById(order.id);
    }

    public OrderItem updateOrderItem(OrderItem orderItem){
        return orderItemDao.update(orderItem);
    }

    public OrderDTO populateOrderDTO(OrderInformation orderInformation, List<OrderItem> orderItems){
        OrderDTO orderDTO = new OrderDTO();
        if (Objects.nonNull(orderInformation)){
            orderDTO.orderItems = orderItems;
            orderDTO.createdDate = orderInformation.createdDate;
            orderDTO.createdBy = orderInformation.createdBy;
            orderDTO.id = orderInformation.getId();
            orderDTO.sellerTypeOrderConfiguration = orderInformation.sellerTypeOrderConfiguration;
            orderDTO.seller = orderInformation.seller;
            orderDTO.buyer = orderInformation.buyer;
            orderDTO.sellerRef = orderInformation.seller.getRef();
            orderDTO.buyerRef = orderInformation.buyer.getRef();
            orderDTO.callNumber = orderInformation.callNumber;
            orderDTO.contractNumber = orderInformation.contractNumber;
            orderDTO.vendorReferenceNumber = orderInformation.vendorReferenceNumber;
            orderDTO.controlledSubstanceCode = orderInformation.controlledSubstanceCode;
            orderDTO.delayedDeliveryDate = orderInformation.delayedDeliveryDate;
            orderDTO.deliveryMethod = orderInformation.deliveryMethod;
            orderDTO.fiscalYear = orderInformation.fiscalYear;
            orderDTO.fundingNodeRef = orderInformation.fundingNodeRef;
            orderDTO.isCreditOrder = orderInformation.isCreditOrder;
            orderDTO.isNonSubmitOrder = orderInformation.isNonSubmitOrder;
            orderDTO.isEmergencyOrder = orderInformation.isEmergencyOrder;
            orderDTO.isHoldingOrder = orderInformation.isHoldingOrder;
            orderDTO.notes = orderInformation.notes;
            orderDTO.orderIdentifier = orderInformation.orderIdentifier;
            orderDTO.purchaseCardRef = orderInformation.purchaseCardRef;
            orderDTO.shippingCommodityCodeRef = orderInformation.shippingCommodityCodeRef;
            orderDTO.shippingFundingNodeRef = orderInformation.shippingFundingNodeRef;
            orderDTO.shippingAddress = orderInformation.shippingAddress;
            orderDTO.shippingHandling = orderInformation.shippingHandling;
            orderDTO.transactionPurposeCodeRef = orderInformation.transactionPurposeCodeRef;
        }
        return orderDTO;
    }

    public OrderInformation createOrderInformation(OrderDTO order){
        OrderInformation orderInformation = new OrderInformation();
        orderInformation.callNumber = order.callNumber;
        orderInformation.contractNumber = order.contractNumber;
        orderInformation.vendorReferenceNumber = order.vendorReferenceNumber;
        orderInformation.controlledSubstanceCode = order.controlledSubstanceCode;
        orderInformation.delayedDeliveryDate = order.delayedDeliveryDate;
        orderInformation.deliveryMethod = order.deliveryMethod;
        orderInformation.fiscalYear = order.fiscalYear;
        orderInformation.fundingNodeRef = order.fundingNodeRef;
        orderInformation.orderIdentifier = order.orderIdentifier;
        orderInformation.isNonSubmitOrder = order.isNonSubmitOrder;
        orderInformation.isEmergencyOrder = order.isEmergencyOrder;
        orderInformation.isCreditOrder = order.isCreditOrder;
        orderInformation.isHoldingOrder = order.isHoldingOrder;
        orderInformation.notes = order.notes;
        orderInformation.shippingAddress = mapper.getObject(Address.class, order.shippingAddress);
        orderInformation.shippingHandling = order.shippingHandling;
        orderInformation.transactionPurposeCodeRef = order.transactionPurposeCodeRef;
        orderInformation.sellerTypeOrderConfiguration = order.sellerTypeOrderConfiguration;
        orderInformation.purchaseCardRef = order.purchaseCardRef;
        orderInformation.shippingCommodityCodeRef = order.shippingCommodityCodeRef;
        orderInformation.shippingFundingNodeRef = order.shippingFundingNodeRef;
        orderInformation.buyer = order.buyer;
        orderInformation.seller = order.seller;
        return orderInformation;
    }

    public ESearchEngine getOrderItemSearchEngine () {
        return searchHelper.getSearchEngine(getConfigValue("orderItemSearchEngine"));
    }

    public SearchResult<OrderItem> getOrderItemSearchResults(SearchInput searchInput) {
        SearchResult<OrderItem> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("orderItemTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("orderItemTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("orderItemTextSearchFields"));
        //int limitResult = searchHelper.getSearchResultLimit(getConfigValue("orderItemSearchResultLimit"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("orderItemSearchResultLimit"));

        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("orderItemSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("orderItemTextSearchSortFields"));

        List<Document> rtnDocs = orderItemDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, OrderItem.class, searchResult);

        return searchResult;
    }

    public List<OrderInformation> getDlaGsaOrderList() {
        return orderInformationDao.getDlaGsaOrderList();
    }

    public OrderItem rejectOrderItemRemainingQuantity(String orderItemId, String orderReviewStatus) {
        OrderItem orderItemToReject = orderItemDao.findById(orderItemId);
        Integer cancelledQuantity = orderItemToReject.remainingQuantity;
        orderItemToReject = updateOrderItem(orderItemToReject, cancelledQuantity, 0, 0);
        orderItemToReject.orderReviewStatus = orderReviewStatus;
        orderItemDao.update(orderItemToReject);
        return orderItemToReject;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count = 0;
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrderItemRef":
                OrderItemRef orderItemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrderItemRef.class);
                if (dataReferenceUpdate.getEntityDeleted().equals(Boolean.TRUE)) {
                    count = orderInformationDao.removeOrderItem(orderItemRef);
                    logger.info("Removed OrderItemRef {} in {} OrderInformation documents.", orderItemRef.getId(), count);
                } else {
                    count = orderInformationDao.updateOrderItemRefs(orderItemRef);
                    logger.info("Updated OrderItemRef {} in {} OrderInformation documents.", orderItemRef.getId(), count);
                    if (count > 0) {
                        OrderItem orderItem = orderItemDao.findById(orderItemRef.id);
                        OrderInformation orderInformation = orderInformationDao.findById(orderItem.orderInformationRef.id);
                        count = orderItemDao.updateOrderInformationRefInOrderItemInfo(orderInformation.getRef());
                    }
                }
                break;
            case "OrderInformationRef":
                OrderInformationRef orderInformationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrderInformationRef.class);
                if (dataReferenceUpdate.getEntityDeleted().equals(Boolean.FALSE)) {
                    count = orderItemDao.updateOrderInformationRefInOrderItemInfo(orderInformationRef);
                    logger.info("Updated OrderInformationRef {} in {} OrderItem documents.", orderInformationRef.getId(), count);
                }
                break;
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                orderInformationDao.updateOrganizationRef(organizationRef);
                orderItemDao.updateOrganizationRef(organizationRef);
                orderBusinessEventHistoryDao.updateOrganizationRef(organizationRef);
                orderBusinessEventHistoryDao.updateFundingSourceRefsOwningOrg(organizationRef);
                internalReferenceIdConfigDao.updateOrganizationRef(organizationRef);
                break;
            default:
                break;
        }
    }

    public Integer deleteOrderItemsForAssemblages(List<String> assemblageIds) {
        return orderItemDao.deleteOrderItemsForAssemblages(assemblageIds);
    }

    public List<OrderItem> getOrderItemsByAssemblageId(String assemblageId) {
        return orderItemDao.getOrderItemsByAssemblageId(assemblageId);
    }

    public void removeOrderItemRef(OrderItemRef orderItemRef){
        orderInformationDao.removeOrderItem(orderItemRef);
    }

    public void deleteOrderInformationById(String orderInformationId) {
        orderInformationDao.deleteById(orderInformationId);
    }

    public boolean updateReceiptQuantity(List<OrderItem> orderItems) {
        for (OrderItem orderItem: orderItems) {
            OrderItem orderItemToUpdate = orderItemDao.findById(orderItem.getId());
            OrderItem receivedOrderItem = updateOrderItem(orderItemToUpdate, 0, 0, orderItem.receivedQuantity);
            orderItemDao.update(receivedOrderItem);
        }
        return Boolean.TRUE;
    }
}
