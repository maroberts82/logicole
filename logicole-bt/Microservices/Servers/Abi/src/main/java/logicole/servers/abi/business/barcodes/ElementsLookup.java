package logicole.servers.abi.business.barcodes;

import java.util.HashMap;

public abstract class ElementsLookup {
    protected HashMap<String, LengthDataType> elements;

    protected ElementsLookup() {
        elements = new HashMap();
    }

    public boolean containsAppId(String appId) {
        return elements.containsKey(appId);
    }

    public int getLengthForAppId(String appId) {
        int length = -1;

        if (this.containsAppId(appId)) {
            LengthDataType ldt = elements.get(appId);
            if (ldt != null) {
                length = ldt.getLength();
            }
        }
        return length;
    }

    public int getMinLengthForAppId(String appId) {
        int length = -1;

        if (this.containsAppId(appId)) {
            LengthDataType ldt = elements.get(appId);
            if (ldt != null) {
                length = ldt.getMinLength();
            }
        }
        return length;
    }
}
