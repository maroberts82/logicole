package logicole.servers.spacemanagement.business.conversion.converters;

import java.util.HashMap;
import java.util.Map;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import logicole.common.general.util.string.StringUtil;
import logicole.servers.spacemanagement.business.conversion.models.DxfToSvgConversionConfiguration;

public class RoomLookupManager {
    private IConversionMessageCallback msgCallback;
    private DxfToSvgConversionConfiguration config;
    private Map<String, Element> layerElementDictionary;
    private Map<String, Element> areaPolylineDictionary;

    public RoomLookupManager(IConversionMessageCallback msgCallback, DxfToSvgConversionConfiguration config,
            HashMap<String, Element> layerElementDictionary) {
        this.msgCallback = msgCallback;
        this.config = config;
        this.layerElementDictionary = layerElementDictionary;
    }

    public void buildRoomLookup() {
        if (!drawingHasLayer(config.polyLineAreaLayerName)) {
            msgCallback.error("Room lookup cannot be built because '" + config.polyLineAreaLayerName
                    + "' layer is missing.");
            return;
        }
        Element roomPolylineElement = layerElementDictionary.get(config.polyLineAreaLayerName);
        NodeList polylines = roomPolylineElement.getChildNodes();

        areaPolylineDictionary = new HashMap<>();
        for (int i = 0; i < polylines.getLength(); i++) {
            Node n = polylines.item(i);
            Element pathElement = (Element) n;
            String pathId = pathElement.getAttribute("id");
            String roomName = pathElement.getAttribute(config.roomNameAttributeName);
            if (!StringUtil.isBlankOrNull(roomName)) {
                areaPolylineDictionary.put(pathId, pathElement);
            }
        }
    }

    public String getRoomNameForDxfHandle(String handle) {
        String roomName = "N/A";
        String id = DxfToSvgUtility.getDictionaryKeyForName(handle);
        if (areaPolylineDictionary.containsKey(id)) {
            Element e = areaPolylineDictionary.get(id);
            roomName = e.getAttribute(config.roomNameAttributeName);
        }
        return roomName;
    }

    public String getRoomNumberForDxfHandle(String handle) {
        String roomNumber = "N/A";
        String id = DxfToSvgUtility.getDictionaryKeyForName(handle);
        if (areaPolylineDictionary.containsKey(id)) {
            Element e = areaPolylineDictionary.get(id);
            roomNumber = e.getAttribute(config.roomNumberAttributeName);
        }
        return roomNumber;
    }

    protected boolean drawingHasLayer(String layerName) {
        return layerElementDictionary.containsKey(layerName);
    }
}
