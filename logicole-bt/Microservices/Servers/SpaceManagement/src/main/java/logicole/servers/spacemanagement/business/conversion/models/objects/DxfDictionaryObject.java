package logicole.servers.spacemanagement.business.conversion.models.objects;

import java.util.HashMap;
import java.util.Map;

public class DxfDictionaryObject extends DxfObject {
    public Map<String, DxfDictionaryEntryObject> entryObjects;

    public DxfDictionaryObject() {
        entryObjects = new HashMap<>();
    }
}
