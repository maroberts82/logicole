package logicole.servers.spacemanagement.business.conversion.converters;

import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import java.util.ArrayList;
import java.util.List;

import logicole.servers.spacemanagement.business.conversion.converters.text.TextAttributes;
import logicole.servers.spacemanagement.business.conversion.converters.text.TextConversionUtility;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfAttDef;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfCircle;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEllipse;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfLwPolyLine;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfText;
import logicole.servers.spacemanagement.business.conversion.models.geometry.ConvBulge;

public class EntityAreaUtility {

    private EntityAreaUtility() { }

    public static Area getAreaGeometryForEntity(DxfEntity entity) {
        Area a = null;
        switch (entity.entityType) {
        case "LWPOLYLINE":
            a = getLwPolylineArea((DxfLwPolyLine) entity);
            break;
        case "CIRCLE":
            a = getCircleArea((DxfCircle) entity);
            break;
        case "ELLIPSE":
            a = getEllipseArea((DxfEllipse) entity);
            break;
        case "TEXT":
            a = getTextArea((DxfText) entity);
            break;
        default:
            break;
        }
        return a;
    }

    private static Area getEllipseArea(DxfEllipse entity) {
        double cx = entity.centerPoint.getX();
        double cy = entity.centerPoint.getY();

        double xMajorAxis = entity.majorAxisEndpoint.getX();
        double yMajorAxis = entity.majorAxisEndpoint.getY();
        double minorToMajorAxisRatio = entity.minorToMajorAxisRatio;

        double rx = Math.sqrt(xMajorAxis * xMajorAxis + yMajorAxis * yMajorAxis);
        double ry = minorToMajorAxisRatio * rx;
        Ellipse2D.Double ellipse = new Ellipse2D.Double(cx - rx, cy - rx, rx * 2, ry * 2);
        // how to handle rotation?
        // double angle = Math.atan2(yMajorAxis, xMajorAxis);
        // double xAxisRotation = 180.0 * Math.abs(angle) / Math.PI;
        // AffineTransform tx = new AffineTransform();
        // tx.rotate(0.5);
        // Shape newShape = tx.createTransformedShape(shape);

        return new Area(ellipse);
    }

    private static Area getCircleArea(DxfCircle entity) {
        Double cx = entity.centerPoint.getX();
        Double cy = entity.centerPoint.getY();
        Double r = entity.radius;
        Ellipse2D.Double circle = new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
        return new Area(circle);
    }

    private static Area getLwPolylineArea(DxfLwPolyLine entity) {
        List<ConvBulge> bulgeVertexList = new ArrayList<>();
        List<DxfVertex> polyLineVertexList = new ArrayList<>();

        GeometryUtility.fillBulgeAndPolyLineLists(entity.dataList, bulgeVertexList, polyLineVertexList);

        Path2D.Double polygon = convertVerticesToPolygon(polyLineVertexList);
        List<Arc2D.Double> arcList = buildArcList(bulgeVertexList);

        Area a = new Area(polygon);
        for (Arc2D.Double arc : arcList) {
            a.add(new Area(arc));
        }
        return a;
    }

    private static Path2D.Double convertVerticesToPolygon(List<DxfVertex> vertices) {
        Path2D.Double polygon = new Path2D.Double();
        if ((vertices != null) && (!vertices.isEmpty())) {
            DxfVertex v = vertices.get(0);
            polygon.moveTo(v.getX(), v.getY());

            for (int i = 1; i < vertices.size(); i++) {
                v = vertices.get(i);
                polygon.lineTo(v.getX(), v.getY());
            }
            polygon.closePath();
        }
        return polygon;
    }

    private static List<Arc2D.Double> buildArcList(List<ConvBulge> bulgeList) {
        List<Arc2D.Double> arcList = new ArrayList<>();
        if ((bulgeList != null) && (!bulgeList.isEmpty())) {
            for (ConvBulge bulge : bulgeList) {
                Arc2D.Double arc = createArcFromConvBulge(bulge);
                arcList.add(arc);
            }
        }
        return arcList;
    }

    private static java.awt.geom.Arc2D.Double createArcFromConvBulge(ConvBulge bulge) {
        Arc2D.Double arc = new Arc2D.Double(Arc2D.PIE);
        DxfVertex startPoint = bulge.start;
        DxfVertex endPoint = bulge.end;
        double bulgeValue = bulge.bulge.value;
        double c = GeometryUtility.getDistanceBetweenPoints(startPoint, endPoint);
        double s = ((c / 2) * Math.abs(bulgeValue));
        double radius = (Math.pow((c / 2), 2) + Math.pow(s, 2)) / (s * 2);
        double theta = GeometryUtility.getAngleFromBulge(bulgeValue);
        double phi = 90 - (theta / 4);
        DxfVertex centerPoint = AutoCadFunctions.polar(startPoint, radius, phi);
        arc.setFrame(startPoint.getX(), startPoint.getY(),
        endPoint.getX(), endPoint.getY() + s);

        double angSt = GeometryUtility.getAngle(startPoint.getX(), startPoint.getY());
        double angExt = GeometryUtility.getAngle(endPoint.getX(), endPoint.getY());
        arc.setArcByCenter(centerPoint.getX(), centerPoint.getY(), radius, 
            angSt, angExt, Arc2D.PIE);
        return arc;
    }

    private static Area getTextArea(DxfText entity) {
        TextAttributes ta = TextConversionUtility.getTextAttributes(entity);
        String text = entity.value;
        Rectangle2D.Double bbox = DxfToSvgUtility.getTextStringBoundingBox(text, ta.getFontSize());
        bbox.x = ta.getX();
        bbox.y = ta.getY();
        if (TextConversionUtility.isTextAnchorMiddle(ta.getHorizontalJustification())) {
            bbox.x -= (bbox.width / 2);
        }
        return new Area(bbox);
    }
}
