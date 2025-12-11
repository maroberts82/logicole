package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;

import java.util.ArrayList;
import java.util.List;

public class DxfOtherEntity extends DxfEntity {
    public List<DxfGroup> groups;

    public DxfOtherEntity() {
        this.groups = new ArrayList<>();
    }

    public String toString() {
        return "{ entityType=" + this.entityType + " }";
    }
}
