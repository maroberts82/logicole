package logicole.servers.spacemanagement.business.conversion.models;

import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;

import java.util.ArrayList;
import java.util.List;

public class DxfBlock {
    public List<DxfEntity> entities;

    public String name;
    public String name2;
    public String description;
    public String layerMarker;
    public String blockMarker;
    public String xRefPath;
    public String handle;
    public String layer;
    public DxfVertex position;
    public Boolean paperSpace;
    public Object blockType;
    public String ownerHandle;

    public DxfBlock() {
        this.entities = new ArrayList<>();
    }
}
