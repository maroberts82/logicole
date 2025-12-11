package logicole.servers.order;

import logicole.apis.order.ICartMicroserviceApi;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.inventory.ReplenishmentRecord;
import logicole.common.datamodels.order.cart.*;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.order.business.CartManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;


@ApplicationScoped
public class CartMicroservice extends Microservice implements ICartMicroserviceApi {

    @Inject
    private CartManager cartManager;

    public CartMicroservice() {
        super("Order Cart");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = cartManager;
    }

    @Override
    public CartDTO addCartItemToCart(String buyerId, CartItem cartItem) {
        return cartManager.addCartItemToCart(buyerId, cartItem);
    }

    @Override
    public CartDTO removeItemFromCart(String buyerId, String cartItemId, String application) {
        return cartManager.removeItemFromCart(buyerId, cartItemId, application);
    }

    @Override
    public void removeItemsInCart(List<String> cartItemIds) {
        cartManager.removeItemsInCart(cartItemIds);
    }

    @Override
    public CartDTO getCartByBuyerId(String buyerId, String application) {
        return cartManager.getCartByBuyerId(buyerId, application);
    }

    @Override
    public List<CartItem> getCartItemsByBuyerId(String buyerId, String application) {
        return cartManager.getCartItemsByBuyerId(buyerId, application);
    }

    @Override
    public CartItem getCartItemByBuyerIdAndCatalogId(String buyerId, String catalogId) {
        return cartManager.getCartItemByBuyerIdAndCatalogId(buyerId, catalogId);
    }

    @Override
    public CartItem updateCartItemFund(String cartItemId, String fundNodeId) {
        return cartManager.updateCartItemFund(cartItemId,fundNodeId);
    }

    @Override
    public CartItem updateCartItemIsNonSubmitOrder(String cartItemId, boolean isNonSubmitOrder) {
        return cartManager.updateCartItemIsNonSubmitOrder(cartItemId, isNonSubmitOrder);
    }

    @Override
    public CartItem updateCartItemQuantity(String cartItemId, Integer quantity) {
        return cartManager.updateCartItemQuantity(cartItemId,quantity);
    }

    @Override
    public CartItem updateCartItemPrice(String cartItemId, MonetaryValue price) {
        return cartManager.updateCartItemPrice(cartItemId,price);
    }

    @Override
    public CartItem updateCartItem(CartItem cartItem) {
        return cartManager.updateCartItem(cartItem);
    }

    @Override
    public CurrentUserBtRef getCartByPassthroughItemInCart(DueOut dueOut) {
        return cartManager.getCartByPassthroughItemInCart(dueOut);
    }

    @Override
    public CurrentUserBtRef getUserFromReplenishmentItemInCart(ReplenishmentRecord replenishmentRecord) {
        return cartManager.getUserFromReplenishmentItemInCart(replenishmentRecord);
    }

    @Override
    public List<AdviceCode> getAdviceCodes() {
        return cartManager.getAdviceCodes();
    }

    @Override
    public List<DemandCode> getDemandCodes() {
        return cartManager.getDemandCodes();
    }

    @Override
    public List<SignalCode> getSignalCodes() {
        return cartManager.getSignalCodes();
    }

    @Override
    public List<MediaStatusCode> getMediaStatusCodes() {
        return cartManager.getMediaStatusCodes();
    }

    @Override
    public List<PriorityCode> getPriorityCodesByDesignator(String designator) {
        return cartManager.getPriorityCodesByDesignator(designator);
    }

    @Override
    public List<DistributionCode> getDistributionCodes(){
        return cartManager.getDistributionCodes();
    }

    @Override
    public CartDTO saveAssignedUserToCart(String sellerId, String buyerId, CurrentUserBtRef assignedUserRef, String application){
        return cartManager.saveAssignedUserToCart(sellerId, buyerId, assignedUserRef, application);
    }

    @Override
    public boolean isReplenishmentRecordInCart(String itemLocationId) {
        return cartManager.isReplenishmentRecordInCart(itemLocationId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        cartManager.processDataReferenceUpdate(dataReferenceUpdate);
    }

    public Integer deleteCartItemsForAssemblages(List<String> assemblageIds) {
        return cartManager.deleteCartItemsForAssemblages(assemblageIds);
    }
}
