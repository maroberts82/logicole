package logicole.common.datamodels.general;

import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.inventory.InventorySystemRef;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.user.RoleRef;

import java.util.ArrayList;
import java.util.List;

public enum EHDataType {
    // TODO update these to correct classes / names
    ACCESS(RoleRef.class, "Access"),
    CATALOG(SellerRef.class, "Seller Catalog"),
    FINANCE(FinancialSystemRef.class, "Financial System"),
    INVENTORY(InventorySystemRef.class, "Inventory System"),
    MAINTENANCE(MaintenanceProcedureRef.class, "Maintenance Procedure");

    public final String displayText;
    public final Class clazz;

    private static final List<HDataType> valueList = new ArrayList<>();

    EHDataType(Class clazz, String displayText) {
        this.displayText = displayText;
        this.clazz = clazz;
    }

    public static List<HDataType> getValueList() {
        if (valueList.isEmpty()) {
            for (EHDataType value : values()) {
                HDataType hDataType = new HDataType(value.displayText, value.toString());
                valueList.add(hDataType);
            }

        }
        return valueList;
    }
}
