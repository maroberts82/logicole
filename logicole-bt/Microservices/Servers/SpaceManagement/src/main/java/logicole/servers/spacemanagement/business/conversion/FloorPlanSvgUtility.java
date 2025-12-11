package logicole.servers.spacemanagement.business.conversion;

import logicole.common.datamodels.space.RoomMeasurement;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.lookupdata.EMeasurementUnit;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.conversion.models.DxfToSvgConversionConfiguration;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.enterprise.context.ApplicationScoped;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class FloorPlanSvgUtility extends BaseManager {

    private static final String LABEL = "label";

    public List<Space> getRoomInformationFromSvg(File svgFile, DxfToSvgConversionConfiguration config){
        List<Space> spaces = new ArrayList<>();

        Document doc = loadSvgDocument(svgFile);
        Element rootElement = doc.getDocumentElement();
        Element roomLayer = findGroupElementWithLayerName(rootElement, config.polyLineAreaLayerName);
        if (Objects.isNull(roomLayer)) {
            return spaces;
        }
        NodeList paths = roomLayer.getElementsByTagName("path");
        EMeasurementUnit perimeterUnit = getPerimeterUnit(rootElement, config);
        EMeasurementUnit areaUnit = getAreaUnit(rootElement, config);

        for (int i = 0; i < paths.getLength(); i++){
            Element path = (Element) paths.item(i);
            if (path.hasAttribute(config.roomNumberAttributeName)){
                Space space = new Space();
                space.identifier = path.getAttribute(config.roomNumberAttributeName);
                space.measurement = new RoomMeasurement();

                if (path.hasAttribute(config.roomNameAttributeName)) {
                    space.localName = path.getAttribute(config.roomNameAttributeName);
                }

                if (path.hasAttribute(config.logicoleAreaAttributeName)) {
                    space.measurement.size = Double.parseDouble(path.getAttribute(config.logicoleAreaAttributeName));
                    space.measurement.sizeUnit = areaUnit;
                }

                if (path.hasAttribute(config.logicolePerimeterAttributeName)) {
                    space.measurement.perimeter = Double.parseDouble(path.getAttribute(config.logicolePerimeterAttributeName));
                    space.measurement.perimeterUnit = perimeterUnit;
                }

                spaces.add(space);
            }
        }

        return spaces;
    }

    protected Document loadSvgDocument(File svg) {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = null;
        Document doc = null;
        try {
            dbFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dBuilder = dbFactory.newDocumentBuilder();
            doc = dBuilder.parse(svg);
            if (Objects.isNull(doc)) {
                throw new ApplicationException("ERROR: Failure parsing SVG File '" + svg.getAbsolutePath() + "'.");
            } else {
                doc.getDocumentElement().normalize();
            }
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new ApplicationException("ERROR: Could not load SVG File '" + svg.getAbsolutePath() + "'. (" + e.getMessage() + ")", e);
        }
        return doc;
    }

    private String getLayerName(Element groupElement) {
        String layerName = null;
        NamedNodeMap attrMap = groupElement.getAttributes();
        String groupModeValue = null;
        String labelValue = null;
        for (int i = 0; i < attrMap.getLength(); i++) {
            Node currentAttr = attrMap.item(i);
            String attrName = currentAttr.getNodeName();
            if (attrName.contains(":")) {
                String[] parts = attrName.split(":");
                if ((parts.length < 2) || (parts[1] == null)) {
                    continue;
                }
                attrName = parts[1];
            }
            if ("groupmode".equalsIgnoreCase(attrName)) {
                groupModeValue = currentAttr.getNodeValue();
            } else if (LABEL.equalsIgnoreCase(attrName)) {
                labelValue = currentAttr.getNodeValue();
            }
            if ((groupModeValue != null) && (labelValue != null)) {
                break;
            }
        }
        if ((groupModeValue != null) && (labelValue != null) && ("layer".equalsIgnoreCase(groupModeValue))) {
            layerName = labelValue;
        }

        return layerName;
    }

    protected boolean hasLayerAttributes(Element parent, String layerName) {
        boolean hasLayerAttributes = false;
        NamedNodeMap attrMap = parent.getAttributes();
        String groupModeValue = null;
        String labelValue = null;
        for (int i = 0; i < attrMap.getLength(); i++) {
            Node currentAttr = attrMap.item(i);
            String[] parts = currentAttr.getNodeName().split(":");
            if ((parts.length < 2) || (parts[1] == null)) {
                continue;
            }
            if ("groupmode".equalsIgnoreCase(parts[1])) {
                groupModeValue = currentAttr.getNodeValue();
            } else if (LABEL.equalsIgnoreCase(parts[1])) {
                labelValue = currentAttr.getNodeValue();
            }
            if ((!StringUtil.isEmptyOrNull(groupModeValue))
                    && (StringUtil.safeEqualsIgnoreCase(groupModeValue, "layer"))
                    && (Objects.nonNull(labelValue))) {
                hasLayerAttributes = StringUtil.safeEqualsIgnoreCase(labelValue, layerName);
                break;
            }
        }
        return hasLayerAttributes;
    }

    protected Element findGroupElementWithLayerName(Element rootElement, String layerName) {
        Element foundElement = null;

        if (Objects.isNull(rootElement) || Objects.isNull(layerName)) {
            return null;
        }

        NodeList groupElements = rootElement.getElementsByTagName("g");
        if (Objects.isNull(groupElements)) {
            return null;
        }
        int size = groupElements.getLength();

        for (int i = 0; i < size; i++) {
            Element el = (Element) groupElements.item(i);
            String elementLayerName = getLayerName(el);
            if (layerName.equalsIgnoreCase(elementLayerName)) {
                foundElement = el;
                break;
            }
        }
        return foundElement;
    }

    protected EMeasurementUnit getPerimeterUnit(Element rootElement, DxfToSvgConversionConfiguration config){
        NodeList descElements = rootElement.getElementsByTagName("desc");

        EMeasurementUnit perimeterUnit = null;
        if (descElements.getLength() > 0) {
            Element descNode = (Element) descElements.item(0);
            perimeterUnit = EMeasurementUnit.valueOf(descNode.getAttribute(config.perimeterUnitAttributeName));
        }

        return perimeterUnit;
    }

    protected EMeasurementUnit getAreaUnit(Element rootElement, DxfToSvgConversionConfiguration config){
        NodeList descElements = rootElement.getElementsByTagName("desc");

        EMeasurementUnit areaUnit = null;
        if (descElements.getLength() > 0) {
            Element descNode = (Element) descElements.item(0);
            areaUnit = EMeasurementUnit.valueOf(descNode.getAttribute(config.areaUnitAttributeName));
        }

        return areaUnit;
    }
}

