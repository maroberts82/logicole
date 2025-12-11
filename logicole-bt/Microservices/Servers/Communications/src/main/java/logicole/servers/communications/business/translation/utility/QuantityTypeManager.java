package logicole.servers.communications.business.translation.utility;

import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class QuantityTypeManager extends BaseManager {
    private static HashMap<String, String> quantityTypeLookup;

    static {
        quantityTypeLookup = new HashMap<>();
        quantityTypeLookup.put("H", "A");
        quantityTypeLookup.put("A", "D");
        quantityTypeLookup.put("C", "W");
        quantityTypeLookup.put("D", "X");
    }

    public String getAnsiQuantityTypeByDodQyantityType(String dodQuantityType) {
        if (quantityTypeLookup.containsKey(dodQuantityType)) {
            return quantityTypeLookup.get(dodQuantityType);
        } else {
            return "";
        }
    }

}
