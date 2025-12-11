package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfBulge;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.hatch.*;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DxfHatchParser {
    public static final int POLYLINE_BOUNDARY_TYPE_FLAG = 2;
    public static final int LINE_EDGE_TYPE = 1;
    public static final int CIRCULAR_ARC_EDGE_TYPE = 2;
    public static final int ELLIPTIC_ARC_EDGE_TYPE = 3;
    public static final int SPLINE_EDGE_TYPE = 4;

    public static final DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseHatch(DxfParser p, List<DxfEntity> entities) {
        DxfHatch entity = new DxfHatch();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        boolean assignedElevationPoint = false;

        while (true) {
            switch (grp.code) {
                case 100:
                    entity.subclassMarker = grp.value.toString();
                    break;
                case 10:
                    DxfVertex v = DxfVertex.parseVertex(p, grp);
                    if (assignedElevationPoint) {
                        entity.seedPoints.add(v);
                    } else {
                        entity.elevationPoint = v;
                        assignedElevationPoint = true;
                    }
                    break;
                case 210:
                    entity.extrusionDirection = DxfVertex.parseVertex(p, grp);
                    break;
                case 2:
                    entity.hatchPatternName = grp.value.toString();
                    break;
                case 70:
                    entity.solidFillFlag = (Integer) grp.value;
                    break;
                case 71:
                    entity.associativityFlag = (Integer) grp.value;
                    break;
                case 91:
                    entity.numberOfBoundaryPaths = (Integer) grp.value;
                    break;
                case 92:
                    List<DxfHatchBoundaryPath> hbpList = parseBoundaryPathData(p, grp);
                    entity.boundaryPathData.addAll(hbpList);
                    break;
                case 75:
                    entity.hatchStyle = (Integer) grp.value;
                    break;
                case 76:
                    entity.hatchPatternType = (Integer) grp.value;
                    break;
                case 52:
                    entity.hatchPatternAngle = (Double) grp.value;
                    break;
                case 41:
                    entity.hatchPatternScale = (Double) grp.value;
                    break;
                case 77:
                    entity.hatchPatternDoubleFlag = (Integer) grp.value;
                    break;
                case 78:
                    entity.numberOfPatternDefinitionLines = (Integer) grp.value;
                    break;
                case 53:
                    DxfHatchPatternLine hpl = parsePatternLine(p, grp);
                    entity.patternLineData.add(hpl);
                    break;
                case 47:
                    entity.pixelSize = (Double) grp.value;
                    break;
                case 98:
                    entity.numberOfSeedPoints = (Integer) grp.value;
                    break;
                case 0:
                    break;
                default:
                    dxfCommonEntityParser.parseCommonEntityGroup(p, entity);
                    break;
            }
            if (grp.code == 0) {
                entities.add(entity);
                break;
            } else {
                grp = p.getNextGroup();
            }
        }
        return grp;
    }

    private static List<DxfHatchBoundaryPath> parseBoundaryPathData(DxfParser p, DxfGroup grp) {
        List<DxfHatchBoundaryPath> hbpList = new ArrayList<>();
        DxfHatchBoundaryPath hbp = null;

        while (true) {
            switch (grp.code) {
                case 92:
                    if (hbp != null) {
                        hbpList.add(hbp);
                    }
                    hbp = new DxfHatchBoundaryPath();
                    hbp.boundaryPathTypeFlag = (Integer) grp.value;
                    if ((hbp.boundaryPathTypeFlag & POLYLINE_BOUNDARY_TYPE_FLAG) == POLYLINE_BOUNDARY_TYPE_FLAG) {
                        DxfHatchPolyLineBoundary plb = parsePolyLineBoundary(p);
                        hbp.hatchPolyLineBoundary = plb;
                    } else {
                        parseEdgeBoundaries(p, hbp);
                    }
                    break;
                case 97:
                    hbp.numberOfSourceBoundaryObjects = (Integer) grp.value;
                    break;
                case 330:
                    hbp.referenceToSourceBoundaryObjects.add(grp.value.toString());
                    break;
                default:
                    break;
            }
            grp = p.getNextGroup();
            if (grp.code == 75) {
                if (hbp != null) {
                    hbpList.add(hbp);
                }
                p.rewindToPreviousGroup();
                break;
            }
        }
        return hbpList;
    }

    private static DxfHatchPolyLineBoundary parsePolyLineBoundary(DxfParser p) {
        DxfHatchPolyLineBoundary plb = new DxfHatchPolyLineBoundary();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 72:
                    plb.hasBulge = (Integer) grp.value;
                    break;
                case 73:
                    plb.isClosed = (Integer) grp.value;
                    break;
                case 93:
                    plb.numberOfPolyLineVertices = (Integer) grp.value;
                    break;
                case 10:
                    DxfVertex v = DxfVertex.parseVertex(p, grp);
                    plb.polyLineData.add(v);
                    break;
                case 42:
                    DxfBulge b = new DxfBulge();
                    b.value = (Double) grp.value;
                    plb.polyLineData.add(b);
                    break;
                default:
                    break;
            }
            grp = p.getNextGroup();
            if (grp.code == 97) {
                p.rewindToPreviousGroup();
                break;
            }
        }
        return plb;
    }

    private static void parseEdgeBoundaries(DxfParser p, DxfHatchBoundaryPath hbp) {
        DxfGroup grp = p.getNextGroup();
        while (true) {
            switch (grp.code) {
                case 93:
                    hbp.numberOfEdges = (Integer) grp.value;
                    break;
                case 72:
                    int edgeType = (int) grp.value;
                    switch (edgeType) {
                        case LINE_EDGE_TYPE:
                            DxfHatchLineEdgeBoundary leb = parseLineEdgeBoundary(p);
                            hbp.edgeData.add(leb);
                            break;
                        case CIRCULAR_ARC_EDGE_TYPE:
                            DxfHatchArcEdgeBoundary aeb = parseCircularArcEdgeBoundary(p);
                            hbp.edgeData.add(aeb);
                            break;
                        case ELLIPTIC_ARC_EDGE_TYPE:
                            DxfHatchEllipseEdgeBoundary eeb = parseEllipseEdgeBoundary(p);
                            hbp.edgeData.add(eeb);
                            break;
                        case SPLINE_EDGE_TYPE:
                            DxfHatchSplineEdgeBoundary seb = parseSplineEdgeBoundary(p);
                            hbp.edgeData.add(seb);
                            break;
                        default:
                            break;
                    }
                    break;
                default:
                    break;
            }
            grp = p.getNextGroup();
            if (grp.code == 97) {
                p.rewindToPreviousGroup();
                break;
            }
        }
    }

    private static DxfHatchLineEdgeBoundary parseLineEdgeBoundary(DxfParser p) {
        DxfHatchLineEdgeBoundary leb = new DxfHatchLineEdgeBoundary();
        leb.edgeType = LINE_EDGE_TYPE;
        boolean gettingEdgeData = true;
        while (gettingEdgeData) {
            DxfGroup grp = p.getNextGroup();
            switch (grp.code) {
                case 10:
                    leb.startPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 11:
                    leb.endPoint = DxfVertex.parseVertex(p, grp);
                    break;
                default:
                    gettingEdgeData = false;
                    p.rewindToPreviousGroup();
                    break;
            }
        }
        return leb;
    }

    private static DxfHatchArcEdgeBoundary parseCircularArcEdgeBoundary(DxfParser p) {
        DxfHatchArcEdgeBoundary aeb = new DxfHatchArcEdgeBoundary();
        aeb.edgeType = CIRCULAR_ARC_EDGE_TYPE;
        boolean gettingEdgeData = true;
        while (gettingEdgeData) {
            DxfGroup grp = p.getNextGroup();
            switch (grp.code) {
                case 10:
                    aeb.centerPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 40:
                    aeb.radius = (Double) grp.value;
                    break;
                case 50:
                    aeb.startAngle = (Double) grp.value;
                    break;
                case 51:
                    aeb.endAngle = (Double) grp.value;
                    break;
                case 73:
                    aeb.isCounterClockwise = (Integer) grp.value;
                    break;
                default:
                    gettingEdgeData = false;
                    p.rewindToPreviousGroup();
                    break;
            }
        }
        return aeb;
    }

    private static DxfHatchEllipseEdgeBoundary parseEllipseEdgeBoundary(DxfParser p) {
        DxfHatchEllipseEdgeBoundary eeb = new DxfHatchEllipseEdgeBoundary();
        eeb.edgeType = ELLIPTIC_ARC_EDGE_TYPE;
        boolean gettingEdgeData = true;
        while (gettingEdgeData) {
            DxfGroup grp = p.getNextGroup();
            switch (grp.code) {
                case 10:
                    eeb.centerPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 11:
                    eeb.endpointOfMajorAxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 40:
                    eeb.lengthOfMinorAxis = (Double) grp.value;
                    break;
                case 50:
                    eeb.startAngle = (Double) grp.value;
                    break;
                case 51:
                    eeb.endAngle = (Double) grp.value;
                    break;
                case 73:
                    eeb.isCounterClockwise = (Integer) grp.value;
                    break;
                default:
                    gettingEdgeData = false;
                    p.rewindToPreviousGroup();
                    break;
            }
        }
        return eeb;
    }

    private static DxfHatchSplineEdgeBoundary parseSplineEdgeBoundary(DxfParser p) {
        DxfHatchSplineEdgeBoundary seb = new DxfHatchSplineEdgeBoundary();
        seb.edgeType = SPLINE_EDGE_TYPE;
        boolean gettingEdgeData = true;
        while (gettingEdgeData) {
            DxfGroup grp = p.getNextGroup();
            switch (grp.code) {
                case 94:
                    seb.degree = (Integer) grp.value;
                    break;
                case 73:
                    seb.rational = (Integer) grp.value;
                    break;
                case 74:
                    seb.periodic = (Integer) grp.value;
                    break;
                case 75:
                    seb.numberOfKnots = (Integer) grp.value;
                    break;
                case 96:
                    seb.numberOfControlPoints = (Integer) grp.value;
                    break;
                case 40:
                    seb.knotValues.add((Double) grp.value);
                    break;
                case 10:
                    DxfVertex v = DxfVertex.parseVertex(p, grp);
                    seb.controlPoints.add(v);
                    break;
                case 42:
                    seb.weights = (Double) grp.value;
                    break;
                default:
                    gettingEdgeData = false;
                    p.rewindToPreviousGroup();
                    break;
            }
        }
        return seb;
    }

    private static DxfHatchPatternLine parsePatternLine(DxfParser p, DxfGroup grp) {
        DxfHatchPatternLine hbl = new DxfHatchPatternLine();
        hbl.angle = (Double) grp.value;
        grp = p.getNextGroup();

        boolean readingPatternData = true;
        while (readingPatternData) {
            switch (grp.code) {
                case 43:
                    hbl.basePointX = (Double) grp.value;
                    break;
                case 44:
                    hbl.basePointY = (Double) grp.value;
                    break;
                case 45:
                    hbl.offsetX = (Double) grp.value;
                    break;
                case 46:
                    hbl.offsetY = (Double) grp.value;
                    break;
                case 79:
                    hbl.numberOfDashLengthItems = (Integer) grp.value;
                    break;
                case 49:
                    hbl.dashLengths.add((Double)grp.value);
                    break;
                default:
                    readingPatternData = false;
                    break;
            }
            grp = p.getNextGroup();
            if (!readingPatternData) {
                p.rewindToPreviousGroup();
                break;
            }
        }
        return hbl;
    }
}
