package logicole.servers.spacemanagement.business.conversion.converters;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.spacemanagement.business.conversion.SvgUtility;
import logicole.servers.spacemanagement.business.conversion.converters.text.TextAttributes;
import logicole.servers.spacemanagement.business.conversion.converters.text.TextConversionUtility;
import logicole.servers.spacemanagement.business.conversion.models.*;
import logicole.servers.spacemanagement.business.conversion.models.entities.*;
import logicole.servers.spacemanagement.business.conversion.models.entities.hatch.DxfHatch;
import logicole.servers.spacemanagement.business.conversion.models.entities.hatch.DxfHatchBoundaryPath;
import logicole.servers.spacemanagement.business.conversion.models.entities.hatch.DxfHatchEdgeBoundaryBaseType;
import logicole.servers.spacemanagement.business.conversion.models.entities.hatch.DxfHatchLineEdgeBoundary;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfImageDef;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;
import logicole.servers.spacemanagement.business.conversion.models.tables.DxfLType;
import logicole.servers.spacemanagement.business.conversion.models.tables.DxfLTypeElement;
import logicole.servers.spacemanagement.business.conversion.models.tables.DxfLayer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class ConversionUtility {

    public static final String SVG_STYLE_ATTR = "style";
    public static final String SVG_PATH_ATTR = "d";
    public static final String SVG_LINECAP_ATTR = "linecap";
    public static final String SVG_SQUARE_VALUE = "square";
    public static final String SVG_STROKE_ATTR = "stroke";
    public static final String SVG_BLACK_HEX_VALUE = "#000000";
    public static final String SVG_WHITE_HEX_VALUE = "#FFFFFF";
    public static final String SVG_STROKE_WIDTH_ATTR = "stroke-width";
    public static final String SVG_TRANSFORM_ATTR = "transform";
    public static final String CURRENT_COLOR = "currentColor";
    public static final double FEET_PER_METER = 3.2808399;
    public static final double SQUARE_FEET_PER_SQUARE_METER = 10.7639104;
    public static final String DEFAULT_FONT = "Helvetica";

    private HashMap<String, DxfLayer> layerDictionary = null;
    private HashMap<String, DxfLType> lineTypeDictionary = null;
    private HashMap<Integer, String> colorDictionary = null;
    private HashMap<String, Element> layerElementDictionary = null;
    private HashMap<String, DxfBlock> blockDictionary = null;
    private HashMap<Integer, String> strokeWidthDictionary = null;
    private HashMap<String, DxfObject> objectDictionary = null;
    private DxfToSvgConversionConfiguration config = null;

    public double defaultLineWidthValue = 1;
    public String defaultLineWidth = "1.000000";
    public boolean drawingIsInImperialUnits = true;

    public static final double METRIC_TO_PIXEL_FACTOR = 5235.0;

    private SvgUtility svgUtility = new SvgUtility();

    public void initialize(DxfDocument dxfDoc, Document svgDoc, DxfToSvgConversionConfiguration config) {
        this.config = config;
        this.drawingIsInImperialUnits = svgUtility.drawingUnitIsImperialUnits(dxfDoc);
        initializeColorDictionary();
        initializeStrokeWidthDictionary();
        initializeDefaultLineWidth(dxfDoc);
        initializeLayerDictionary(dxfDoc.tablesSection.layers);
        initializeLineStyleDictionary(dxfDoc.tablesSection.lTypes);
        initializeLayerElementDictionary(svgDoc, dxfDoc.tablesSection.layers);
        initializeBlockDictionary(dxfDoc.blocksSection.blocks);
        initializeObjectDictionary(dxfDoc.objectsSection.objects);
    }


    public Element buildSvgElement(Document svgDoc, DxfDocument doc) {
        Element root = svgDoc.createElement("svg");

        root.setAttribute("xmlns", "http://www.w3.org/2000/svg");
        root.setAttribute("version", "1.0");
        root.setAttribute("overflow", "visible");
        DxfVertex extmin = new DxfVertex();
        DxfVertex extmax = new DxfVertex();
        computeMinAndMaxExtents(doc, extmin, extmax);

        root.setAttribute(SVG_STYLE_ATTR, "background-color: " + config.svgBackgroundColor);
        String viewBoxValue = getViewBoxString(extmin, extmax);
        root.setAttribute("viewBox", viewBoxValue);
        return root;
    }

    protected Element buildDescElement(Document svgDoc, DxfDocument doc) {
        Element desc = svgDoc.createElement("desc");
        String measurementDrawingUnits = svgUtility.getDrawingUnitType(doc);
        String defaultDrawingUnits = svgUtility.getDrawingUnit(doc);
        String linearFormat = svgUtility.getLinearFormat(doc);
        String linearPrecision = svgUtility.getLinearPrecision(doc);

        desc.setAttribute(config.dxfSourceFileAttributeName, (new File(doc.filename)).getName());
        desc.setAttribute(config.conversionDateAttributeName, DateUtil.getFriendlyDateTimeString(new Date()));
        desc.setAttribute(config.drawingUnitTypeAttributeName, measurementDrawingUnits);
        desc.setAttribute(config.drawingUnitAttributeName, defaultDrawingUnits);
        desc.setAttribute(config.linearFormatAttributeName, linearFormat);
        desc.setAttribute(config.linearPrecisionAttributeName, linearPrecision);
        if (drawingIsInImperialUnits) {
            desc.setAttribute(config.perimeterUnitAttributeName, config.defaultImperialPerimeterUnitValue);
            desc.setAttribute(config.areaUnitAttributeName, config.defaultImperialAreaUnitValue);
        } else {
            desc.setAttribute(config.perimeterUnitAttributeName, config.defaultMetricPerimeterUnitValue);
            desc.setAttribute(config.areaUnitAttributeName, config.defaultMetricAreaUnitValue);
        }
        return desc;
    }

    protected Element buildDefsElement(Document svgDoc) {
        return svgDoc.createElement("defs");
    }

    public String getColor(Integer colorNumber) {
        String color = SVG_BLACK_HEX_VALUE;
        if ((colorNumber != null) && (colorDictionary.containsKey(colorNumber))) {
            color = colorDictionary.get(colorNumber);
        }
        if (color.equalsIgnoreCase(SVG_BLACK_HEX_VALUE)) {
            color = SVG_WHITE_HEX_VALUE;
        }
        return color;
    }

    protected void applyStyleAttributes(DxfEntity entity, Element element, boolean isBlockEntity) {
        if (layerDictionary.containsKey(entity.layerName)) {
            DxfLayer layer = layerDictionary.get(entity.layerName);
            if (layer.lineWeightEnumValue > 0) {
                element.setAttribute(SVG_STROKE_WIDTH_ATTR, getStrokeWidthFromLineWeightEnum(layer.lineWeightEnumValue));
            }
            String lineTypeName = entity.lineTypeName;
            if (lineTypeName == null) {
                lineTypeName = layer.lineTypeName;
            }
            if ((lineTypeName != null) && (lineTypeDictionary.containsKey(lineTypeName))) {
                String lineStyle = getLineStyleString(lineTypeName, isBlockEntity);
                if (lineStyle.contains(":")) {
                    String[] parts = lineStyle.split(":");
                    element.setAttribute(parts[0].trim(), parts[1].trim());
                }
            }
        }
    }

    public String getStrokeWidthFromLineWeightEnum(Integer lineWeightEnum) {
        String strokeWidth = defaultLineWidth;
        if ((Objects.nonNull(lineWeightEnum)) && (lineWeightEnum > 0) && 
            (Objects.nonNull(strokeWidthDictionary)) &&
            (strokeWidthDictionary.containsKey(lineWeightEnum))) {
            strokeWidth = strokeWidthDictionary.get(lineWeightEnum);
        }
        return strokeWidth;
    }

    public Element getLayerElement(String layerName) {
        String key = getKey(layerName);
        return layerElementDictionary.get(key);
    }

    public void exportLine(Element parent, DxfLine dxfLine, boolean isBlockEntity) {
        double startX = dxfLine.startPoint.getX();
        double startY = dxfLine.startPoint.getY();
        double endX = dxfLine.endPoint.getX();
        double endY = dxfLine.endPoint.getY();

        Element line = parent.getOwnerDocument().createElement("line");
        line.setAttribute("x1", DxfToSvgUtility.formatDouble(startX));
        line.setAttribute("y1", DxfToSvgUtility.formatDouble(startY));
        line.setAttribute("x2", DxfToSvgUtility.formatDouble(endX));
        line.setAttribute("y2", DxfToSvgUtility.formatDouble(endY));
        applyStyleAttributes(dxfLine, line, isBlockEntity);
        line.setAttribute("id", getHandleId(dxfLine.handle));
        parent.appendChild(line);
    }

    public void exportArc(Element parent, DxfArc arc, boolean isBlockEntity) {

        String pathStr = generatePathForDxfArc(arc);

        Element path = parent.getOwnerDocument().createElement("path");
        path.setAttribute("d", pathStr);
        applyStyleAttributes(arc, path, isBlockEntity);
        path.setAttribute("id", getHandleId(arc.handle));
        parent.appendChild(path);
    }


    public void exportCircle(Element parent, DxfCircle dxfCircle, boolean isBlockEntity) {
        double xCenter = dxfCircle.centerPoint.getX();
        double yCenter = dxfCircle.centerPoint.getY();
        double radius = dxfCircle.radius;

        Element circle = parent.getOwnerDocument().createElement("circle");
        circle.setAttribute("cx", DxfToSvgUtility.formatDouble(xCenter));
        circle.setAttribute("cy", DxfToSvgUtility.formatDouble(yCenter));
        circle.setAttribute("r", DxfToSvgUtility.formatDouble(radius));
        applyStyleAttributes(dxfCircle, circle, isBlockEntity);
        circle.setAttribute("id", getHandleId(dxfCircle.handle));
        parent.appendChild(circle);
    }

    public void exportAttDef(Element parent, DxfAttDef attDef) {
        exportTextElement(parent, attDef, attDef.tagString);
    }

    public void exportText(Element parent, DxfText text) {
        exportTextElement(parent, text, text.value);
    }

    public void exportEllipse(Element parent, DxfEllipse ellipse, boolean isBlockEntity) {
        Element ellipseElement = parent.getOwnerDocument().createElement("path");
        double xCenter = ellipse.centerPoint.getX();
        double yCenter = ellipse.centerPoint.getY();
        double xMajorAxis = ellipse.majorAxisEndpoint.getX();
        double yMajorAxis = ellipse.majorAxisEndpoint.getY();
        double startParameter = ellipse.startParameter;
        double endParameter = ellipse.endParameter;

        double minorToMajorAxisRatio = ellipse.minorToMajorAxisRatio;

        DxfVertex startPoint = GeometryUtility.getVertexFromAngle(startParameter);
        DxfVertex endPoint = GeometryUtility.getVertexFromAngle(endParameter);

        double rx = Math.sqrt(xMajorAxis * xMajorAxis + yMajorAxis * yMajorAxis);
        double ry = minorToMajorAxisRatio * rx;
        double angle = Math.atan2(yMajorAxis, xMajorAxis);
        double xAxisRotation = 180.0 * Math.abs(angle) / Math.PI;

        String pathDef = buildEllipsePath(startPoint, rx, ry, xAxisRotation, endPoint);
        ellipseElement.setAttribute("d", pathDef);
        applyStyleAttributes(ellipse, ellipseElement, isBlockEntity);
        ellipseElement.setAttribute("id", getHandleId(ellipse.handle));
        parent.appendChild(ellipseElement);
    }

    protected String buildEllipsePath(DxfVertex startPoint, double rx, double ry, 
             double xAxisRotation,
            DxfVertex endPoint) {
        StringBuilder sb = new StringBuilder();
        sb.append("M ");
        sb.append(DxfToSvgUtility.formatDouble(startPoint.getX()));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(startPoint.getY()));
        sb.append(" ");
        sb.append("A ");
        sb.append(DxfToSvgUtility.formatDouble(rx));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(ry));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(xAxisRotation));
        sb.append(" ");
        sb.append("0 ");
        sb.append("1 ");
        sb.append(DxfToSvgUtility.formatDouble(endPoint.getX()));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(endPoint.getY()));
        return sb.toString();
    }


    protected void exportLwPolyLine(Element parent, DxfLwPolyLine lwPolyLine, boolean isBlockEntity) {
        String pathStr = generatePathForLwPolyLine(lwPolyLine);
        Element path = parent.getOwnerDocument().createElement("path");

        path.setAttribute(SVG_PATH_ATTR, pathStr);
        applyStyleAttributes(lwPolyLine, path, isBlockEntity);
        path.setAttribute("id", getHandleId(lwPolyLine.handle));
        parent.appendChild(path);
    }

    public void exportInsert(Element parent, DxfInsert insert, boolean isBlockEntity) {
        String blockName = DxfToSvgUtility.getDictionaryKeyForName(insert.blockName);
        DxfBlock block = blockDictionary.get(blockName);
        double xNew = insert.insertionPoint.getX();
        double yNew = insert.insertionPoint.getY();
        double xOld = block.position.getX();
        double yOld = block.position.getY();

        double xDelta = xNew - xOld;
        double yDelta = yNew - yOld;

        double scaleFactorX = insert.scaleFactor.getX();
        double scaleFactorY = insert.scaleFactor.getY();

        String hrefStr = "#" + blockName;
        String tformStr = "translate(" + DxfToSvgUtility.formatDouble(xDelta) + " " + DxfToSvgUtility.formatDouble(yDelta) + ")";

        if (insert.rotationAngle != 0) {
            tformStr += " rotate(" + DxfToSvgUtility.formatDouble(insert.rotationAngle) + ")";
        }
        if ((scaleFactorX != 1) || (scaleFactorY != 1)) {
            tformStr += " scale(" + DxfToSvgUtility.formatDouble(scaleFactorX) + " " + DxfToSvgUtility.formatDouble(scaleFactorY) + ")";
        }
        Element use = parent.getOwnerDocument().createElement("use");
        use.setAttribute("href", hrefStr);
        use.setAttribute(SVG_TRANSFORM_ATTR, tformStr);
        use.setAttribute("xlink", "http://www.w3.org/1999/xlink");
        use.setAttribute("id", getHandleId(insert.handle));
        applyStyleAttributes(insert, use, isBlockEntity);

        String attrVal = use.getAttribute(SVG_STROKE_WIDTH_ATTR);
        if (StringUtil.isBlankOrNull(attrVal)) {
            double scale = 1 / insert.scaleFactor.getX();
            double strokeWidthVal = scale * defaultLineWidthValue;
            use.setAttribute(SVG_STROKE_WIDTH_ATTR, DxfToSvgUtility.formatDouble(strokeWidthVal));
        }

        parent.appendChild(use);
    }

    public void exportImage(Element parent, DxfImage dxfImage) {
        Element image = parent.getOwnerDocument().createElement("image");
        image.setAttribute("x", DxfToSvgUtility.formatDouble(dxfImage.insertionPoint.getX()));
        image.setAttribute("y", DxfToSvgUtility.formatDouble(dxfImage.insertionPoint.getY()));
        image.setAttribute("id", getHandleId(dxfImage.handle));
        image.setAttribute("width", DxfToSvgUtility.formatDouble(dxfImage.imageSizePixelsU));
        image.setAttribute("height", DxfToSvgUtility.formatDouble(dxfImage.imageSizePixelsV));
        DxfImageDef did = null;
        if (objectDictionary.containsKey(dxfImage.hardReferenceToImageDef)) {
            DxfObject o = objectDictionary.get(dxfImage.hardReferenceToImageDef);
            if (o instanceof DxfImageDef) {
                did =  (DxfImageDef) o;
            }
        }
        if (did != null) {
            String file = "file:///" + did.filenameOfImage;
            file = file.replace("\\", "/");
            file = file.replace(" ", "%20");
            image.setAttribute("xmlns:xlink", "http://www.w3.org/1999/xlink");
            image.setAttribute("xlink:href", file);
        }
        // Finish implementation for drawing at a later time
//        parent.appendChild(image);
    }

    public void exportHatch(Element parent, DxfHatch dxfHatch) {
        Element hatch = parent.getOwnerDocument().createElement("g");
        hatch.setAttribute("id", getHandleId(dxfHatch.handle));

        if (dxfHatch.numberOfBoundaryPaths > 0) {
            for (DxfHatchBoundaryPath pd : dxfHatch.boundaryPathData) {
                String pathStr = null;
                if (pd.hatchPolyLineBoundary != null) {
                    pathStr = buildPathForBoundaryPathData(pd);
                    hatch.setAttribute("fill", CURRENT_COLOR);
                } else if (pd.edgeData != null) {
                    pathStr = buildPathForEdgeData(pd);
                    // currently, not supporting fill for edge data
                }
                if (pathStr != null) {
                    Element path = parent.getOwnerDocument().createElement("path");
                    path.setAttribute("d", pathStr);
                    hatch.appendChild(path);
                }
            }
        }
        parent.appendChild(hatch);
    }

    protected String buildPathForBoundaryPathData(DxfHatchBoundaryPath pd) {
        boolean isClosed = isClosedPath(pd.hatchPolyLineBoundary.isClosed);
        List<IDxfLwPolyLineDataPoint> polyLineData = removeZeroValueBulgeDataPoints(pd.hatchPolyLineBoundary.polyLineData);
        String pathStr = buildPathFromPolyLineDataPointList(polyLineData, isClosed);
        if (isClosed) {
            pathStr += " z";
        }
        return pathStr;
    }

    protected List<IDxfLwPolyLineDataPoint> removeZeroValueBulgeDataPoints(List<IDxfLwPolyLineDataPoint> polyLineData) {
        List<IDxfLwPolyLineDataPoint> updatedPolyLineData = new ArrayList<>();
        for (IDxfLwPolyLineDataPoint dp : polyLineData) {
            boolean addNode = true;
            if (dp instanceof DxfBulge) {
                DxfBulge b = (DxfBulge) dp;
                if (b.value == 0) {
                    addNode = false;
                }
            }
            if (addNode) {
                updatedPolyLineData.add(dp);
            }
        }
        return updatedPolyLineData;
    }

    protected String buildPathForEdgeData(DxfHatchBoundaryPath pd) {
        StringBuilder sb = new StringBuilder();

        for (DxfHatchEdgeBoundaryBaseType bt : pd.edgeData) {
            switch (bt.edgeType) {
                case 1:
                    appendLineToPathStr(sb, (DxfHatchLineEdgeBoundary) bt);
                    break;
                case 2:
                    // Future
                    //appendArcToPathStr(pathStr, bt);
                    break;
                case 3:
                    // Future
                    //appendEllipticalArcToPathStr(pathStr, bt);
                    break;
                case 4:
                    // Future
                    //appendSplineToPathStr(pathStr, bt);
                    break;
                default:
                    break;

            }
        }
        return sb.toString();
    }

    private void appendLineToPathStr(StringBuilder sb, DxfHatchLineEdgeBoundary lineEdgeBoundary) {
        double x1 = lineEdgeBoundary.startPoint.getX();
        double y1 = lineEdgeBoundary.startPoint.getY();
        double x2 = lineEdgeBoundary.endPoint.getX();
        double y2 = lineEdgeBoundary.endPoint.getY();

        if (sb.length() == 0) {
            sb.append("M ");
            sb.append(DxfToSvgUtility.formatDouble(x1));
            sb.append(" ");
            sb.append(DxfToSvgUtility.formatDouble(y1));
        }
        sb.append(" L ");
        sb.append(DxfToSvgUtility.formatDouble(x2));
        sb.append("  ");
        sb.append(DxfToSvgUtility.formatDouble(y2));
    }

    private String generatePathForDxfArc(DxfArc arc) {
        double xCenter = arc.centerPoint.getX();
        double yCenter = arc.centerPoint.getY();

        double radius = arc.radius;
        double startAngleRadians = GeometryUtility.convertDegreesToRadians(arc.startAngle);
        double endAngleRadians = GeometryUtility.convertDegreesToRadians(arc.endAngle);

        double xMajorAxis = radius;
        double yMajorAxis = 0.0;

        double xAxisRotation = Math.atan2(yMajorAxis, xMajorAxis);
        xAxisRotation = Math.abs(xAxisRotation);

        int large = 0;
        int sweep = 1;

        double xt = radius * Math.cos(startAngleRadians);
        double yt = radius * Math.sin(startAngleRadians);
        double x1 = xt * Math.cos(xAxisRotation) - yt * Math.sin(xAxisRotation);
        double y1 = xt * Math.sin(xAxisRotation) + yt * Math.cos(xAxisRotation);
        xt = radius * Math.cos(endAngleRadians);
        yt = radius * Math.sin(endAngleRadians);
        double x2 = xt * Math.cos(xAxisRotation) - yt * Math.sin(xAxisRotation);
        double y2 = xt * Math.sin(xAxisRotation) + yt * Math.cos(xAxisRotation);

        double angle = arc.endAngle - arc.startAngle;
        if (angle < 0) {
            angle = 360 + angle;
        }
        if (angle > 180) {
            large = 1;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("M ");
        sb.append(DxfToSvgUtility.formatDouble(xCenter + x1));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble((yCenter + y1)));
        sb.append(" A ");
        sb.append(DxfToSvgUtility.formatDouble(radius));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(radius));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(xAxisRotation));
        sb.append(" ");
        sb.append(large);
        sb.append(" ");
        sb.append(sweep);
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble(xCenter + x2));
        sb.append(" ");
        sb.append(DxfToSvgUtility.formatDouble((yCenter + y2)));

        return sb.toString();
    }

    protected String generatePathForLwPolyLine(DxfLwPolyLine lwPolyLine) {
        boolean isClosed = isClosedPath(lwPolyLine.polyLineFlag);
        String pathStr = buildPathFromPolyLineDataPointList(lwPolyLine.dataList, isClosed);
        if (isClosed) {
            pathStr += " z";
        }
        return pathStr;
    }

    private static String buildPathFromPolyLineDataPointList(List<IDxfLwPolyLineDataPoint> dataList, boolean isClosedPath) {
        DxfVertex firstVertex = null;
        String pathStr = null;
        if (dataList.get(0) instanceof DxfVertex) {
            firstVertex = (DxfVertex) dataList.get(0);
        }
        if (firstVertex != null) {
            double firstX = firstVertex.getX();
            double firstY = firstVertex.getY();

            pathStr = "M " + DxfToSvgUtility.formatDouble(firstX) + " " + DxfToSvgUtility.formatDouble(firstY);
            DxfVertex prevVertex = firstVertex;

            List<IDxfLwPolyLineDataPoint> workList = new ArrayList<>(dataList);
            if (isClosedPath) {
                workList.add(workList.get(0));
            }

            int lastIndex = workList.size() - 1;
            int currentIndex = 1;
            while (currentIndex < workList.size()) {
                IDxfLwPolyLineDataPoint dp = workList.get(currentIndex);
                if (dp instanceof DxfBulge) {
                    DxfBulge b = (DxfBulge) dp;
                    IDxfLwPolyLineDataPoint nextDp = null;
                    if (currentIndex < (workList.size() - 1)) {
                        nextDp = workList.get(currentIndex + 1);
                    }
                    DxfVertex nextVertex = null;
                    if (nextDp instanceof DxfVertex) {
                        nextVertex = (DxfVertex) nextDp;
                    }
                    if ((nextDp != null) && (nextVertex != null)) {
                        pathStr += generatePathForBulge(b, prevVertex, nextVertex);
                    }
                    currentIndex++;
                    prevVertex = nextVertex;
                } else if (dp instanceof DxfVertex) {
                    DxfVertex v = (DxfVertex) dp;
                    prevVertex = v;
                    if (!isEndOfClosedPath(currentIndex, lastIndex, v, firstVertex, isClosedPath)) {
                        double x1 = v.getX();
                        double y1 = v.getY();
                        pathStr += " L " + DxfToSvgUtility.formatDouble(x1) + " " + DxfToSvgUtility.formatDouble(y1);
                        prevVertex = v;
                    }
                }
                currentIndex++;
            }
        }
        return pathStr;
    }

    private static String generatePathForBulge(DxfBulge b, DxfVertex prevVertex, DxfVertex nextVertex) {
        String pathStr = "";
        if (b.value == 0) {
            return pathStr;
        }
        int sweep = (b.value >= 0) ? 1 : 0;
        int large = 0;

        double angle = GeometryUtility.getAngleBetweenPoints(prevVertex, nextVertex);
        angle = GeometryUtility.round(angle, 6);
        double x1 = nextVertex.getX() - prevVertex.getX();
        double y1 = nextVertex.getY() - prevVertex.getY();
        double radius = Math.sqrt(Math.pow(x1, 2) + Math.pow(y1, 2));
        double bulgeValue = Math.abs(b.value);
        radius = .25 * radius * (bulgeValue + 1.0 / bulgeValue);
        DxfVertex centerPoint = GeometryUtility.getCenterPoint(prevVertex, nextVertex, radius);
        double angleViaCenter = GeometryUtility.getAngleFromPoints(prevVertex, centerPoint, nextVertex);
        angle = GeometryUtility.convertRadiansToDegrees(angle);
        angleViaCenter = GeometryUtility.convertRadiansToDegrees(angleViaCenter);
        bulgeValue = GeometryUtility.round(b.value, 6);
        bulgeValue = Math.abs(bulgeValue);

        if (angleViaCenter < 0) {
            sweep = 0;
            angleViaCenter = 360 + angle;
        }
        if (bulgeValue > 1) {
            large = 1;
        } else if (bulgeValue == 1) {
            large = 0;
        } else if ((angleViaCenter > 180) && (bulgeValue >= 0)) {
            large = 1;
        } else if (sweep == 1) {
            large = 0;
        }
        pathStr = " A " + DxfToSvgUtility.formatDouble(radius) + " " + DxfToSvgUtility.formatDouble(radius);
        pathStr += " 0.0 " + large + " " + sweep;
        pathStr += " " + DxfToSvgUtility.formatDouble(nextVertex.getX()) + " " +
                DxfToSvgUtility.formatDouble(nextVertex.getY());
        return pathStr;
    }

    protected void exportTextElement(Element parent, DxfEntity entity, String dxfTextString) {
        Element textElement = null;
        TextAttributes ta = TextConversionUtility.getTextAttributes(entity);

        if (ta.getHasValidText()) {
            String transformStr = TextConversionUtility.getTransformString(ta);

            textElement = parent.getOwnerDocument().createElement("text");
            parent.appendChild(textElement);

            textElement.setAttribute("font-size", DxfToSvgUtility.formatDouble(ta.getFontSize()));
            textElement.setAttribute("font-family", DEFAULT_FONT);
            textElement.setAttribute(SVG_TRANSFORM_ATTR, transformStr);
            textElement.setAttribute("id", getHandleId(ta.getId()));


            textElement.setAttribute("fill", CURRENT_COLOR);
            textElement.setAttribute("text-anchor", "start");
            textElement.setAttribute("writing-mode", "lr-tb");

            textElement.setAttribute("tab-index", "0");

            String textStr = "";
            if (ta.getPromptStr() != null) {
                textStr += ta.getPromptStr();
            }
            if (dxfTextString != null) {
                textStr += dxfTextString;
            }
            TextConversionUtility.addTextSpans(textElement, ta, textStr);
        }
    }

    private void initializeDefaultLineWidth(DxfDocument dxfDoc) {
        if (drawingIsInImperialUnits) {
            defaultLineWidth = config.defaultImperialLineWidth;
            defaultLineWidthValue = Double.parseDouble(defaultLineWidth);
        } else {
            double extMinX = dxfDoc.headerSection.variables.get("$EXTMIN").x;
            double extMaxX = dxfDoc.headerSection.variables.get("$EXTMAX").x;
            defaultLineWidthValue = Math.abs(extMinX - extMaxX) / METRIC_TO_PIXEL_FACTOR;
            defaultLineWidth = DxfToSvgUtility.formatDouble(defaultLineWidthValue);
        }
    }

    protected void initializeColorDictionary() {
        if (colorDictionary == null) {
            colorDictionary = new HashMap<>();
            colorDictionary.put(0, SVG_BLACK_HEX_VALUE);
            colorDictionary.put(1, "#FF0000");
            colorDictionary.put(2, "#FFFF00");
            colorDictionary.put(3, "#00FF00");
            colorDictionary.put(4, "#00FFFF");
            colorDictionary.put(5, "#0000FF");
            colorDictionary.put(6, "#FF00FF");
            colorDictionary.put(7, SVG_WHITE_HEX_VALUE);
            colorDictionary.put(8, "#414141");
            colorDictionary.put(9, "#808080");
            colorDictionary.put(10, "#FF000");
            colorDictionary.put(11, "#FFAAAA");
            colorDictionary.put(12, "#BD0000");
            colorDictionary.put(13, "#BD7E7E");
            colorDictionary.put(14, "#810000");
            colorDictionary.put(15, "#815656");
            colorDictionary.put(16, "#680000");
            colorDictionary.put(17, "#684545");
            colorDictionary.put(18, "#4F0000");
            colorDictionary.put(19, "#4F3535");
            colorDictionary.put(20, "#FF3F00");
            colorDictionary.put(21, "#FFBFAA");
            colorDictionary.put(22, "#BD2E00");
            colorDictionary.put(23, "#BD8D7E");
            colorDictionary.put(24, "#811F00");
            colorDictionary.put(25, "#816056");
            colorDictionary.put(26, "#681900");
            colorDictionary.put(27, "#684E45");
            colorDictionary.put(28, "#4F1300");
            colorDictionary.put(29, "#4F3B35");
            colorDictionary.put(30, "#FF7F00");
            colorDictionary.put(31, "#FFD4AA");
            colorDictionary.put(32, "#BD5E00");
            colorDictionary.put(33, "#BD9D7E");
            colorDictionary.put(34, "#814000");
            colorDictionary.put(35, "#816B56");
            colorDictionary.put(36, "#683400");
            colorDictionary.put(37, "#685645");
            colorDictionary.put(38, "#4F2700");
            colorDictionary.put(39, "#4F4235");
            colorDictionary.put(40, "#FFBF00");
            colorDictionary.put(41, "#FFEAAA");
            colorDictionary.put(42, "#BD8D00");
            colorDictionary.put(43, "#BDAD7E");
            colorDictionary.put(44, "#816000");
            colorDictionary.put(45, "#817656");
            colorDictionary.put(46, "#684E00");
            colorDictionary.put(47, "#685F45");
            colorDictionary.put(48, "#4F3B00");
            colorDictionary.put(49, "#4F4935");
            colorDictionary.put(50, "#FFFF00");
            colorDictionary.put(51, "#FFFFAA");
            colorDictionary.put(52, "#BDBD00");
            colorDictionary.put(53, "#BDBD7E");
            colorDictionary.put(54, "#818100");
            colorDictionary.put(55, "#818156");
            colorDictionary.put(56, "#686800");
            colorDictionary.put(57, "#686845");
            colorDictionary.put(58, "#4F4F00");
            colorDictionary.put(59, "#4F4F35");
            colorDictionary.put(60, "#BFFF00");
            colorDictionary.put(61, "#EAFFAA");
            colorDictionary.put(62, "#8DBD00");
            colorDictionary.put(63, "#ADBD7E");
            colorDictionary.put(64, "#608100");
            colorDictionary.put(65, "#768156");
            colorDictionary.put(66, "#4E6800");
            colorDictionary.put(67, "#5F6845");
            colorDictionary.put(68, "#3B4F00");
            colorDictionary.put(69, "#494F35");
            colorDictionary.put(70, "#7FFF00");
            colorDictionary.put(71, "#D4FFAA");
            colorDictionary.put(72, "#5EBD00");
            colorDictionary.put(73, "#9DBD7E");
            colorDictionary.put(74, "#408100");
            colorDictionary.put(75, "#6B8156");
            colorDictionary.put(76, "#346800");
            colorDictionary.put(77, "#566845");
            colorDictionary.put(78, "#274F00");
            colorDictionary.put(79, "#424F35");
            colorDictionary.put(80, "#3FFF00");
            colorDictionary.put(81, "#BFFFAA");
            colorDictionary.put(82, "#2EBD00");
            colorDictionary.put(83, "#8DBD7E");
            colorDictionary.put(84, "#1F8100");
            colorDictionary.put(85, "#608156");
            colorDictionary.put(86, "#196800");
            colorDictionary.put(87, "#4E6845");
            colorDictionary.put(88, "#134F00");
            colorDictionary.put(89, "#3B4F35");
            colorDictionary.put(90, "#00FF00");
            colorDictionary.put(91, "#AAFFAA");
            colorDictionary.put(92, "#00BD00");
            colorDictionary.put(93, "#7EBD7E");
            colorDictionary.put(94, "#008100");
            colorDictionary.put(95, "#568156");
            colorDictionary.put(96, "#006800");
            colorDictionary.put(97, "#456845");
            colorDictionary.put(98, "#004F00");
            colorDictionary.put(99, "#354F35");
            colorDictionary.put(100, "#00FF3F");
            colorDictionary.put(101, "#AAFFBF");
            colorDictionary.put(102, "#00BD2E");
            colorDictionary.put(103, "#7EBD8D");
            colorDictionary.put(104, "#00811F");
            colorDictionary.put(105, "#568160");
            colorDictionary.put(106, "#006819");
            colorDictionary.put(107, "#45684E");
            colorDictionary.put(108, "#004F13");
            colorDictionary.put(109, "#354F3B");
            colorDictionary.put(110, "#00FF7F");
            colorDictionary.put(111, "#AAFFD4");
            colorDictionary.put(112, "#00BD5E");
            colorDictionary.put(113, "#7EBD9D");
            colorDictionary.put(114, "#008140");
            colorDictionary.put(115, "#56816B");
            colorDictionary.put(116, "#006834");
            colorDictionary.put(117, "#456856");
            colorDictionary.put(118, "#004F27");
            colorDictionary.put(119, "#354F42");
            colorDictionary.put(120, "#00FFBF");
            colorDictionary.put(121, "#AAFFEA");
            colorDictionary.put(122, "#00BD8D");
            colorDictionary.put(123, "#7EBDAD");
            colorDictionary.put(124, "#008160");
            colorDictionary.put(125, "#568176");
            colorDictionary.put(126, "#00684E");
            colorDictionary.put(127, "#45685F");
            colorDictionary.put(128, "#004F3B");
            colorDictionary.put(129, "#354F49");
            colorDictionary.put(130, "#00FFFF");
            colorDictionary.put(131, "#AAFFFF");
            colorDictionary.put(132, "#00BDBD");
            colorDictionary.put(133, "#7EBDBD");
            colorDictionary.put(134, "#008181");
            colorDictionary.put(135, "#568181");
            colorDictionary.put(136, "#006868");
            colorDictionary.put(137, "#456868");
            colorDictionary.put(138, "#004F4F");
            colorDictionary.put(139, "#354F4F");
            colorDictionary.put(140, "#00BFFF");
            colorDictionary.put(141, "#AAEAFF");
            colorDictionary.put(142, "#008DBD");
            colorDictionary.put(143, "#7EADBD");
            colorDictionary.put(144, "#006081");
            colorDictionary.put(145, "#567681");
            colorDictionary.put(146, "#004E68");
            colorDictionary.put(147, "#455F68");
            colorDictionary.put(148, "#003B4F");
            colorDictionary.put(149, "#35494F");
            colorDictionary.put(150, "#007FFF");
            colorDictionary.put(151, "#AAD4FF");
            colorDictionary.put(152, "#005EBD");
            colorDictionary.put(153, "#7E9DBD");
            colorDictionary.put(154, "#004081");
            colorDictionary.put(155, "#566B81");
            colorDictionary.put(156, "#003468");
            colorDictionary.put(157, "#455668");
            colorDictionary.put(158, "#00274F");
            colorDictionary.put(159, "#35424F");
            colorDictionary.put(160, "#003FFF");
            colorDictionary.put(161, "#AABFFF");
            colorDictionary.put(162, "#002EBD");
            colorDictionary.put(163, "#7E8DBD");
            colorDictionary.put(164, "#001F81");
            colorDictionary.put(165, "#566081");
            colorDictionary.put(166, "#001968");
            colorDictionary.put(167, "#454E68");
            colorDictionary.put(168, "#00134F");
            colorDictionary.put(169, "#353B4F");
            colorDictionary.put(170, "#000FF");
            colorDictionary.put(171, "#AAAAFF");
            colorDictionary.put(172, "#0000BD");
            colorDictionary.put(173, "#7E7EBD");
            colorDictionary.put(174, "#000081");
            colorDictionary.put(175, "#565681");
            colorDictionary.put(176, "#000068");
            colorDictionary.put(177, "#454568");
            colorDictionary.put(178, "#00004F");
            colorDictionary.put(179, "#35354F");
            colorDictionary.put(180, "#3F00FF");
            colorDictionary.put(181, "#BFAAFF");
            colorDictionary.put(182, "#2E00BD");
            colorDictionary.put(183, "#8D7EBD");
            colorDictionary.put(184, "#1F0081");
            colorDictionary.put(185, "#605681");
            colorDictionary.put(186, "#190068");
            colorDictionary.put(187, "#4E4568");
            colorDictionary.put(188, "#13004F");
            colorDictionary.put(189, "#3B354F");
            colorDictionary.put(190, "#7F00FF");
            colorDictionary.put(191, "#D4AAFF");
            colorDictionary.put(192, "#5E00BD");
            colorDictionary.put(193, "#9D7EBD");
            colorDictionary.put(194, "#400081");
            colorDictionary.put(195, "#6B5681");
            colorDictionary.put(196, "#340068");
            colorDictionary.put(197, "#564568");
            colorDictionary.put(198, "#27004F");
            colorDictionary.put(199, "#42354F");
            colorDictionary.put(200, "#BF00FF");
            colorDictionary.put(201, "#EAAAFF");
            colorDictionary.put(202, "#8D00BD");
            colorDictionary.put(203, "#AD7EBD");
            colorDictionary.put(204, "#600081");
            colorDictionary.put(205, "#765681");
            colorDictionary.put(206, "#4E0068");
            colorDictionary.put(207, "#5F4568");
            colorDictionary.put(208, "#3B004F");
            colorDictionary.put(209, "#49354F");
            colorDictionary.put(210, "#FF00FF");
            colorDictionary.put(211, "#FFAAFF");
            colorDictionary.put(212, "#BD00BD");
            colorDictionary.put(213, "#BD7EBD");
            colorDictionary.put(214, "#810081");
            colorDictionary.put(215, "#815681");
            colorDictionary.put(216, "#680068");
            colorDictionary.put(217, "#684568");
            colorDictionary.put(218, "#4F004F");
            colorDictionary.put(219, "#4F354F");
            colorDictionary.put(220, "#FF00BF");
            colorDictionary.put(221, "#FFAAEA");
            colorDictionary.put(222, "#BD008D");
            colorDictionary.put(223, "#BD7EAD");
            colorDictionary.put(224, "#810060");
            colorDictionary.put(225, "#815676");
            colorDictionary.put(226, "#68004E");
            colorDictionary.put(227, "#68455F");
            colorDictionary.put(228, "#4F003B");
            colorDictionary.put(229, "#4F3549");
            colorDictionary.put(230, "#FF007F");
            colorDictionary.put(231, "#FFAAD4");
            colorDictionary.put(232, "#BD005E");
            colorDictionary.put(233, "#BD7E9D");
            colorDictionary.put(234, "#810040");
            colorDictionary.put(235, "#81566B");
            colorDictionary.put(236, "#680034");
            colorDictionary.put(237, "#684556");
            colorDictionary.put(238, "#4F0027");
            colorDictionary.put(239, "#4F3542");
            colorDictionary.put(240, "#FF003F");
            colorDictionary.put(241, "#FFAABF");
            colorDictionary.put(242, "#BD002E");
            colorDictionary.put(243, "#BD7E8D");
            colorDictionary.put(244, "#81001F");
            colorDictionary.put(245, "#815660");
            colorDictionary.put(246, "#680019");
            colorDictionary.put(247, "#68454E");
            colorDictionary.put(248, "#4F0013");
            colorDictionary.put(249, "#4F353B");
            colorDictionary.put(250, "#333333");
            colorDictionary.put(251, "#505050");
            colorDictionary.put(252, "#696969");
            colorDictionary.put(253, "#828282");
            colorDictionary.put(254, "#BEBEBE");
            colorDictionary.put(255, SVG_WHITE_HEX_VALUE);
        }
    }

    protected void initializeLayerDictionary(List<DxfLayer> layers) {
        layerDictionary = new HashMap<>();

        for (DxfLayer layer : layers) {
            if (layer.layerName != null) {
                layerDictionary.put(layer.layerName, layer);
            }
        }
    }

    protected void initializeLineStyleDictionary(List<DxfLType> lineTypes) {
        lineTypeDictionary = new HashMap<>();

        for (DxfLType lineType : lineTypes) {
            if (StringUtil.isBlankOrNull(lineType.lineTypeName)) {
                continue;
            }
            lineTypeDictionary.put(lineType.lineTypeName, lineType);
        }
    }

    protected void initializeLayerElementDictionary(Document svgDoc, List<DxfLayer> layers) {
        layerElementDictionary = new HashMap<>();

        for (DxfLayer layer : layers) {
            String key = getKey(layer.layerName);
            if (!layerElementDictionary.containsKey(key)) {
                Element el = svgDoc.createElement("g");
                el.setAttribute("groupmode", "layer");
                el.setAttribute("label", key);
                el.setAttribute("id", key);
                el.setAttribute(SVG_STROKE_ATTR, CURRENT_COLOR);
                el.setAttribute("fill", "none");
                el.setAttribute(SVG_STROKE_WIDTH_ATTR, getStrokeWidthFromLineWeightEnum(layer.lineWeightEnumValue));
                el.setAttribute("color", getColor(layer.colorNumber));
                layerElementDictionary.put(key, el);
            }
        }
    }

    protected void initializeBlockDictionary(List<DxfBlock> blocks) {
        blockDictionary = new HashMap<>();

        for (DxfBlock block : blocks) {
            String key = DxfToSvgUtility.getDictionaryKeyForName(block.name);
            if (!blockDictionary.containsKey(key)) {
                blockDictionary.put(key, block);
            }
        }
    }

    protected void initializeStrokeWidthDictionary() {
        strokeWidthDictionary = new HashMap<>();
        strokeWidthDictionary.put(1, "0.00mm");
        strokeWidthDictionary.put(2, "0.05mm");
        strokeWidthDictionary.put(3, "0.09mm");
        strokeWidthDictionary.put(4, "0.13mm");
        strokeWidthDictionary.put(5, "0.15mm");
        strokeWidthDictionary.put(6, "0.18mm");
        strokeWidthDictionary.put(7, "0.20mm");
        strokeWidthDictionary.put(8, "0.25mm");
        strokeWidthDictionary.put(9, "0.30mm");
        strokeWidthDictionary.put(10, "0.35mm");
        strokeWidthDictionary.put(11, "0.40mm");
        strokeWidthDictionary.put(12, "0.50mm");
        strokeWidthDictionary.put(13, "0.53mm");
        strokeWidthDictionary.put(14, "0.60mm");
        strokeWidthDictionary.put(15, "0.70mm");
        strokeWidthDictionary.put(16, "0.80mm");
        strokeWidthDictionary.put(17, "0.90mm");
        strokeWidthDictionary.put(18, "1.00mm");
        strokeWidthDictionary.put(19, "1.06mm");
        strokeWidthDictionary.put(20, "1.20mm");
        strokeWidthDictionary.put(21, "1.40mm");
        strokeWidthDictionary.put(22, "1.58mm");
        strokeWidthDictionary.put(23, "2.00mm");
        strokeWidthDictionary.put(24, "2.11mm");
    }

    protected void initializeObjectDictionary(List<DxfObject> objects) {
        objectDictionary = new HashMap<>();
        for (DxfObject obj : objects) {
            if (obj.handle != null) {
                String key = obj.handle;
                if (!blockDictionary.containsKey(key)) {
                    objectDictionary.put(key, obj);
                }
            }
        }
    }

    protected void addGeometryAttributes(Element path, double area, double perimeter) {

        // Discrepancy report uses values from data-logicole-area and data-logicole-perimeter to compare
        // against database values (seeded from DMLSS)
        //        data-logicole-area is always in square feet
        //        data-logicole-perimeter is always in feet
        //
        //
        //        For CONUS
        //        data-logicole-dxf-area is in square inches
        //        data-logicole-fmt-area is in sq. ft.
        //        data-logicole-dxf-perimeter is in inches
        //        data-logicole-fmt-perimeter is in ft and inches
        //
        //        For OCONUS
        //        data-logicole-dxf-area is in square meters
        //        data-logicole-fmt-area is in sq. meters
        //        data-logicole-dxf-perimeter is in meters
        //        data-logicole-fmt-perimeter is in meters


        String areaStr = DxfToSvgUtility.formatDouble(area);
        String perimeterStr = DxfToSvgUtility.formatDouble(perimeter);
        path.setAttribute(config.dxfAreaAttributeName, areaStr);
        path.setAttribute(config.dxfPerimeterAttributeName, perimeterStr);

        String logicoleAreaStr = null;
        String logicolePerimeterStr = null;

        if (drawingIsInImperialUnits) {
            logicoleAreaStr = String.format("%.6f", convertSquareInchesToSquareFeet(area));
            logicolePerimeterStr = String.format("%.6f", convertInchesToFeet(perimeter));
        } else {
            double impArea = area * SQUARE_FEET_PER_SQUARE_METER;
            double impPerimeter = perimeter * FEET_PER_METER;
            logicoleAreaStr = DxfToSvgUtility.formatDouble(impArea);
            logicolePerimeterStr = DxfToSvgUtility.formatDouble(impPerimeter);
        }
        path.setAttribute(config.logicoleAreaAttributeName, logicoleAreaStr);
        path.setAttribute(config.logicolePerimeterAttributeName, logicolePerimeterStr);

        areaStr = formatArea(area);
        perimeterStr = formatPerimeter(perimeter);
        path.setAttribute(config.formattedAreaAttributeName, areaStr);
        path.setAttribute(config.formattedPerimeterAttributeName, perimeterStr);
    }

    protected static boolean isClosedPath(int polyLineFlag) {
        return ((polyLineFlag & 1) == 1);
    }

    public static boolean isEndOfClosedPath(int currentIndex, int lastIndex, DxfVertex v1, DxfVertex v2, boolean isClosedPath) {
        boolean endOfClosedPath = false;
        if ((currentIndex == lastIndex) && (isClosedPath)) {
            endOfClosedPath = ((v1.getX().equals(v2.getX())) && (v1.getY().equals(v2.getY())));
        }
        return endOfClosedPath;
    }

    protected String getKey(String name) {
        return (name == null) ? "0" : name;
    }

    public double convertSquareInchesToSquareFeet(double squareInches) {
        return (squareInches / 144);
    }

    public double convertInchesToFeet(double inches) {
        return (inches / 12);
    }

    public String formatArea(double area) {
        if (drawingIsInImperialUnits) {
            double squareFeet = (area / 144);
            return String.format("%.6f sq. ft.", squareFeet);
        } else {
            return String.format("%.6f sq. m.", area);
        }
    }

    public String formatPerimeter(double perimeter) {
        if (drawingIsInImperialUnits) {
            int feet = (int) perimeter / 12;
            int inches = (int) (perimeter % 12);
            return String.format("%d'-%d\"", feet, inches);
        } else {
            return String.format("%.6f m.", perimeter);
        }
    }

    public boolean drawingHasLayer(String layerName) {
        return layerElementDictionary.containsKey(layerName);
    }

    public RoomLookupManager assignRoomNamesAndNumbers(IConversionMessageCallback msgCallback, 
            DxfDocument dxfDoc, DxfToSvgConversionConfiguration config) {
        
        RoomAssignmentManager ram = new RoomAssignmentManager(dxfDoc, msgCallback, config, layerElementDictionary);
        ram.assignRoomNamesAndNumbers();
        RoomLookupManager rlm = new RoomLookupManager(msgCallback, config, layerElementDictionary);
        rlm.buildRoomLookup();
        return rlm;
    }

    public static String getHandleId(String id) {
        return DxfToSvgUtility.getDictionaryKeyForName(id);
    }


    protected String getViewBoxString(DxfVertex extmin, DxfVertex extmax) {
        //viewBox = $EXTMIN.x($EXTMAX.y * -1)((Math.Abs($EXTMIN.x)) + $EXTMAX.y)((Math.Abs($EXTMIN.y)) + $EXTMAX.y)

        double x = extmin.getX();
        double y = extmax.getY() * -1;
        double width = computeWidth(extmin.getX(), extmax.getX());
        double height = computeHeight(extmin.getY(), extmax.getY());
        StringBuilder sb = new StringBuilder();
        sb.append(x);
        sb.append(" ");
        sb.append(y);
        sb.append(" ");
        sb.append(width);
        sb.append(" ");
        sb.append(height);
        return sb.toString();
    }


    protected double computeWidth(double minX, double maxX) {
        double width = 0;
        if (((minX > 0) && (maxX > 0)) || ((minX < 0) && (maxX < 0))) {
            width = Math.abs(maxX - minX);
        } else {
            width = Math.abs(minX) + Math.abs(maxX);
        }
        return width;
    }


    protected double computeHeight(double minY, double maxY) {
        double height = 0;
        if (((minY > 0) && (maxY > 0)) || ((minY < 0) && (maxY < 0))) {
            height = Math.abs(maxY - minY);
        } else {
            height = Math.abs(minY) + Math.abs(maxY);
        }
        return height;
    }


    protected String getLineStyleString(String lineTypeName, boolean isBlockEntity) {
        String lineStyle = "";
        String key = lineTypeName;
        if (!StringUtil.isBlankOrNull(key)) {
            DxfLType lineType = lineTypeDictionary.get(key);
            if (lineType != null) {
                for (int i = 0; i < lineType.elements.size(); i++) {
                    DxfLTypeElement element = lineType.elements.get(i);
                    double scale = (isBlockEntity) ? 19.2 : 96;
                    lineStyle += DxfToSvgUtility.formatDouble(Math.abs(element.dashDotSpaceLength * scale)) + ", ";
                }
                if (StringUtil.isBlankOrNull(lineStyle)) {
                    lineStyle = lineStyle.trim();
                    if (lineStyle.endsWith(",")) {
                        lineStyle = lineStyle.substring(0, lineStyle.length() - 1).trim();
                    }
                    lineStyle = "stroke-dasharray: " + lineStyle;
                }
            }
        }
        return lineStyle;
    }

    protected void computeMinAndMaxExtents(DxfDocument doc, DxfVertex extmin, DxfVertex extmax) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;
        double maxY = Double.MIN_VALUE;

        for (DxfEntity entity : doc.entitiesSection.entities) {
            if (entity.isInvisibleFlag != 0) {
                continue;
            }
            if (entity.isPaperSpaceFlag != 0) {
                continue;
            }
            Area a = EntityAreaUtility.getAreaGeometryForEntity(entity);
            if (Objects.nonNull(a)) {
                Rectangle2D bounds = a.getBounds2D();
                if (bounds.getMinX() < minX) {
                    minX = bounds.getMinX();
                }
                if (bounds.getMinY() < minY) {
                    minY = bounds.getMinY();
                }
                if (bounds.getMaxX() > maxX) {
                    maxX = bounds.getMaxX();
                }
                if (bounds.getMaxY() > maxY) {
                    maxY = bounds.getMaxY();
                }
            }
        }
        extmin.setX(minX);
        extmin.setY(minY);
        extmax.setX(maxX);
        extmax.setY(maxY);
    }

}
