package logicole.servers.spacemanagement.business.conversion.models.objects;

import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;

import java.util.ArrayList;
import java.util.List;

public class DxfOtherObject extends DxfObject  {
    public List<DxfGroup> groups;

    public DxfOtherObject() {
        groups = new ArrayList<>();
    }
}
