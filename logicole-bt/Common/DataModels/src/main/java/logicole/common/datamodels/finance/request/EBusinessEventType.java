package logicole.common.datamodels.finance.request;

import com.fasterxml.jackson.annotation.JsonValue;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

import java.util.Arrays;
import java.util.Optional;

public enum EBusinessEventType {
    ADJUST_FUND_TARGET("AdjustFundTarget", "Adjust Fund Target", "ADP"),
    BACKORDER_RELEASE_ISSUE_SALE("BackorderReleaseProcessed","Backorder Release Processed", "BRS"),
    BOOK_ADJUSTMENT("BookAdjustment", "Book Adjustment"),
    CHANGE_STRAT_STATE("ChangeStratState", "Change Strat State"),
    CHANGE_STRAT_TYPE("ChangeStratType", "Change Strat Type"),
    COMMERCIAL_RETURN_LOSS("CommercialReturnLoss", "Commercial Return Loss", "CRL"),
    COMMODITY_CLASS_CHANGE("CommodityClassChange", "Commodity Class Change", "CCZ"),
    COMMODITY_CODE_CHANGE("CommodityCodeChange", "Commodity Code Change"),
    DESTRUCTION_LOSS("DestructionLoss", "Destruction Loss", "DDL"),
    DUE_IN_DECREASE_DUE_TO_CANCELLATION("DueInDecreaseDueToCancellation", "Due-In Decrease Due to Cancellation", "DQC"),
    DUE_IN_PRICE_CHANGE("DueInPriceChange", "Due-In Price Change", "PDI"),
    DUE_IN_QUANTITY_INCREASE("DueInQuantityIncrease", "Due-In Quantity Increase", "DQI"),
    DUE_IN_ESTABLISH("EstablishDueIn", "Establish Due-In", "ESD"),
    DUE_OUT_BACKORDER("DueOutBackorder", "Due-Out (Backorder)", "IOU"),
    DUE_OUT_CANCELLATION("DueOutCancellation", "Due-Out Cancellation", "IOC"),
    DUE_OUT_INCREASE("DueOutIncrease", "Due-Out Increase", "IOI"),
    DUE_OUT_PRICE_CHANGE("DueOutPriceChange", "Due-Out Price Change", "PDO"),
    EQUIPMENT_CATALOG_CHANGE("EquipmentCatalogChange", "Equipment Catalog Change", "MTZ"),
    EQUIPMENT_ORDER("EquipmentOrder", "Equipment Order"),
    EQUIPMENT_ORDER_ITEMS_UPDATE("EquipmentOrderItemsUpdate", "Equipment Order Items Update"),
    EQUIPMENT_RECEIPT("EquipmentReceipt", "Equipment Receipt"),
//    ESTABLISH_DUE_IN("NewOrder", "Establish Due-In", "ESD"),
    ESTABLISH_FUNDS("EstablishFunds", "Establish Funds", "ESP"),
    FM_RECEIVE_FUNDS_INCREASE("FMReceiveFundsIncrease", "FM Receive Requirement Funds Increase"),
    FM_RECEIVE_FUNDS_DECREASE("FMReceiveFundsDecrease", "FM Receive Requirement Funds Decrease"),
    FM_RECEIVE_PROJECT_FUNDS_INCREASE("FMReceiveProjectFundsIncrease", "FM Receive Project Funds Increase"),
    FM_RECEIVE_PROJECT_FUNDS_DECREASE("FMReceiveProjectFundsDecrease", "FM Receive Project Funds Decrease"),
    FM_CONTRACT_AWARD("FMContractAward", "FM Contract Award"),
    FM_CONTRACT_MOD_INCREASE("FMContractModIncrease", "FM Contract Mod Increase"),
    FM_CONTRACT_MOD_DECREASE("FMContractModDecrease", "FM Contract Mod Decrease"),
    FM_WORK_ORDER_ESTIMATE_INCREASE("FMWorkOrderEstimateIncrease", "FM Work Order Estimate Increase"),
    FM_WORK_ORDER_ESTIMATE_DECREASE("FMWorkOrderEstimateDecrease", "FM Work Order Estimate Decrease"),
    FM_WORK_ORDER_ACTUAL_INCREASE("FMWorkOrderActualIncrease", "FM Work Order Actual Increase"),
    FM_WORK_ORDER_ACTUAL_DECREASE("FMWorkOrderActualDecrease", "FM Work Order Actual Decrease"),
    FM_WORK_ORDER_REWORK_INCREASE("FMWorkOrderReworkIncrease", "FM Work Order Rework Increase"),
    FM_WORK_ORDER_REWORK_DECREASE("FMWorkOrderReworkDecrease", "FM Work Order Rework Decrease"),
    GAIN("Gain", "Gain"),
    INVENTORY_GAIN("InventoryGain", "Inventory Gain", "IAG"),
    INVENTORY_LOSS("InventoryLoss", "Inventory Loss", "IAL"),
    //INVENTORY_RECORD_UPDATE("InventoryRecord", "Inventory Record Update"),
    INVENTORY_TRANSFER_GAIN("InventoryTransferGain", "Inventory Transfer Gain", "ITG"),
    INVENTORY_TRANSFER_LOSS("InventoryTransferLoss", "Inventory Transfer Loss", "ITL"),
    ISSUE_NON_ROUTINE("IssueNonRoutine", "Issue Non Routine", "INR"),
    ISSUE_SALE("IssueProcessed", "Issue Processed", "ISS"),
    ISSUE_USED("IssueUsed", "Issue Used", "ISU"),
    ITEM_ID_CHANGE("ItemIdChange", "Item ID Change", "SPZ"),
    LOSS("Loss", "Loss"),
    MANAGE_RETURN_AUTHORIZATION("ManageReturnAuthorization", "Manage Return Authorization", "MRA"),
    MISCELLANEOUS_GAIN("MiscellaneousGain", "Miscellaneous Gain", "MSG"),
    MISCELLANEOUS_LOSS("MiscellaneousLoss", "Miscellaneous Loss", "MSL"),
    NEW_ORDER("NewOrder", "New Order"),
    ORDER_ITEMS_UPDATE("OrderItemsUpdate", "Order Items Update"),
    PRICE_CHANGE("PriceChange", "Price Change", "PCZ"),
    PURCHASE_CARD_ADJUSTMENT("PurchaseCardAdjustment", "Purchase Card Adjustment", "PCA"),
    PURCHASE_CARD_RECON("PurchaseCardRecon", "Purchase Card Reconciliation"),
    RECEIPT("Receipt", "Receipt", "RRD"),
    RECEIPT_DISCREPANCY("ReceiptDiscrepancy", "Receipt Discrepancy"),
    RECEIPT_NON_ROUTINE("ReceiptNonRoutine", "Receipt Non-Routine", "RNR"),
    RECEIPT_NOT_DUE_IN("ReceiptNotDueIn", "Receipt Not Due-In", "RND"),
    RECEIPT_QUANTITY_INCREASE("ReceiptQuantityIncrease", "Receipt Quantity Increase"),
    RETURN("Return", "Return"),
    SALE("Sale", "Sale"),
    SHIPMENT_DISCREPANCY_GAIN("ShipmentDiscrepancyGain", "Shipment Discrepancy Gain", "SDG"),
    SHIPMENT_DISCREPANCY_LOSS("ShipmentDiscrepancyLoss", "Shipment Discrepancy Loss", "SDL"),
    SHIPMENT_GAIN("ShipmentGain", "Shipment Gain", "SHG"),
    SHIPMENT_LOSS("ShipmentLoss", "Shipment Loss", "SHL"),
    TRANSFER("Transfer", "Transfer"),
    TURN_IN_GAIN("TurnInGain", "Turn In Gain", "TIG"),
    TURN_IN_LOSS("TurnInLoss", "Turn In Loss", "TIL"),
    UNIT_OF_ISSUE_CHANGE("UnitOfIssueChange", "Unit Of Issue Change", "UIZ"),
    UPDATE_ROLES("UpdateRoles", "Update Roles"),
    NEW_DUEIN("NewDuein", "New Duein", "ESD"),
    NEW_DUEOUT("NewDueOut", "New DueOut", "IOU");

    public final String matchText;
    public final String displayText;
    public final String legacyCode;

    EBusinessEventType(String matchText, String displayText) {
        this.matchText = matchText;
        this.displayText = displayText;
        this.legacyCode = "";
    }

    EBusinessEventType(String matchText, String displayText, String legacyCode) {
        this.matchText = matchText;
        this.displayText = displayText;
        this.legacyCode = legacyCode;
    }

    @JsonValue
    public String getJsonValue() {
        return this.displayText;
    }

    public static EBusinessEventType fromString(String legacyCode) {
        for (EBusinessEventType eventType : EBusinessEventType.values()) {
            if (!StringUtil.isBlankOrNull(eventType.legacyCode)
                    && eventType.legacyCode.equalsIgnoreCase(legacyCode)) {
                return eventType;
            }
        }
        throw new ApplicationException("No constant with text " + legacyCode + " found");
    }

    public static EBusinessEventType fromName(String name) {
        Optional<EBusinessEventType> optional = Arrays.stream(values()).filter(val -> val.name().equals(name)).findFirst();
        if (optional.isEmpty()) {
            throw new ApplicationException("Enumeration value not found - " + name);
        }
        return optional.get();
    }

}
