package logicole.gateway.services.dmlss;

import java.util.Arrays;
import java.util.concurrent.ScheduledFuture;

public enum EDmlssFunctionDefinition {
    CRITICAL_ITEM_INVENTORY_PULL("Critical Item Inventory Pull", "5eb81d7a3e9b62bd909a92f2"),
    EQUIPMENT_RECORD_PULL("Equipment Record Pull", "5ed3c1d24367f4747aa5086c"),
    EHR_CUSTOMER_PULL("EHR Customer Pull", "62388e2848f33dc90ac82c94"),
    NER_CUSTODIAN_PULL("NER Custodian Pull", "62388e3948f33dc90ac82c9a");

    public final String id;
    public final String displayText;
    public final DmlssFunctionRuntime runtime = new DmlssFunctionRuntime();

    EDmlssFunctionDefinition(String displayText, String id) {
        this.displayText = displayText;
        this.id = id;
    }

    public static EDmlssFunctionDefinition getById(String functionId) {
        return Arrays.stream(EDmlssFunctionDefinition.values()).filter(definition->definition.id.equals(functionId)).findFirst().orElse(null);
    }

    public static class DmlssFunctionRuntime {
        public ScheduledFuture<?> scheduledFuture;
    }
}


