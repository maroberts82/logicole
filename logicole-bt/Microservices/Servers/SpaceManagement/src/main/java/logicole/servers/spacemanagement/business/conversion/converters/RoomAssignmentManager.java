package logicole.servers.spacemanagement.business.conversion.converters;

import logicole.common.general.util.string.StringUtil;
import logicole.servers.spacemanagement.business.conversion.converters.text.TextAttributes;
import logicole.servers.spacemanagement.business.conversion.converters.text.TextConversionUtility;
import logicole.servers.spacemanagement.business.conversion.models.*;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfText;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfDictionaryEntryObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfGroupObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.awt.Graphics;
import java.awt.geom.*;
import java.util.*;

public class RoomAssignmentManager {
    private IConversionMessageCallback msgCallback;
    private DxfToSvgConversionConfiguration config;
    private Map<String, Element> layerElementDictionary;
    private List<GroupEntities> groupEntities;
    private DxfDocument dxfDoc;
    private int counter = 0;

    public static final String ROOM_NAME_NUMBER_SEPARATOR = ";";

    public RoomAssignmentManager(DxfDocument dxfDoc, IConversionMessageCallback msgCallback,
            DxfToSvgConversionConfiguration config, Map<String, Element> layerElementDictionary) {
        this.dxfDoc = dxfDoc;
        this.msgCallback = msgCallback;
        this.config = config;
        this.layerElementDictionary = layerElementDictionary;
        this.groupEntities = buildGroupEntitiesList();
    }

    public void assignRoomNamesAndNumbers() {
        msgCallback.information("  Assigning room names and numbers.");
        checkForMissingLayers(msgCallback, config);
        if (!drawingHasLayer(config.polyLineAreaLayerName)) {
            msgCallback.error("Room names and numbers cannot be assigned because '" + config.polyLineAreaLayerName
                    + "' layer is missing.");
            return;
        }

        ArrayList<String> assignedRoomNamesList = new ArrayList<>();
        ArrayList<String> assignedRoomNumbersList = new ArrayList<>();

        if (!groupEntities.isEmpty()) {
            msgCallback.information("Processing " + groupEntities.size() + " Groups.");
            for (GroupEntities ge : groupEntities) {
                msgCallback.information("    Processing Group " + formatGroupName(ge) + "\r\n" +
                                        "      Room Name: " + formatTextEntityInfo(ge.roomNameEntity) +
                                        ",\r\n" +
                                        "      Room Number: " + formatTextEntityInfo(ge.roomNumberEntity) +
                                        ",\r\n" +
                                        "      Polyline: " + formatTextEntityInfo(ge.areaLineEntity));
                populateSvgAttributesFromGroupEntity(ge, config, assignedRoomNamesList, assignedRoomNumbersList);
            }
        } else {
            msgCallback.information("No Entity groups were found.");
        }

        for (String layerName : config.roomNumberLayerNamesList) {
            if (drawingHasLayer(layerName)) {
                msgCallback.information("Processing Room Numbers from layer " + layerName);
                populateSvgAttributeFromDxfText(layerName, config.roomNumberAttributeName, true,
                        assignedRoomNumbersList);
            } else {
                msgCallback.information("Room Number Layer " + layerName + " does not exist.");
            }
        }

        for (String layerName : config.roomNameLayerNamesList) {
            if (drawingHasLayer(layerName)) {
                msgCallback.information("Processing Room Names from layer " + layerName);
                populateSvgAttributeFromDxfText(layerName, config.roomNameAttributeName, false, assignedRoomNamesList);
            } else {
                msgCallback.information("Room Name Layer " + layerName + " does not exist.");
            }
        }

        checkForEmptyLayers();
        reportRoomsWithMultipleNamesAndNumbers();
    }

    protected String formatGroupName(GroupEntities groupEntities) {
        StringBuilder sb = new StringBuilder();
        sb.append("{ Name='");
        sb.append(groupEntities.groupName);
        sb.append("', Description='");
        sb.append(groupEntities.groupDescription);
        sb.append("', Handle='");
        sb.append(groupEntities.groupObjectHandle);
        sb.append("' }");
        return sb.toString();
    }

    protected String formatTextEntityInfo(DxfEntity entity) {
        StringBuilder sb = new StringBuilder();
        sb.append("{ Layer='");
        sb.append(entity.layerName);
        sb.append("', Polyline handle='");
        sb.append(entity.handle);
        sb.append("' }");
        return sb.toString();
    }

    protected String formatTextEntityInfo(DxfText textEntity) {
        StringBuilder sb = new StringBuilder();
        sb.append("{ Value='");
        sb.append(textEntity.value);
        sb.append("', Layer='");
        sb.append(textEntity.layerName);
        sb.append("', Handle='");
        sb.append(textEntity.handle);
        sb.append("' }");
        return sb.toString();
    }

    protected void populateSvgAttributesFromGroupEntity(GroupEntities ge, DxfToSvgConversionConfiguration config,
            List<String> assignedRoomNamesList, List<String> assignedRoomNumbersList) {
        Element roomPolylineElement = layerElementDictionary.get(config.polyLineAreaLayerName);
        String polyLineId = DxfToSvgUtility.getDictionaryKeyForName(ge.areaLineEntity.handle);

        NodeList polylines = roomPolylineElement.getChildNodes();

        for (int i = 0; i < polylines.getLength(); i++) {
            Node n = polylines.item(i);
            Element pathElement = (Element) n;
            String pathId = pathElement.getAttribute("id");
            if ((pathId != null) && (pathEquals(pathId, polyLineId))) {
                pathElement.setAttribute("data-logicole-group-id", ge.groupObjectHandle);
                if ((ge.roomNameEntity != null) && (ge.roomNameEntity.handle != null)) {
                    String id = DxfToSvgUtility.getDictionaryKeyForName(ge.roomNameEntity.handle);
                    pathElement.setAttribute(config.roomNameAttributeName, getRoomNameText(id));
                    assignedRoomNamesList.add(id);
                }

                if ((ge.roomNumberEntity != null) && (ge.roomNumberEntity.handle != null)) {
                    String id = DxfToSvgUtility.getDictionaryKeyForName(ge.roomNumberEntity.handle);
                    pathElement.setAttribute(config.roomNumberAttributeName, getRoomNumberText(id));
                    assignedRoomNumbersList.add(id);
                }
                break;
            }
        }
    }

    protected boolean pathEquals(String pathId, String handle) {
        String handleId = DxfToSvgUtility.getDictionaryKeyForName(handle);
        return pathId.equalsIgnoreCase(handleId);
    }

    protected void checkForMissingLayers(IConversionMessageCallback msgCallback,
            DxfToSvgConversionConfiguration config) {
        msgCallback.information(formatLayerMessage("Poly Line Area", config.polyLineAreaLayerName));

        if (!drawingHasLayer(config.polyLineAreaLayerName)) {
            msgCallback.error("Drawing does not contain Poly Line Area Layer Name: " + config.polyLineAreaLayerName);
            msgCallback.error("Room Information cannot be calculated.");
        }
        boolean foundLayer = false;
        for (String layerName : config.roomNumberLayerNamesList) {
            msgCallback.information(formatLayerMessage("Room Number", layerName));
            if (drawingHasLayer(layerName)) {
                foundLayer = true;
            }
        }
        if (!foundLayer) {
            msgCallback.error("Drawing does not contain any of the following expected room number layers: "
                    + String.join(", ", config.roomNumberLayerNamesList));
            msgCallback.error("Room Number mapping cannot be performed. Check discrepancy report for details.");
        }

        foundLayer = false;
        for (String layerName : config.roomNameLayerNamesList) {
            msgCallback.information(formatLayerMessage("Room Name", layerName));
            if (drawingHasLayer(layerName)) {
                foundLayer = true;
            }
        }
        if (!foundLayer) {
            msgCallback.error("Drawing does not contain any of the following expected room name layers: "
                    + String.join(", ", config.roomNameLayerNamesList));
            msgCallback.error("Room Name mapping cannot be performed.");
        }
    }

    protected String formatLayerMessage(String layerDesc, String layerName) {
        return "Drawing contains " + layerDesc + " layer '" + layerName + "': " + 
            (drawingHasLayer(layerName) ? "YES" : "NO");
    }

    protected void populateSvgAttributeFromDxfText(String dxfTextLayer, String svgAttributeName,
            boolean reportDuplicates, List<String> assignedValuesList) {
        if (!this.dxfDoc.entitiesSection.layerLookup.containsKey(dxfTextLayer)) {
            return;
        }
        List<DxfText> textEntities = buildTextEntitiesList(dxfTextLayer);

        HashMap<String, List<String>> resolvedAttributeDictionary = new HashMap<>();
        if (drawingHasLayer(config.polyLineAreaLayerName)) {
            associateTextWithPolyline(textEntities, resolvedAttributeDictionary, assignedValuesList, svgAttributeName);
        }

        if (reportDuplicates) {
            reportDuplicateRoomAssignments(dxfTextLayer, svgAttributeName, resolvedAttributeDictionary);
        }
    }

    protected void associateTextWithPolyline(List<DxfText> textEntities,
            HashMap<String, List<String>> resolvedAttributeDictionary, List<String> assignedValuesList,
            String svgAttributeName) {
        if (Objects.isNull(textEntities)) {
            return;
        }
        List<DxfEntity> entities = this.dxfDoc.entitiesSection.layerLookup.get(config.polyLineAreaLayerName);
        if (Objects.isNull(entities)) {
            return;
        }
        Map<String, Element> layerElementsMap = buildLayerElementsMap(config.polyLineAreaLayerName);
        Graphics g = DxfToSvgUtility.getGraphics();
        for (DxfEntity entity : entities) {
            Area polyLineArea = EntityAreaUtility.getAreaGeometryForEntity(entity);
            if (Objects.isNull(polyLineArea)) {
                continue;
            }
            // TODO: Remove this once I figure out how to handle elliptical parts
            // of areas - used to determine if text or other polyline is inside a
            // polyline
            // switch(entity.handle) {
            // case "419C":
            // case "417C":
            // case "42BF":
            // case "43EC":
            // String pathKey = DxfToSvgUtility.getDictionaryKeyForName(entity.handle);
            // Element pathElement = layerElementsMap.get(pathKey);
            // showBoundingBox(polyLineArea, pathElement);
            // break;
            // default:
            // break;
            // }
            for (DxfText textEntity : textEntities) {
                String textValue = textEntity.value;
                String svgId = DxfToSvgUtility.getDictionaryKeyForName(textEntity.handle);
                if (listContainsString(assignedValuesList, svgId)) {
                    continue;
                }
                resolvedAttributeDictionary.computeIfAbsent(textValue, key -> new ArrayList<>());
                TextAttributes ta = TextConversionUtility.getTextAttributes(textEntity);
                Rectangle2D.Double bbox = DxfToSvgUtility.getTextStringBoundingBox(g, textEntity.value,
                        ta.getFontSize());
                bbox = DxfToSvgUtility.setOriginForBoundingBox(bbox, textEntity, ta);
                if (polyLineArea.contains(bbox.x, bbox.y)) {
                    String areaKey = DxfToSvgUtility.getDictionaryKeyForName(entity.handle);
                    Element pathElement = layerElementsMap.get(areaKey);
                    if (Objects.nonNull(pathElement)) {

                        String pathId = pathElement.getAttribute("id");
                        List<String> referencedByIdList = resolvedAttributeDictionary.get(textValue);
                        referencedByIdList.add("{ handle='" + pathId + "' , layer='" + entity.layerName + "' }");

                        resolvedAttributeDictionary.put(textValue, referencedByIdList);
                        addAttributeToPath(pathElement, svgAttributeName, textValue,
                                assignedValuesList);
                    }
                }
            }
        }
    }

    // TODO: Remove this once I figure out how to handle elliptical parts
    // of areas - used to determine if text or other polyline is inside a
    // polyline
    protected void showBoundingBox(Area polyLineArea, Element pathElement) {
        Element parent = (Element) pathElement.getParentNode();
        Element bbox = parent.getOwnerDocument().createElement("rect");
        Rectangle2D bounds = polyLineArea.getBounds2D();
        bbox.setAttribute("x", ((Double) bounds.getMinX()).toString());
        bbox.setAttribute("y", ((Double) bounds.getMinY()).toString());
        bbox.setAttribute("width", ((Double) bounds.getWidth()).toString());
        bbox.setAttribute("height", ((Double) bounds.getHeight()).toString());
        bbox.setAttribute("id", ("bbox-plot-" + counter).toString());
        bbox.setAttribute("stroke", "blue");
        bbox.setAttribute("stroke-width", "3");
        bbox.setAttribute("fill", "blue");
        bbox.setAttribute("fill-opacity", ".5");
        parent.appendChild(bbox);

        Element path = parent.getOwnerDocument().createElement("path");

        PathIterator pathIter = polyLineArea.getPathIterator(null);
        FlatteningPathIterator iter = new FlatteningPathIterator(pathIter, 0.01);
        double[] firstPoint = null;
        String pathStr = "";
        while (!iter.isDone()) {
            double point[] = new double[6]; // x, y
            int type = iter.currentSegment(point);
            if (type == PathIterator.SEG_MOVETO) {
                firstPoint = point;
                pathStr += "M " + DxfToSvgUtility.formatDouble(point[0]) + " " + DxfToSvgUtility.formatDouble(point[1]);
            } else if (type == PathIterator.SEG_CLOSE) {
                if (firstPoint != null) {
                    pathStr += " L " + DxfToSvgUtility.formatDouble(firstPoint[0]) + " "
                            + DxfToSvgUtility.formatDouble(firstPoint[1]);
                }
                pathStr += " z";
            } else if (type == PathIterator.SEG_LINETO) {
                pathStr += " L " + DxfToSvgUtility.formatDouble(point[0]) + " "
                        + DxfToSvgUtility.formatDouble(point[1]);
            } else if (type == PathIterator.SEG_CUBICTO) {
                double p1 = point[0];
                double p2 = point[1];
                double p3 = point[2];
            } else if (type == PathIterator.SEG_QUADTO) {
                double p1 = point[0];
                double p2 = point[1];
                double p3 = point[2];
                double p4 = point[3];
            }
            iter.next();
        }

        path.setAttribute("d", pathStr);
        path.setAttribute("id", ("area-plot-" + counter++).toString());
        path.setAttribute("stroke", "yellow");
        path.setAttribute("stroke-width", "3");
        path.setAttribute("fill", "yellow");
        path.setAttribute("fill-opacity", ".5");
        path.removeAttribute("style");
        parent.appendChild(path);
    }

    protected List<DxfText> buildTextEntitiesList(String dxfTextLayer) {
        List<DxfText> textEntities = new ArrayList<>();
        for (DxfEntity ent : this.dxfDoc.entitiesSection.layerLookup.get(dxfTextLayer)) {
            if (ent instanceof DxfText) {
                textEntities.add((DxfText) ent);
            }
        }
        return textEntities;
    }

    protected Map<String, Element> buildLayerElementsMap(String polyLineAreaLayerName) {
        Map<String, Element> layerElementsMap = new HashMap<>();
        Element e = layerElementDictionary.get(polyLineAreaLayerName);
        if (e != null) {
            NodeList pathNodeList = e.getElementsByTagName("path");
            for (int i = 0; i < pathNodeList.getLength(); i++) {
                Element pathElement = (Element) pathNodeList.item(i);
                String id = pathElement.getAttribute("id");
                layerElementsMap.put(id, pathElement);
            }
        }
        return layerElementsMap;
    }

    protected void reportDuplicateRoomAssignments(String dxfTextLayerName, String svgAttributeName,
            HashMap<String, List<String>> resolvedAttributeDictionary) {
        StringBuilder logMessageSb = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : resolvedAttributeDictionary.entrySet()) {
            String key = entry.getKey();
            List<String> referencedByIdList = resolvedAttributeDictionary.get(key);
            int count = referencedByIdList.size();
            if (count == 0) {
                logMessageSb.append("  ");
                logMessageSb.append(svgAttributeName);
                logMessageSb.append(" '");
                logMessageSb.append(key);
                logMessageSb.append("' was not found in any poly lines.\r\n");
            } else if (count > 1) {
                logMessageSb.append("  ");
                logMessageSb.append(svgAttributeName);
                logMessageSb.append(" '");
                logMessageSb.append(key);
                logMessageSb.append("' was found in more than one poly line. [");
                logMessageSb.append(String.join(", ", referencedByIdList));
                logMessageSb.append("].\r\n");
            }
        }
        if (!StringUtil.isBlankOrNull(logMessageSb.toString())) {
            String logMessage = "Potential Reference Count Issues for text in layer '" + 
                    dxfTextLayerName +
                    "' for attribute " + svgAttributeName + ":\r\n"
                    + logMessageSb.toString();
            msgCallback.warning(logMessage);
        }
    }

    protected void addAttributeToPath(Element pathElement, String svgAttributeName, String textValue,
            List<String> assignedValuesList) {
        String attrvalue = pathElement.getAttribute(svgAttributeName);
        if (!StringUtil.isEmptyOrNull(attrvalue)) {
            String[] rooms = attrvalue.split(ROOM_NAME_NUMBER_SEPARATOR);
            List<String> roomList = Arrays.asList(rooms);

            if (!roomList.contains(textValue)) {
                addValueToList(textValue, assignedValuesList);
                StringBuilder sb = new StringBuilder();
                sb.append(attrvalue);
                sb.append(ROOM_NAME_NUMBER_SEPARATOR);
                sb.append(textValue);
                textValue = sb.toString();
                pathElement.setAttribute(svgAttributeName, textValue);
            }
        } else {
            pathElement.setAttribute(svgAttributeName, textValue);
            addValueToList(textValue, assignedValuesList);
        }
    }

    protected List<SvgTextElementInfo> buildTextElementInfoList(Element textLayerElement) {
        List<SvgTextElementInfo> textElements = new ArrayList<>();
        NodeList textNodeList = textLayerElement.getElementsByTagName("text");
        for (int i = 0; i < textNodeList.getLength(); i++) {
            Element textElement = (Element) textNodeList.item(i);

            NodeList tspanNodeList = textElement.getElementsByTagName("tspan");
            for (int j = 0; j < tspanNodeList.getLength(); j++) {
                Element tspan = (Element) tspanNodeList.item(j);
                SvgTextElementInfo stei = new SvgTextElementInfo();
                stei.textElement = textElement;
                stei.id = textElement.getAttribute("id");
                stei.x = Double.parseDouble(tspan.getAttribute("x"));
                stei.y = Double.parseDouble(tspan.getAttribute("y"));
                stei.textValue = tspan.getTextContent();
                textElements.add(stei);
            }
        }
        return textElements;
    }

    protected void addValueToList(String textValue, List<String> assignedValuesList) {
        boolean foundString = listContainsString(assignedValuesList, textValue);
        if (!foundString) {
            assignedValuesList.add(textValue);
        }
    }

    protected boolean listContainsString(List<String> assignedValuesList, String textValue) {
        boolean foundString = false;
        for (String val : assignedValuesList) {
            if (val.equalsIgnoreCase(textValue)) {
                foundString = true;
                break;
            }
        }
        return foundString;
    }

    protected boolean drawingHasLayer(String layerName) {
        return layerElementDictionary.containsKey(layerName);
    }

    protected String getRoomNumberText(String id) {
        return getTextForId(config.roomNumberLayerNamesList, id);
    }

    protected String getRoomNameText(String id) {
        return getTextForId(config.roomNameLayerNamesList, id);
    }

    protected String getTextForId(List<String> layerNamesList, String id) {
        String text = null;
        for (String layerName : layerNamesList) {
            Element e = layerElementDictionary.get(layerName);
            if (e == null) {
                continue;
            }
            NodeList textNodeList = e.getElementsByTagName("text");
            for (int i = 0; i < textNodeList.getLength(); i++) {
                Element textElement = (Element) textNodeList.item(i);
                String teId = textElement.getAttribute("id");
                if ((teId != null) && (teId.equalsIgnoreCase(id))) {
                    NodeList nodeList = textElement.getElementsByTagName("tspan");
                    if (nodeList.getLength() > 0) {
                        Element tspan = (Element) nodeList.item(0);
                        text = tspan.getTextContent();
                        break;
                    }
                }
            }
        }
        return text;
    }

    protected List<GroupEntities> buildGroupEntitiesList() {
        List<GroupEntities> groupEntitiesList = new ArrayList<>();
        for (DxfObject obj : dxfDoc.objectsSection.objects) {
            if (obj instanceof DxfGroupObject) {
                DxfGroupObject dgo = (DxfGroupObject) obj;
                GroupEntities ge = new GroupEntities();
                ge.groupObjectHandle = dgo.handle;
                ge.groupName = getGroupName(dgo);
                ge.groupDescription = dgo.groupDescription;
                for (String entityHandle : dgo.groupEntityHandles) {
                    DxfEntity ent = DxfToSvgUtility.findEntity(entityHandle, dxfDoc.entitiesSection.entities);
                    if (Objects.nonNull(ent)) {
                        processEntity(ge, ent);
                    }
                }
                if ((Objects.nonNull(ge.areaLineEntity)) && (Objects.nonNull(ge.roomNameEntity))
                        && (Objects.nonNull(ge.roomNumberEntity))) {
                    groupEntitiesList.add(ge);
                }
            }
        }
        msgCallback.information("  Found " + groupEntitiesList.size() + " group object(s).");
        return groupEntitiesList;
    }

    protected String getGroupName(DxfGroupObject dgo) {
        String groupName = "n/a";
        Map<String, DxfDictionaryEntryObject> lookup = dxfDoc.objectsSection.entryLookup;
        if (lookup.containsKey(dgo.handle)) {
            groupName = lookup.get(dgo.handle).entryName;
        } 
        return groupName;
    }

    protected void processEntity(GroupEntities ge, DxfEntity ent) {
        String layerName = ent.layerName;
        if (ent instanceof DxfText) {
            if (config.roomNameLayerNamesList.contains(layerName)) {
                ge.roomNameEntity = (DxfText) ent;
            } else if (config.roomNumberLayerNamesList.contains(layerName)) {
                ge.roomNumberEntity = (DxfText) ent;
            }
        } else {
            ge.areaLineEntity = ent;
            if (!layerName.equalsIgnoreCase(config.polyLineAreaLayerName)) {
                msgCallback.warning("Group PolyLine on layer '" + 
                        layerName + "' instead of expected layer '" +
                        config.polyLineAreaLayerName + "'. ");  
            }
        }
    }

    protected void reportRoomsWithMultipleNamesAndNumbers() {
        Element polylineLayerElement = this.layerElementDictionary.get(config.polyLineAreaLayerName);
        if (Objects.nonNull(polylineLayerElement)) {
            NodeList pathNodeList = polylineLayerElement.getElementsByTagName("path");
            boolean hasRoomIssues = false;
            for (int i = 0; i < pathNodeList.getLength(); i++) {
                Element pathElement = (Element) pathNodeList.item(i);
                String polyLineId = pathElement.getAttribute("id");
                String dxfHandle = DxfToSvgUtility.getDxfValueForDictionaryKey(polyLineId);
                String prefix = "PolyLine '" + dxfHandle + "' (Layer='" + config.polyLineAreaLayerName + "' ";
                String roomName = pathElement.getAttribute(config.roomNameAttributeName);
                if (Objects.isNull(roomName)) {
                    hasRoomIssues = true;
                    msgCallback.error(prefix + " does not have associated room name.");
                }
                String roomNumber = pathElement.getAttribute(config.roomNumberAttributeName);
                if (Objects.isNull(roomNumber)) {
                    hasRoomIssues = true;
                    msgCallback.error(prefix + " does not have associated room number.");
                }
                String[] names = convertListToArray(roomName, ROOM_NAME_NUMBER_SEPARATOR);
                if ((Objects.nonNull(names)) && (names.length > 1)) {
                    hasRoomIssues = true;
                    msgCallback.error(prefix + " has multiple room names associated with the area polyline: [" +
                    String.join(", ", names) + " ]");
                }
                String[] numbers = convertListToArray(roomNumber, ROOM_NAME_NUMBER_SEPARATOR);
                if ((Objects.nonNull(numbers)) && (numbers.length > 1)) {
                    hasRoomIssues = true;
                    msgCallback.error(prefix + " has multiple room numbers associated with the area polyline.[" +
                    String.join(", ", numbers) + " ]");
                }
            }
            if (hasRoomIssues) {
                String roomNameLayers = String.join(", ", config.roomNameLayerNamesList);
                String roomNumberLayers = String.join(", ", config.roomNumberLayerNamesList);
                msgCallback.error("For Room Name association issues, ensure that room names are specified in one of the following layers: " +
                    roomNameLayers);
                msgCallback.error("For Room Number association issues, ensure that room numbers are specified in one of the following layers: " +
                    roomNumberLayers);
                msgCallback.error("To troubleshoot room name and number association issues, inspect the drawing to determine " + 
                            "if GROUP entities can be used to isolate inner polyline areas.");
                msgCallback.error("For additional descriptive text for a room name or number, use layer names " +
                            "other than the following: " + roomNameLayers + ", " + roomNumberLayers +
                            ".");
            }
        }
    }

    private String[] convertListToArray(String value, String separator) {
        String[] list = null;
        if ((Objects.nonNull(value)) && (value.contains(separator))) {
            list = value.split(separator);
        }
        return list;
    }

    protected void checkForEmptyLayers() {
        int count = getElementCountForLayer(config.polyLineAreaLayerName, "path");
        msgCallback.information("Number of Room Space Polylines in layer '" + 
                                config.polyLineAreaLayerName + "': " + count);
        if (count <= 0) {
            msgCallback.error("No Room Space Polylines were found in layer '" + 
                                config.polyLineAreaLayerName + "'.");
        }

        count = 0;
        for (String layerName : config.roomNameLayerNamesList) {
            int layerCount = getElementCountForLayer(layerName, "text");
            msgCallback.information("Number of Room Names in layer '" + layerName + "': " + layerCount);
            count += layerCount;
        }
        if (count <= 0) {
            msgCallback.error("No Room Names were found in layers { " + 
                             String.join(", ", config.roomNameLayerNamesList) + " }.");
        }
        
        count = 0;
        for (String layerName : config.roomNumberLayerNamesList) {
            int layerCount = getElementCountForLayer(layerName, "text");
            msgCallback.information("Number of Room Numbers in layer '" + layerName + "': " + count);
            count += layerCount;
        }
        if (count <= 0) {
            msgCallback.error("No Room Numbers were found in layers {" + 
                            String.join(", ", config.roomNumberLayerNamesList) + " }.");
        }
    }

    protected int getElementCountForLayer(String layerName, String elementName) {
        int count = 0;
        if (drawingHasLayer(layerName)) {
            Element element = layerElementDictionary.get(layerName);
            NodeList nodeList = element.getElementsByTagName(elementName);
            count = nodeList.getLength();
        }
        return count;
    }

}
