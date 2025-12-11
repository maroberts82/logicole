package logicole.servers.spacemanagement.business.conversion.models.sections;

import logicole.servers.spacemanagement.business.conversion.models.objects.DxfDictionaryEntryObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DxfObjectsSection {
    public List<DxfObject> objects;
    public Map<String, DxfDictionaryEntryObject> entryLookup;

    public DxfObjectsSection() {
        objects = new ArrayList<>();
        entryLookup = new HashMap<>();
    }
}
