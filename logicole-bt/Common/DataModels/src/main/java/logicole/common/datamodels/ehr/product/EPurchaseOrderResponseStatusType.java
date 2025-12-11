package logicole.common.datamodels.ehr.product;

public enum EPurchaseOrderResponseStatusType {
    ACCEPTED,
    REJECTED_MISSING_OR_UNKNOWN_DODAAC,
    REJECTED_INVALID_PURCHASE_ORDER_STRUCTURE,
    REJECTED_MISSING_OR_UNKNOWN_CUSTOMER_ACCOUNT_ID,
    REJECTED_PO_NUMBER_IS_NOT_UNIQUE,
}
