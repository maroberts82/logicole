package logicole.servers.spacemanagement.business.conversion.converters;

import logicole.servers.spacemanagement.business.conversion.XmlUtility;
import logicole.servers.spacemanagement.business.conversion.models.DxfBlock;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfToSvgConversionConfiguration;
import logicole.servers.spacemanagement.business.conversion.models.entities.*;
import logicole.servers.spacemanagement.business.conversion.models.entities.hatch.DxfHatch;
import logicole.servers.spacemanagement.business.conversion.models.sections.DxfBlocksSection;
import logicole.servers.spacemanagement.business.conversion.models.sections.DxfEntitiesSection;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.awt.geom.Area;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DxfToSvgConverter {
    private ConversionUtility conversionUtility;

    public static final String LABEL_ATTRIBUTE = "label";

    public String convertDxfToSvg(DxfDocument dxfDoc, String svgFilename,
                                  DxfToSvgConversionConfiguration config,
                                  IConversionMessageCallback msgCallback) throws ParserConfigurationException, TransformerException, IOException {
        conversionUtility = new ConversionUtility();
        msgCallback.information("Starting conversion.");
        DocumentBuilderFactory dbFactory =
                DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document svgDoc = dBuilder.newDocument();
        conversionUtility.initialize(dxfDoc, svgDoc, config);

        msgCallback.information("  Building SVG Element.");
        Element root = conversionUtility.buildSvgElement(svgDoc, dxfDoc);
        svgDoc.appendChild(root);

        root.setAttribute("xmlns", "http://www.w3.org/2000/svg");
        root.setAttribute("version", "1.0");
        root.setAttribute("overflow", "visible");

        Element desc = conversionUtility.buildDescElement(svgDoc, dxfDoc);
        root.appendChild(desc);

        Element defs = conversionUtility.buildDefsElement(svgDoc);
        root.appendChild(defs);

        msgCallback.information("  Building Symbols section.");
        processBlocksSection(defs, dxfDoc.blocksSection);

        msgCallback.information("  Building Layers section.");
        processEntities(root, dxfDoc);

        msgCallback.information("  Assigning Room Names and Numbers to Poly Line Area Layer.");

        RoomLookupManager rlm = 
            conversionUtility.assignRoomNamesAndNumbers(msgCallback, dxfDoc, config);

        msgCallback.information("  Computing Areas and Perimeters in Poly Line Area Layer.");
        computeAreasAndPerimeters(msgCallback, dxfDoc, config, rlm);

        String buffer = XmlUtility.formatXmlDocument(svgDoc);
        XmlUtility.saveXmlDocument(buffer, new File(svgFilename));
        msgCallback.information("Conversion completed.");
        return buffer;
    }

    protected void processBlocksSection(Element defs, DxfBlocksSection blocksSection) {
        for (DxfBlock block : blocksSection.blocks) {
            Element symbol = defs.getOwnerDocument().createElement("g");
            defs.appendChild(symbol);

            symbol.setAttribute("id", DxfToSvgUtility.getDictionaryKeyForName(block.name));

            for (DxfEntity entity : block.entities) {
                processEntity(symbol, entity, true);
            }
        }
    }

    protected void processEntities(Element svg, DxfDocument doc) {
        DxfEntitiesSection entitiesSection = doc.entitiesSection;

        List<Element> elementsToAdd = new ArrayList<>();
        for (DxfEntity entity : entitiesSection.entities) {
            Element layerElement = conversionUtility.getLayerElement(entity.layerName);
            if (!elementsToAdd.contains(layerElement)) {
                elementsToAdd.add(layerElement);
            }
            processEntity(layerElement, entity, false);
        }

        elementsToAdd.sort((left, right) -> {
            String leftLabel = left.getAttribute(LABEL_ATTRIBUTE);
            String rightLabel = right.getAttribute(LABEL_ATTRIBUTE);
            return (leftLabel.compareTo(rightLabel));
        });

        Element layers = svg.getOwnerDocument().createElement("g");
        layers.setAttribute("id", "layers");
        layers.setAttribute("transform", "matrix(1 0 0 -1 0 0)");
        layers.setAttribute("stroke-width", "0.5");
        svg.appendChild(layers);

        for (Element el : elementsToAdd) {
            layers.appendChild(el);
        }
    }

    protected void processEntity(Element parent, DxfEntity entity, boolean isBlockEntity) {
        processEntity(parent, entity, isBlockEntity, true);
    }

    protected void processEntity(Element parent, DxfEntity entity, boolean isBlockEntity, boolean skipPaperSpace) {
        if (skipPaperSpace) {
            if (entity.isPaperSpaceFlag != 0) {
                return;
            }
        } else {
            if (entity.isPaperSpaceFlag == 0) {
                return;
            }
        }

        if (entity instanceof DxfAttDef) {
            DxfAttDef attDef = (DxfAttDef) entity;
            conversionUtility.exportAttDef(parent, attDef);
        } else if (entity instanceof DxfArc) {
            DxfArc arc = (DxfArc) entity;
            conversionUtility.exportArc(parent, arc, isBlockEntity);
        } else if (entity instanceof DxfCircle) {
            DxfCircle circle = (DxfCircle) entity;
            conversionUtility.exportCircle(parent, circle, isBlockEntity);
        } else if (entity instanceof DxfEllipse) {
            DxfEllipse ellipse = (DxfEllipse) entity;
            conversionUtility.exportEllipse(parent, ellipse, isBlockEntity);
        } else if (entity instanceof DxfInsert) {
            DxfInsert insert = (DxfInsert) entity;
            conversionUtility.exportInsert(parent, insert, isBlockEntity);
        } else if (entity instanceof DxfLine) {
            DxfLine line = (DxfLine) entity;
            conversionUtility.exportLine(parent, line, isBlockEntity);
        } else if (entity instanceof DxfLwPolyLine) {
            DxfLwPolyLine lwPolyLine = (DxfLwPolyLine) entity;
            conversionUtility.exportLwPolyLine(parent, lwPolyLine, isBlockEntity);
        } else if (entity instanceof DxfText) {
            DxfText text = (DxfText) entity;
            conversionUtility.exportText(parent, text);
        } else if (entity instanceof DxfImage) {
            DxfImage image = (DxfImage) entity;
            conversionUtility.exportImage(parent, image);
        } else if (entity instanceof DxfHatch) {
            DxfHatch hatch = (DxfHatch) entity;
            conversionUtility.exportHatch(parent, hatch);
        }
    }

    protected void computeAreasAndPerimeters(IConversionMessageCallback msgCallback,
                                             DxfDocument dxfDoc,
                                             DxfToSvgConversionConfiguration config,
                                             RoomLookupManager rlm) {
        // find Element in layers group that has name of config.polyLineAreaLayerName
        Element areaLayerElement = conversionUtility.getLayerElement(config.polyLineAreaLayerName);
        Map<String, Element> areaLayerElementsLookup = buildElementLookup(areaLayerElement);

        DxfEntitiesSection entitiesSection = dxfDoc.entitiesSection;
        HashMap<String, Area> structuralAreaLookup = buildStructuralAreaLookup(
                config.structuralLayersList, entitiesSection);

        List<DxfEntity> areaLayerEntities = entitiesSection.layerLookup.get(config.polyLineAreaLayerName);
        if (Objects.isNull(areaLayerEntities)) {
            return;
        }
        for (DxfEntity areaLayerEntity : areaLayerEntities) {
            if (!areaLayerEntity.entityType.equalsIgnoreCase("LWPOLYLINE")) {
                continue;
            }
            DxfLwPolyLine lwPolyLine = (DxfLwPolyLine) areaLayerEntity;
            Area a = EntityAreaUtility.getAreaGeometryForEntity(areaLayerEntity);
            double area = GeometryUtility.calculateArea(lwPolyLine.dataList);
            double perimeter = GeometryUtility.calculatePerimeter(lwPolyLine.dataList);
            List<String> innerStructureList = new ArrayList<>();
            if (Objects.nonNull(structuralAreaLookup)) {
                for (Map.Entry<String, Area> entry : structuralAreaLookup.entrySet()) {
                    String key = entry.getKey();
                    Area structuralArea = entry.getValue();
                    if ((!Objects.isNull(a)) && (a.contains(structuralArea.getBounds2D()))) {
                        DxfEntity structuralEntity = entitiesSection.entityLookup.get(key);
                        innerStructureList.add("{ layer='" + structuralEntity.layerName + "', handle='" + 
                                                structuralEntity.handle + "'}");
                        if (!Objects.isNull(structuralEntity)) {
                            double structuralAreaVal = GeometryUtility.calculateArea(structuralEntity);
                            double updatedArea = area - structuralAreaVal;
                            area = updatedArea;
                        }
                    }
                }
            }
            String id = ConversionUtility.getHandleId(areaLayerEntity.handle);
            Element polyLineElement = areaLayerElementsLookup.get(id);
            conversionUtility.addGeometryAttributes(polyLineElement, area, perimeter);
            if (!innerStructureList.isEmpty()) {
                msgCallback.information("    Entity { Layer='" + lwPolyLine.layerName + 
                                        "', Name='" +
                                        rlm.getRoomNameForDxfHandle(lwPolyLine.handle) +
                                        "', Number='" +
                                        rlm.getRoomNumberForDxfHandle(lwPolyLine.handle) +
                                        "' } contains structure(s): [" +
                                        String.join(", ", innerStructureList) + "]");
            }
        }
    }

    private HashMap<String, Area> buildStructuralAreaLookup(List<String> structuralLayersList,
            DxfEntitiesSection entitiesSection) {
        HashMap<String, Area> structuralAreaLookup = new HashMap<>();
        for (String layerName : structuralLayersList) {
            List<DxfEntity> structuralEntities = entitiesSection.layerLookup.get(layerName);
            if (Objects.isNull(structuralEntities)) {
                continue;
            }
            for (DxfEntity structuralEntity : structuralEntities) {
                String key = ConversionUtility.getHandleId(structuralEntity.handle);
                Area a = EntityAreaUtility.getAreaGeometryForEntity(structuralEntity);
                if (a != null) {
                    structuralAreaLookup.put(key, a);
                }
            }
        }
        return structuralAreaLookup;
    }

    private Map<String, Element> buildElementLookup(Element areaLayerElement) {
        Map<String, Element> areaLayerElements = new HashMap<>();
        NodeList nodes = areaLayerElement.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element child = (Element) nodes.item(i);
            String id = child.getAttribute("id");
            areaLayerElements.put(id, child);
        }
        return areaLayerElements;
    }
}
