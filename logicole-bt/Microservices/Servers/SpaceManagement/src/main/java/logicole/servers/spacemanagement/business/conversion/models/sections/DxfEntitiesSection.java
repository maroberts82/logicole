package logicole.servers.spacemanagement.business.conversion.models.sections;

import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DxfEntitiesSection {
    public List<DxfEntity> entities;
    public Map<String, DxfEntity> entityLookup;
    public Map<String, List<DxfEntity>> layerLookup;
    public List<String> textLayers;
    public List<String> attDefLayers;

    public DxfEntitiesSection() {
        entities = new ArrayList<>();
        entityLookup = new HashMap<>();
        layerLookup = new HashMap<>();
        textLayers = new ArrayList<>();
        attDefLayers = new ArrayList<>();
    }
}
