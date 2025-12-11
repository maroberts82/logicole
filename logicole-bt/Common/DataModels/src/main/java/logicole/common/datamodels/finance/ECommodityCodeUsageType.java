package logicole.common.datamodels.finance;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public enum ECommodityCodeUsageType {
    LOG("Logistics"),
    FM("Facility Management"),
    MM("Material Management"),
    OP("Capital Equipment/Other Procurement");

    public final String value;

    private static final Map<String, ECommodityCodeUsageType> ENUM_MAP;

    ECommodityCodeUsageType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getJsonValue() {
        return this.value;
    }

    static {
        Map<String,ECommodityCodeUsageType> map = new HashMap<>();
        for (ECommodityCodeUsageType usageType : ECommodityCodeUsageType.values()) {
            map.put(usageType.getJsonValue().toLowerCase(), usageType);
        }
        ENUM_MAP = Collections.unmodifiableMap(map);
    }

    public static ECommodityCodeUsageType fromString(String name) {
        return ENUM_MAP.get(name.toLowerCase());
    }

    @Override
    public String toString() {
        return this.getJsonValue();
    }
}
