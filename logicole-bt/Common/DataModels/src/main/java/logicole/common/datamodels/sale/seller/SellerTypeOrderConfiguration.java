package logicole.common.datamodels.sale.seller;

import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

public class SellerTypeOrderConfiguration extends PersistedEntity {
    public SellerTypeRef sellerTypeRef;
    public boolean canAcceptPurchaseCard = false;
    public boolean canDoANonSubmitOrder = false;
    public boolean canEnterShippingCost = false;
    public boolean electronicInterfaceInformation = false;
    public boolean electronicInterfaceInformationPerBuyer = false;
    public boolean hasAccountNumberWithBuyer = false;
    public boolean needCustomerContract = false;
    public boolean requirePurchaseCard = false;
    public boolean shippingAddressRequired = false;
    public boolean showSocioEconomicIndicators = true;
    public boolean showFreeOnBoardIndicator = true;
    public boolean assignCallNumberToOrders = false;
    public List<String> orderSubmissionFormType = new ArrayList<>();
    public List<String> printSubmissionFormType = new ArrayList<>();
    public String printSubmissionFormDefault = "";
    public boolean allowManualAssignmentOfCallNumbers = false;
    public boolean canAllowDelayedDeliveryOrders = false;
    public boolean allowCartPriceChange = false;
    public boolean canAllowHoldingOrders = false;
    public boolean canAllowEmergencyOrders = false;
    public boolean showDunsNumberIndicator = true;
    public boolean showMinimumMaximumOrderValueIndicator = true;
    public boolean canAddConfigurableOptionsToOrder = false;
    public boolean assignVendorReferenceNumber = false;
    public boolean showTewlsIndicator = false;
    public boolean canAllowFreeBuy = false;
    public boolean hasUserAccountNumber = false;
    public boolean hasSupplementalAddress = false;
    public boolean hasVendorIdentification = false;
    public boolean hasOverShipmentAmount = false;
    public boolean hasDiscountTerms = false;
    public boolean hasUniqueEntityIdentifier = false;
    public boolean hasVendorContract = false;
    public boolean hasDoDAAC = false;
    public boolean remitToAddressRequired = false;
    public boolean isPurchaseTypeOrder = false;
    public boolean canUpdateOrderDeliveryLocation = false;
    public boolean allowNonReimbursableOrderOption = false;
    public boolean showRoutingIdentifierCode = false;
    public boolean allowDueinQuantityChange = false;
    public boolean allowDueinPriceChange = false;
    public boolean canReviewOrdersForAcceptance = false;
    public boolean canSendOrdersToDmlss = false;
}
