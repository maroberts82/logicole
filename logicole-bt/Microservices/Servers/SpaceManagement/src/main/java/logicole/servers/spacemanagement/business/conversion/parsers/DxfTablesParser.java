package logicole.servers.spacemanagement.business.conversion.parsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.DxfXData;
import logicole.servers.spacemanagement.business.conversion.models.tables.*;

import java.util.Objects;

public class DxfTablesParser {
    public static final String ENDTAB = "ENDTAB";

    public DxfGroup parseTables(DxfParser p) {
        DxfGroup grp = null;
        boolean looping = true;
        while (looping) {
            grp = p.getNextGroup();
            if ((grp == null) || (grp.isGroup(0, "EOF"))) {
                break;
            }
            if (grp.code == 0) {
                switch (grp.value.toString()) {
                    case "ENDSEC":
                    case "SECTION":
                        looping = false;
                        break;
                    case "TABLE":
                        grp = parseTable(p);
                        break;
                    default:
                        break;
                }
            }
        }
        return grp;
    }

    protected static DxfGroup parseTable(DxfParser p) {
        DxfGroup grp = p.getNextGroup();

        while (!grp.valueMatches("EOF")) {
            switch (grp.code) {
                case 2:
                    String tableName = grp.value.toString();
                    p.onSubsectionChanged(tableName);
                    switch (tableName) {
                        case "DIMSTYLE":
                            grp = parseDimStyle(p);
                            break;
                        case "LAYER":
                            grp = parseLayer(p);
                            break;
                        case "LTYPE":
                            grp = parseLType(p);
                            break;
                        case "VPORT":
                            grp = parseVPort(p);
                            break;
                        case "BLOCK_RECORD":
                            grp = parseBlockRecords(p);
                            break;
                        case "APPID":
                        case "STYLE":
                        case "UCS":
                        case "VIEW":
                        default:
                            break;
                    }
                    break;
                case 0:
                default:
                    break;
            }
            if (grp.isGroup(0, "ENDSEC")) {
                break;
            }
            grp = p.getNextGroup();
        }
        return grp;
    }

    private static DxfGroup parseDimStyle(DxfParser p) {
        DxfGroup grp = p.getNextGroup();
        DxfDocument doc = p.getDxfDocument();
        DxfDimStyle dimStyle = new DxfDimStyle();

        while (!grp.valueMatches("EOF")) {
            switch (grp.code) {
                case 2:
                    dimStyle.dimensionStyleName = grp.value.toString();
                    break;
                case 70:
                    dimStyle.standardFlagValues = (Integer) grp.value;
                    break;
                case 3:
                    dimStyle.DIMPOST = (Integer) grp.value;
                    break;
                case 4:
                    dimStyle.DIMAPOST = (Integer) grp.value;
                    break;
                case 5:
                    dimStyle.handle = grp.value.toString();
                    break;
                case 40:
                    dimStyle.DIMSCALE = (Double) grp.value;
                    break;
                case 41:
                    dimStyle.DIMASZ = (Double) grp.value;
                    break;
                case 42:
                    dimStyle.DIMEXO = (Double) grp.value;
                    break;
                case 43:
                    dimStyle.DIMDLI = (Double) grp.value;
                    break;
                case 44:
                    dimStyle.DIMEXE = (Double) grp.value;
                    break;
                case 45:
                    dimStyle.DIMRND = (Double) grp.value;
                    break;
                case 46:
                    dimStyle.DIMDLE = (Double) grp.value;
                    break;
                case 47:
                    dimStyle.DIMTP = (Double) grp.value;
                    break;
                case 48:
                    dimStyle.DIMTM = (Double) grp.value;
                    break;
                case 140:
                    dimStyle.DIMTXT = (Double) grp.value;
                    break;
                case 141:
                    dimStyle.DIMCEN = (Double) grp.value;
                    break;
                case 142:
                    dimStyle.DIMTSZ = (Double) grp.value;
                    break;
                case 143:
                    dimStyle.DIMALTF = (Double) grp.value;
                    break;
                case 144:
                    dimStyle.DIMLFAC = (Double) grp.value;
                    break;
                case 145:
                    dimStyle.DIMTVP = (Double) grp.value;
                    break;
                case 146:
                    dimStyle.DIMTFAC = (Double) grp.value;
                    break;
                case 147:
                    dimStyle.DIMGAP = (Double) grp.value;
                    break;
                case 148:
                    dimStyle.DIMALTRND = (Double) grp.value;
                    break;
                case 71:
                    dimStyle.DIMTOL = (Integer) grp.value;
                    break;
                case 72:
                    dimStyle.DIMLIM = (Integer) grp.value;
                    break;
                case 73:
                    dimStyle.DIMTIH = (Integer) grp.value;
                    break;
                case 74:
                    dimStyle.DIMTOH = (Integer) grp.value;
                    break;
                case 75:
                    dimStyle.DIMSE1 = (Integer) grp.value;
                    break;
                case 76:
                    dimStyle.DIMSE2 = (Integer) grp.value;
                    break;
                case 77:
                    dimStyle.DIMTAD = (Integer) grp.value;
                    break;
                case 78:
                    dimStyle.DIMZIN = (Integer) grp.value;
                    break;
                case 79:
                    dimStyle.DIMAZIN = (Integer) grp.value;
                    break;
                case 170:
                    dimStyle.DIMALT = (Integer) grp.value;
                    break;
                case 171:
                    dimStyle.DIMALTD = (Integer) grp.value;
                    break;
                case 172:
                    dimStyle.DIMTOFL = (Integer) grp.value;
                    break;
                case 173:
                    dimStyle.DIMSAH = (Integer) grp.value;
                    break;
                case 174:
                    dimStyle.DIMTIX = (Integer) grp.value;
                    break;
                case 175:
                    dimStyle.DIMSOXD = (Integer) grp.value;
                    break;
                case 176:
                    dimStyle.DIMDLRD = (Integer) grp.value;
                    break;
                case 177:
                    dimStyle.DIMCLRE = (Integer) grp.value;
                    break;
                case 178:
                    dimStyle.DIMCLRT = (Integer) grp.value;
                    break;
                case 179:
                    dimStyle.DIMADEC = (Integer) grp.value;
                    break;
                case 270:
                    dimStyle.DIMUNIT = (Integer) grp.value;
                    break;
                case 271:
                    dimStyle.DIMDEC = (Integer) grp.value;
                    break;
                case 272:
                    dimStyle.DIMTDEC = (Integer) grp.value;
                    break;
                case 273:
                    dimStyle.DIMALTU = (Integer) grp.value;
                    break;
                case 274:
                    dimStyle.DIMALTTD = (Integer) grp.value;
                    break;
                case 275:
                    dimStyle.DIMAUNIT = (Integer) grp.value;
                    break;
                case 276:
                    dimStyle.DIMKFRAC = (Integer) grp.value;
                    break;
                case 277:
                    dimStyle.DIMLUNIT = (Integer) grp.value;
                    break;
                case 278:
                    dimStyle.DIMDSEP = (Integer) grp.value;
                    break;
                case 279:
                    dimStyle.DIMTMOVE = (Integer) grp.value;
                    break;
                case 280:
                    dimStyle.DIMJUST = (Integer) grp.value;
                    break;
                case 281:
                    dimStyle.DIMSD1 = (Integer) grp.value;
                    break;
                case 282:
                    dimStyle.DIMSD2 = (Integer) grp.value;
                    break;
                case 283:
                    dimStyle.DIMTOLJ = (Integer) grp.value;
                    break;
                case 284:
                    dimStyle.DIMTZIN = (Integer) grp.value;
                    break;
                case 285:
                    dimStyle.DIMALTZ = (Integer) grp.value;
                    break;
                case 286:
                    dimStyle.DIMALTTZ = (Integer) grp.value;
                    break;
                case 287:
                    dimStyle.DIMFIT = (Integer) grp.value;
                    break;
                case 288:
                    dimStyle.DIMUPT = (Integer) grp.value;
                    break;
                case 340:
                    dimStyle.DIMTXSTY = grp.value.toString();
                    break;
                case 341:
                    dimStyle.DIMLDRBLK = grp.value.toString();
                    break;
                case 342:
                    dimStyle.DIMBLK = grp.value.toString();
                    break;
                case 343:
                    dimStyle.DIMBLK1 = grp.value.toString();
                    break;
                case 344:
                    dimStyle.DIMBLK2 = grp.value.toString();
                    break;
                case 371:
                    dimStyle.DIMLWD = (Integer) grp.value;
                    break;
                case 372:
                    dimStyle.DIMLWE = (Integer) grp.value;
                    break;
                case 0:
                    if (grp.valueMatches("DIMSTYLE")) {
                        doc.tablesSection.dimStyles.add(dimStyle);
                        dimStyle = new DxfDimStyle();
                    }
                    break;
                default:
                    break;

            }
            if (grp.isGroup(0, ENDTAB)) {
                doc.tablesSection.dimStyles.add(dimStyle);
                break;
            }
            grp = p.getNextGroup();
        }
        return grp;
    }

    private static DxfGroup parseLayer(DxfParser p) {
        DxfGroup grp = p.getNextGroup();
        DxfDocument doc = p.getDxfDocument();
        DxfLayer layer = new DxfLayer();

        while (!grp.valueMatches("EOF")) {
            switch (grp.code) {
                case 2:
                    layer.layerName = grp.value.toString();
                    break;
                case 5:
                    layer.handle = grp.value.toString();
                    break;
                case 70:
                    layer.standardFlags = (Integer) grp.value;
                    break;
                case 62:
                    layer.colorNumber = (Integer) grp.value;
                    break;
                case 6:
                    layer.lineTypeName = grp.value.toString();
                    break;
                case 290:
                    layer.plottingFlag = (Integer) grp.value;
                    break;
                case 370:
                    layer.lineWeightEnumValue = (Integer) grp.value;
                    break;
                case 390:
                    layer.hardPointerId = grp.value.toString();
                    break;
                case 0:
                    if (grp.valueMatches("LAYER")) {
                        doc.tablesSection.layers.add(layer);
                        layer = new DxfLayer();
                    }
                    break;
                default:
                    break;

            }
            if (grp.isGroup(0, ENDTAB)) {
                doc.tablesSection.layers.add(layer);
                break;

            }
            grp = p.getNextGroup();
        }
        return grp;
    }

    private static DxfGroup parseLType(DxfParser p) {
        DxfGroup grp = p.getNextGroup();
        DxfDocument doc = p.getDxfDocument();
        DxfLType ltype = new DxfLType();

        DxfLTypeElement currentElement = null;
        DxfVertex currentVertex = null;

        while (!grp.valueMatches("EOF")) {
            switch (grp.code) {
                case 2:
                    ltype.lineTypeName = grp.value.toString();
                    break;
                case 70:
                    ltype.standardFlagValues = (Integer) grp.value;
                    break;
                case 3:
                    ltype.descriptiveText = grp.value.toString();
                    break;
                case 72:
                    ltype.alignmentCode = (Integer) grp.value;
                    break;
                case 73:
                    ltype.numberOfElements = (Integer) grp.value;
                    break;
                case 40:
                    ltype.patternLength = (Double) grp.value;
                    break;
                case 49:
                    if (currentElement != null) {
                        ltype.elements.add(currentElement);
                    }
                    currentElement = new DxfLTypeElement();
                    currentElement.dashDotSpaceLength = (Double) grp.value;
                    break;
                case 74:
                    currentElement.complexLineTypeElementType = (Integer) grp.value;
                    break;
                case 75:
                    currentElement.shapeNumber = (Integer) grp.value;
                    break;
                case 340:
                    currentElement.pointerToStyleObject = grp.value.toString();
                    break;
                case 46:
                    currentElement.scaleValue = (Double)grp.value;
                    break;
                case 50:
                    currentElement.relativeOrAbsolute = (Double)grp.value;
                    break;
                case 44:
                    currentVertex = new DxfVertex();
                    currentVertex.setX((Double) grp.value);
                    break;
                case 45:
                    if (Objects.isNull(currentVertex)) {
                        currentVertex = new DxfVertex();
                    }
                    // Fortify Note: A null check for currentVertex is happening above. This finding should be suppressed.
                    currentVertex.setY((Double) grp.value);
                    currentElement.vertexList.add(currentVertex);
                    break;
                case 9:
                    currentElement.textString = grp.value.toString();
                    break;
                case 0:
                    if (currentElement != null) {
                        ltype.elements.add(currentElement);
                    }
                    if (grp.valueMatches("LTYPE")) {
                        // store previous and allocate a new one
                        doc.tablesSection.lTypes.add(ltype);
                        ltype = new DxfLType();
                        currentElement = null;
                    }
                    break;
                default:
                    break;
            }
            if (grp.isGroup(0, ENDTAB)) {
                doc.tablesSection.lTypes.add(ltype);
                break;
            }
            grp = p.getNextGroup();
        }
        return grp;
    }

    private static DxfGroup parseVPort(DxfParser p) {
        DxfGroup grp = p.getNextGroup();
        DxfDocument doc = p.getDxfDocument();
        DxfVport viewport = null;

        while (!grp.valueMatches("EOF")) {
            switch (grp.code) {
                case 5:
                    if (viewport != null) {
                        doc.tablesSection.viewports.add(viewport);
                    }
                    viewport = new DxfVport();
                    viewport.handle = grp.value.toString();
                    break;
                case 2:
                    viewport.viewportName = grp.value.toString();
                    break;
                case 70:
                    viewport.standardFlagValues = (Integer) grp.value;
                    break;
                case 10:
                    viewport.lowerLeftCorner = DxfVertex.parseVertex(p, grp);
                    break;
                case 11:
                    viewport.upperRightCorner = DxfVertex.parseVertex(p, grp);
                    break;
                case 12:
                    viewport.viewCenterPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 13:
                    viewport.snapBasePoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 14:
                    viewport.snapSpacing = DxfVertex.parseVertex(p, grp);
                    break;
                case 15:
                    viewport.gridSpacing = DxfVertex.parseVertex(p, grp);
                    break;
                case 16:
                    viewport.viewDirection = DxfVertex.parseVertex(p, grp);
                    break;
                case 17:
                    viewport.viewTargetPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 40:
                    viewport.viewHeight = (Double) grp.value;
                    break;
                case 41:
                    viewport.viewportAspectRatio = (Double) grp.value;
                    break;
                case 42:
                    viewport.lensLength = (Double) grp.value;
                    break;
                case 43:
                    viewport.frontClippingPlane = (Double) grp.value;
                    break;
                case 44:
                    viewport.backClippingPlane = (Double) grp.value;
                    break;
                case 50:
                    viewport.snapRotationAngle = (Double) grp.value;
                    break;
                case 51:
                    viewport.viewTwistAngle = (Double) grp.value;
                    break;
                case 68:
                    viewport.appStatusField = (Integer) grp.value;
                    break;
                case 69:
                    viewport.appId = (Integer) grp.value;
                    break;
                case 71:
                    viewport.viewMode = (Integer) grp.value;
                    break;
                case 72:
                    viewport.circleZoomPercent = (Integer) grp.value;
                    break;
                case 73:
                    viewport.fastZoomSetting = (Integer) grp.value;
                    break;
                case 74:
                    viewport.ucsiconSetting = (Integer) grp.value;
                    break;
                case 75:
                    viewport.snapEnabled = (Integer) grp.value;
                    break;
                case 76:
                    viewport.gridEnabled = (Integer) grp.value;
                    break;
                case 77:
                    viewport.snapStyle = (Integer) grp.value;
                    break;
                case 78:
                    viewport.snapIsoPair = (Integer) grp.value;
                    break;
                case 281:
                    viewport.renderMode = (Integer) grp.value;
                    break;
                case 65:
                    viewport.ucsvpValue = (Integer) grp.value;
                    break;
                case 110:
                    viewport.ucsOrigin = DxfVertex.parseVertex(p, grp);
                    break;
                case 111:
                    viewport.ucsXaxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 112:
                    viewport.ucsYaxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 79:
                    viewport.orthographicTypeOfUcs = (Integer) grp.value;
                    break;
                case 146:
                    viewport.elevation = (Double) grp.value;
                    break;
                case 345:
                    viewport.handleOfNamedUcs = grp.value.toString();
                    break;
                case 346:
                    viewport.handleOfOrthographicUcs = grp.value.toString();
                    break;
                case 100:
                    viewport.subclassName = grp.value.toString();
                    break;
                default:
                    break;

            }
            if (grp.isGroup(0, "ENDTAB")) {
                doc.tablesSection.viewports.add(viewport);
                break;

            }
            grp = p.getNextGroup();
        }
        return grp;
    }


    private static DxfGroup parseBlockRecords(DxfParser p) {
        DxfGroup grp = p.getNextGroup();
        DxfDocument doc = p.getDxfDocument();
        DxfBlockRecord br = new DxfBlockRecord();

        boolean readingBlockRecord = true;
        int code1002Count = 0;
        DxfXData xdata = null;

        while (readingBlockRecord) {
            switch (grp.code) {
                case 100:
                    br.subclassMarker = grp.value.toString();
                    break;
                case 2:
                    br.tableName = grp.value.toString();
                    br.blockName = grp.value.toString();
                    break;
                case 5:
                    br.handle = grp.value.toString();
                    break;
                case 340:
                    br.hardPointerId = grp.value.toString();
                    break;
                case 310:
                    br.binaryDataInHex += grp.value.toString();
                    break;
                case 1001:
                    xdata = new DxfXData();
                    xdata.applicationName = grp.value.toString();
                    break;
                case 1000:
                    xdata.data = grp.value.toString();
                    br.xData.add(xdata);
                    break;
                case 1002:
                    if (code1002Count == 0) {
                        br.beginXData = grp.value.toString();
                    } else {
                        br.endXData = grp.value.toString();
                    }
                    code1002Count++;
                    break;
                case 1070:
                    br.autodeskDesignCenterNumber = (Integer) grp.value;
                    break;
                case 1071:
                    br.insertUnits = (Integer) grp.value;
                    break;
                default:
                    break;

            }
            grp = p.getNextGroup();
            if (grp.code == 0) {
                doc.tablesSection.blockRecords.add(br);
                br = new DxfBlockRecord();
                if (!grp.isGroup(0, "BLOCK_RECORD")) {
                    p.rewindToPreviousGroup();
                    break;
                }
            }
        }
        return grp;
    }
}
