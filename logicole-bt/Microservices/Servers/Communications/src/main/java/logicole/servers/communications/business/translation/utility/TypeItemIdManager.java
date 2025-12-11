package logicole.servers.communications.business.translation.utility;

import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class TypeItemIdManager extends BaseManager {
    private static HashMap<String, String> typeItemIdLookup;

    // TODO: Put this into Mongo
    static {
        // <entry from="HIBCC" to="HI"/>
        // <entry from="ISBN" to="IB"/>
        // <entry from="MFG/PN" to="VP"/>
        // <entry from="NDC" to="N4"/>
        // <entry from="NSN" to="VP"/>
        // <entry from="UCC/EA" to="UK"/>
        // <entry from="UPN" to="UX"/>
        // <entry from="VCN" to="VC"/>
        // <entry from="GTIN" to="UK"/>
        typeItemIdLookup = new HashMap<>();
        typeItemIdLookup.put("HIBCC", "HI");
        typeItemIdLookup.put("ISBN", "IB");
        typeItemIdLookup.put("MFG/PN", "VP");
        typeItemIdLookup.put("NDC", "N4");
        typeItemIdLookup.put("NSN", "VP");
        typeItemIdLookup.put("UCC/EA", "UK");
        typeItemIdLookup.put("UPN", "UX");
        typeItemIdLookup.put("VCN", "VC");
        typeItemIdLookup.put("GTIN", "UK");
    }

    public String getAnsiTypeItemIdByDodTypeItemId(String dodTypeItemId) {
        if (typeItemIdLookup.containsKey(dodTypeItemId)) {
            return typeItemIdLookup.get(dodTypeItemId);
        } else {
            return dodTypeItemId;
        }
    }
}

// <entry from="HIBCC" to="HI"/>
// <entry from="ISBN" to="IB"/>
// <entry from="MFG/PN" to="VP"/>
// <entry from="NDC" to="N4"/>
// <entry from="NSN" to="VP"/>
// <entry from="UCC/EA" to="UK"/>
// <entry from="UPN" to="UX"/>
// <entry from="VCN" to="VC"/>
// <entry from="GTIN" to="UK"/>





