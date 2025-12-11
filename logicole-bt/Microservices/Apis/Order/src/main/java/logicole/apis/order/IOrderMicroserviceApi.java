package logicole.apis.order;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.communications.ordering.PurchasingStatusWrapper;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.order.buyer.BuyerDTO;
import logicole.common.datamodels.order.order.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/order")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IOrderMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addOrder")
    OrderDTO addOrder(@QueryParam("processOrder") boolean processOrder, OrderDTO order);

    @POST
    @Path("/deleteOrder")
    void deleteOrder(OrderDTO order);

    @POST
    @Path("/createInternalReferenceConfig")
    void createInternalReferenceConfig(BuyerDTO buyerDTO);

    @GET
    @Path("/getOrdersByBuyerId")
    List<OrderItem> getOrdersByBuyerId( @QueryParam("buyerId") String buyerId);

    @GET
    @Path("/getOrdersForReviewBySite")
    List<BuyerOrderItems> getOrdersForReviewBySite();

    @POST
    @Path("/getOrdersByItemIds")
    List<OrderItem> getOrdersByItemIds(List<String> itemIds);

    @POST
    @Path("/getOrderItemsByAssemblageAndItemIdId")
    List<OrderItem> getOrderItemsByAssemblageAndItemId(@QueryParam("assemblageId") String assemblageId, @QueryParam("itemId") String itemId);


    @GET
    @Path("/getOrdersByUserId")
    List<OrderItem> getOrdersByUserId(@QueryParam("userId") String userId);

    @GET
    @Path("/receiveOrderLineItem")
    OrderItem receiveOrderLineItem(@QueryParam("orderId")  String orderId, @QueryParam("orderLineItemId")  String orderLineItemId, @QueryParam("quantity")  Integer quantity, @QueryParam("IsIssuedtoInventory") Boolean IsIssuedtoInventory);

    @GET
    @Path("/changeQuantityOrderLineItem")
    OrderItem changeQuantityOrderLineItem(@QueryParam("orderId") String orderId, @QueryParam("orderLineItemId") String orderLineItemId, @QueryParam("quantity") Integer quantity);

    @GET
    @Path("/cancelOrder")
    OrderDTO cancelOrder(@QueryParam("id") String id);

    @GET
    @Path("/updateItemRemainingQuantity")
    OrderItem updateItemRemainingQuantity(@QueryParam("orderId") String orderId, @QueryParam("orderLineItemId") String orderLineItemId, @QueryParam("quantity") Integer quantity);

    @POST
    @Path("/updateItemPrice")
    OrderItem updateItemPrice(@QueryParam("orderId") String orderId, @QueryParam("orderLineItemId") String orderLineItemId, MonetaryValue price);

    @GET
    @Path("/sendItemFollowUp")
    OrderItem sendItemFollowUp(@QueryParam("orderId") String orderId, @QueryParam("orderLineItemId") String orderLineItemId);

    @GET
    @Path("/getInternalReferenceId")
    @Produces(MediaType.TEXT_PLAIN)
    String getInternalReferenceId(@QueryParam("nodeID") String nodeID);

    @GET
    @Path("/getExternalOrderConfiguration")
    ExternalOrderConfiguration getExternalOrderConfiguration(@QueryParam("id") String id);

    @GET
    @Path("/getExternalOrderConfigurationByOrganizationLabel")
    ExternalOrderConfiguration getExternalOrderConfigurationByOrganizationLabel(@QueryParam("label") String label);

    @GET
    @Path("/getExternalVendorByOrganizationLabelAndVendorCode")
    ExternalVendor getExternalVendorByOrganizationLabelAndVendorCode(@QueryParam("label") String label, @QueryParam("vendorCode") String vendorCode);

    @GET
    @Path("/getOrderById")
    OrderDTO getOrderById(@QueryParam("orderId") String orderId);

    @GET
    @Path("/getOrderInformationById")
    OrderInformation getOrderInformationById(@QueryParam("orderId") String orderId);

    @GET
    @Path("/getOrderItemById")
    OrderItem getOrderItemById(@QueryParam("orderItemId") String orderItemId);

    @POST
    @Path("/addNoteToOrder")
    OrderDTO addNoteToOrder(@QueryParam("orderId") String orderId, Note note);

    @GET
    @Path("/removeNoteFromOrder")
    OrderDTO removeNoteFromOrder(@QueryParam("orderId") String orderId, @QueryParam("noteId") String noteId);

    @POST
    @Path("/updateOrderInformation")
    OrderInformation updateOrderInformation(OrderInformation orderInformation);

    @POST
    @Path("/updateOrderItemDetails")
    OrderItem updateOrderItemDetails(OrderItem orderItem);

    @POST
    @Path("/updateOrder")
    OrderDTO updateOrder(OrderDTO order);

    @POST
    @Path("/updateOrderItem")
    OrderItem updateOrderItem(OrderItem orderItem);

    @GET
    @Path("/getOrderItemSearchEngine")
    ESearchEngine getOrderItemSearchEngine();

    @POST
    @Path("/getOrderItemSearchResults")
    SearchResult<OrderItem> getOrderItemSearchResults(SearchInput searchInput);

    @GET
    @Path("/getDlaGsaOrderList")
    List<OrderInformation> getDlaGsaOrderList();

    @POST
    @Path("/ingestOrderItemStatus")
    List<PurchasingStatus> ingestOrderItemStatus(PurchasingStatusWrapper purchasingStatusWrapper);

    @GET
    @Path("/rejectOrderItemRemainingQuantity")
    OrderItem rejectOrderItemRemainingQuantity(@QueryParam("orderItemId") String orderItemId, @QueryParam("orderReviewStatus") String orderReviewStatus);

    @GET
    @Path("/getOrderItemByDocumentNumber")
    OrderItem getOrderItemByDocumentNumber(@QueryParam("documentNumber") String documentNumber);

    @POST
    @Path("/deleteOrderItemsForAssemblages")
    Integer deleteOrderItemsForAssemblages(@QueryParam("assemblageIds") List<String> assemblageIds);

    @POST
    @Path("/getOrderItemsByAssemblageId")
    List<OrderItem> getOrderItemsByAssemblageId(@QueryParam("assemblageId") String assemblageId);

    @GET
    @Path("/removeOrderItemRef")
    void removeOrderItemRef(OrderItemRef orderItemRef);

    @POST
    @Path("/deleteOrderInformationById")
    void deleteOrderInformationById(String orderInformationId);

    @POST
    @Path("/updateReceiptQuantity")
    boolean updateReceiptQuantity(List<OrderItem> orderItems) ;

}
