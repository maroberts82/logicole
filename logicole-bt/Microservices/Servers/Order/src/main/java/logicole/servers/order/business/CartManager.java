package logicole.servers.order.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.inventory.ReplenishmentRecord;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.cart.*;
import logicole.common.datamodels.order.order.OrderInformation;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.order.order.OrderItem;
import logicole.common.datamodels.order.order.OrderItemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.order.dao.*;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class CartManager extends BaseManager {
    @Inject
    private CartDao cartDao;
    @Inject
    private BuyerManager buyerManager;
    @Inject
    private AdviceCodeDao adviceCodeDao;
    @Inject
    private DemandCodeDao demandCodeDao;
    @Inject
    private SignalCodeDao signalCodeDao;
    @Inject
    private MediaStatusCodeDao mediaStatusCodeDao;
    @Inject
    private PriorityCodeDao priorityCodeDao;
    @Inject
    private DistributionCodeDao distributionCodeDao;

    public CartDTO convertToCartDTO(List<CartItem> cartItems) {
        CartDTO cartDTO = new CartDTO();
        if (Objects.nonNull(cartItems) && !cartItems.isEmpty()) {
            Integer buyerStart = 0;
            //ToDo: sellerIdentifier below was replaced with sellerName in 3.0.0.  We must replace all seller references with a sellerRef at some point
            //ToDo: for now, assuming sellerName is unique

            // ToDo: in 3.0.0, when the transition from offer to customerItemSourcing is complete, the else below can be removed.
            if (cartItems.get(0).catalogPurchase.catalog != null) {
                List<String> sellerIds = cartItems.stream().map(cartItem -> cartItem.catalogPurchase.catalog.sellerRef.id).distinct().collect(Collectors.toList());
                for (String sellerId : sellerIds) {
                    CartSellerItemsDTO sellerItems = new CartSellerItemsDTO();
                    Integer sellerStart = 0;

                    if (buyerStart == 0) {
                        cartDTO.buyerRef = cartItems.get(0).buyerRef;
                        buyerStart++;
                    }
                    if (sellerStart == 0) {
                        sellerItems.sellerId = sellerId;
                        sellerStart++;
                    }
                    for (CartItem cartItem : cartItems) {
                        //ToDo: sellerIdentifier below was replaced with sellerName in 3.0.0.  We must replace all seller references with a sellerRef at some point
                        //ToDo: for now, assuming sellerName is unique
                        //if (cartItem.offer.sellerIdentifier.equals(sellerId)) {
                        if (cartItem.catalogPurchase.catalog.sellerRef.id.equals(sellerId)) {
                            sellerItems.items.add(cartItem);
                            sellerItems.sellerName = cartItem.catalogPurchase.catalog.sellerRef.sellerName;
                            sellerItems.sellerType = cartItem.catalogPurchase.catalog.sellerRef.sellerType;
                        }
                    }
                    cartDTO.sellerGroups.add(sellerItems);
                }
            } else {
                List<String> sellerIds = cartItems.stream().map(cartItem -> cartItem.catalogPurchase.catalog.sellerRef.id).distinct().collect(Collectors.toList());
                for (String sellerId : sellerIds) {
                    CartSellerItemsDTO sellerItems = new CartSellerItemsDTO();
                    Integer sellerStart = 0;

                    if (buyerStart == 0) {
                        cartDTO.buyerRef = cartItems.get(0).buyerRef;
                        buyerStart++;
                    }
                    if (sellerStart == 0) {
                        sellerItems.sellerId = sellerId;
                        sellerStart++;
                    }
                    for (CartItem cartItem : cartItems) {
                        //ToDo: sellerIdentifier below was replaced with sellerName in 3.0.0.  We must replace all seller references with a sellerRef at some point
                        //ToDo: for now, assuming sellerName is unique
                        //if (cartItem.offer.sellerIdentifier.equals(sellerId)) {
                        if (cartItem.catalogPurchase.catalog.sellerRef.id.equals(sellerId)) {
                            sellerItems.items.add(cartItem);
                            sellerItems.sellerName = cartItem.catalogPurchase.catalog.sellerRef.sellerName;
                            sellerItems.sellerType = cartItem.catalogPurchase.catalog.sellerRef.sellerType;
                        }
                    }
                    cartDTO.sellerGroups.add(sellerItems);
                }
            }
        }
        return cartDTO;

    }

    public CartDTO getCartByBuyerId(String buyerId, String application) {
        CartDTO cartDTO = new CartDTO();
        List<CartItem> cartItems = cartDao.getCartItems(buyerId, application);
        if (Objects.nonNull(cartItems) && !cartItems.isEmpty()) {
            cartDTO = convertToCartDTO(cartItems);
        }
        return cartDTO;
    }

    public List<CartItem> getCartItemsByBuyerId(String buyerId, String application) {
        return cartDao.getCartItems(buyerId, application);
    }

    public CartItem getCartItemByBuyerIdAndCatalogId(String buyerId, String catalogId) {
        return cartDao.getCartItemByBuyerIdAndCatalogId(buyerId, catalogId);
    }

    public CartDTO addCartItemToCart(String buyerId, CartItem cartItem) {
        String application = cartItem.catalogPurchase.assemblageRef != null ? "AM" : "";
        CartDTO cartDTO = new CartDTO();
        CurrentUserBtRef currentUserRef = requestData.getCurrentUserRef();
        BuyerRef buyerRef = buyerManager.getBuyerById(buyerId).getRef();
        List<CartItem> existingCartItems = cartDao.getCartItems(buyerId, application);
        if (Objects.isNull(existingCartItems) || existingCartItems.isEmpty()) {
            cartItem.addedBy = currentUserRef;
            cartItem.buyerRef = buyerRef;
            cartDao.insert(cartItem, true);
        } else {
            boolean itemExists = false;
            for (CartItem existingCartItem : existingCartItems) {
                if (existingCartItem.catalogPurchase.catalog.getId() != null && existingCartItem.catalogPurchase.catalog.getId().equals(cartItem.catalogPurchase.catalog.getId())) {
                    if (existingCartItem.replenishmentRecords.isEmpty() && cartItem.replenishmentRecords.isEmpty()) {
                        itemExists = true;
                        existingCartItem.quantity += cartItem.quantity;
                        existingCartItem.quantityRequested += cartItem.quantityRequested;
                        cartItem = existingCartItem;
                    } else if (existingCartItem.isReplenishmentItem && cartItem.isReplenishmentItem) {
                        int existingReplenishmentCount = existingCartItem.replenishmentRecords.toArray().length;
                        int newReplenishmentCount = cartItem.replenishmentRecords.toArray().length;
                        for (int j = 0; j < existingReplenishmentCount; j++) {
                            ReplenishmentRecord existingReplenishment = existingCartItem.replenishmentRecords.get(j);
                            for (int i = 0; i < newReplenishmentCount; i++) {
                                ReplenishmentRecord newReplenishment = cartItem.replenishmentRecords.get(i);
                                if (existingReplenishment.inventoryRecordId.equals(newReplenishment.inventoryRecordId)) {
                                    itemExists = true;
                                    cartItem = existingCartItem;
                                    if (existingReplenishment.replenishmentLocation.itemLocationIdentifier.equals(newReplenishment.replenishmentLocation.itemLocationIdentifier)) {
                                        cartItem.quantity = newReplenishment.replenishmentLocation.replenishmentQty;
                                        cartItem.quantityRequested = newReplenishment.replenishmentLocation.replenishmentQty;
                                    } else {
                                        cartItem.replenishmentRecords.add(newReplenishment);
                                        cartItem.quantity += newReplenishment.replenishmentLocation.replenishmentQty;
                                        cartItem.quantityRequested += newReplenishment.replenishmentLocation.replenishmentQty;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (itemExists) {
                cartDao.update(cartItem);
            } else {
                cartItem.addedBy = currentUserRef;
                cartItem.buyerRef = buyerRef;
                List<CartItem> sellerCartItems = cartDao.getCartItemsByBuyerAndSellerId(buyerRef.id, cartItem.catalogPurchase.catalog.sellerRef.id, application);
                if (Objects.nonNull(sellerCartItems) && !sellerCartItems.isEmpty()) {
                    CartItem assignedCartItem = sellerCartItems.stream().filter(item -> Objects.nonNull(item.assignedUserRef)).findAny().orElse(null);
                    if (Objects.nonNull(assignedCartItem)) {
                        cartItem.assignedUserRef = assignedCartItem.assignedUserRef;
                    }
                }
                cartDao.insert(cartItem, true);
            }
        }
        existingCartItems = cartDao.getCartItems(buyerId, application);
        if (Objects.nonNull(existingCartItems) && !existingCartItems.isEmpty()) {
            cartDTO = convertToCartDTO(existingCartItems);
        }
        return cartDTO;
    }

    public CurrentUserBtRef getUserFromReplenishmentItemInCart(ReplenishmentRecord replenishmentRecord) {
        List<CartItem> cartItems = cartDao.getCartByReplenishmentItem(replenishmentRecord.inventoryRecordId);
        if (Objects.nonNull(cartItems) && !cartItems.isEmpty()) {
            return cartItems.get(0).addedBy;
        } else return null;
    }

    public CurrentUserBtRef getCartByPassthroughItemInCart(DueOut dueOut) {
        List<CartItem> cartItems = cartDao.getCartByPassthroughItem(dueOut.getId());
        if (Objects.nonNull(cartItems) && !cartItems.isEmpty()) {
            return cartItems.get(0).addedBy;
        } else return null;
    }

    public void removeItemsInCart(List<String> cartItemIds) {
        List<CartItem> cartItems = cartDao.findByIds(cartItemIds);
        if (Objects.nonNull(cartItems)) {
            for (CartItem cartItem : cartItems) {
                cartDao.delete(cartItem, true);
            }
        }
    }

    public CartDTO removeItemFromCart(String buyerId, String cartItemId, String application) {
        CartItem cartItemToRemove = cartDao.findById(cartItemId);
        cartDao.delete(cartItemToRemove, true);
        List<CartItem> cartItems = cartDao.getCartItems(buyerId, application);
        return convertToCartDTO(cartItems);
    }

    public CartItem updateCartItemFund(String cartItemId, String fundNodeId) {
        CartItem cartItemToUpdate = cartDao.findById(cartItemId);
        if (Objects.nonNull(cartItemToUpdate)) {
            cartItemToUpdate.fundingNodeId = fundNodeId;
            cartDao.update(cartItemToUpdate);
        }
        return cartItemToUpdate;
    }

    public CartItem updateCartItemIsNonSubmitOrder(String cartItemId, boolean isNonSubmitOrder) {
        CartItem cartItemToUpdate = cartDao.findById(cartItemId);
        if (Objects.nonNull(cartItemToUpdate)) {
            cartItemToUpdate.isNonSubmitOrder = isNonSubmitOrder;
            cartDao.update(cartItemToUpdate);
        }
        return cartItemToUpdate;
    }

    public CartItem updateCartItemQuantity(String cartItemId, Integer quantity) {
        CartItem cartItemToUpdate = cartDao.findById(cartItemId);
        if (Objects.nonNull(cartItemToUpdate)) {
            cartItemToUpdate.quantity = quantity;
            cartDao.update(cartItemToUpdate);
        }
        return cartItemToUpdate;
    }

    public CartItem updateCartItemPrice(String cartItemId, MonetaryValue cartPrice) {
        CartItem cartItemToUpdate = cartDao.findById(cartItemId);
        if (Objects.nonNull(cartItemToUpdate)) {
            cartItemToUpdate.cartPrice = cartPrice;
            cartDao.update(cartItemToUpdate);
        }
        return cartItemToUpdate;
    }

    public CartItem updateCartItem(CartItem cartItem) {
        cartItem = cartDao.update(cartItem);
        return cartItem;
    }

    public List<AdviceCode> getAdviceCodes() {
        return adviceCodeDao.findAll();
    }

    public List<DemandCode> getDemandCodes() {
        return demandCodeDao.findAll();
    }

    public List<SignalCode> getSignalCodes() {
        return signalCodeDao.findAll();
    }

    public List<MediaStatusCode> getMediaStatusCodes() {
        return mediaStatusCodeDao.findAll();
    }

    public List<PriorityCode> getPriorityCodesByDesignator(String designator) {
        return priorityCodeDao.getPriorityCodesByDesignator(designator);
    }

    public List<DistributionCode> getDistributionCodes(){
        return distributionCodeDao.findAll();
    }

    public CartDTO saveAssignedUserToCart(String sellerId, String buyerId, CurrentUserBtRef assignedUserRef, String application) {
        List<CartItem> cartItems = cartDao.getCartItemsByBuyerAndSellerId(buyerId, sellerId, application);
        for (CartItem cartItem : cartItems) {
            cartItem.assignedUserRef = assignedUserRef;
            cartDao.update(cartItem);
        }
        return getCartByBuyerId(buyerId, application);
    }

    public boolean isReplenishmentRecordInCart(String itemLocationId) {
        return cartDao.isReplenishmentRecordInCart(itemLocationId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "BuyerRef":
                BuyerRef buyerRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), BuyerRef.class);
                cartDao.updateBuyerRef(buyerRef);
                break;

            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                cartDao.updateOrganizationRef(organizationRef);
                cartDao.updateAssemblageRefOrganizationRef(organizationRef);
                break;

            default:
                break;
        }
    }

    public Integer deleteCartItemsForAssemblages(List<String> assemblageIds) {
        return cartDao.deleteCartItemsForAssemblages(assemblageIds);
    }
}
