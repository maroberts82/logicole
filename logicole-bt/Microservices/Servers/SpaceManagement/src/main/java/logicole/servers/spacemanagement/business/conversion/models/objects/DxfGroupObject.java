package logicole.servers.spacemanagement.business.conversion.models.objects;

import java.util.ArrayList;
import java.util.List;

public class DxfGroupObject extends DxfObject {
    public String groupDescription;
    public String dictionaryHandle;
    public String ownerObjectHandle;
    public int unnamedFlag;
    public int selectabilityFlag;
    public List<String> groupEntityHandles;

    public DxfGroupObject() {
        groupEntityHandles = new ArrayList<>();
    }
}
