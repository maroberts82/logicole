package logicole.servers.spacemanagement.business.conversion.converters;

import logicole.servers.spacemanagement.business.conversion.models.DxfBulge;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.IDxfLwPolyLineDataPoint;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfCircle;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfLwPolyLine;
import logicole.servers.spacemanagement.business.conversion.models.geometry.ConvBulge;

import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class GeometryUtility {
    public static final double M_PI = 3.141592653589793238462643;
    public static final double M_PI_2 = 1.57079632679489661923;
    public static final double TWO_PI = M_PI * 2;
    public static final double RS_TOLERANCE_ANGLE = 1.0e-8;
    public static final double RADIANS_PER_DEGREE = 0.017453;
    public static final double PI_DIVIDED_BY_180 = (Math.PI / 180.0);
    public static final double RADIANS_TO_DEGREES = (180.0 / Math.PI);

    private GeometryUtility() {
    }

    public static double convertDegreesToRadians(double angleInDegrees) {
        return angleInDegrees * PI_DIVIDED_BY_180;
    }

    public static double convertRadiansToDegrees(double angleInRadians) {
        return angleInRadians * RADIANS_TO_DEGREES;
    }

    public static double getDistanceBetweenPoints(DxfVertex point1, DxfVertex point2) {
        double val1 = Math.pow((point2.getX() - point1.getX()), 2);
        double val2 = Math.pow((point2.getY() - point1.getY()), 2);
        return Math.sqrt(val1 + val2);
    }

    public static double getAngleBetweenPoints(double x1, double y1, double x2, double y2) {
        return getAngleBetweenPoints(new DxfVertex(x1, y1), new DxfVertex(x2, y2));
    }

    public static double getAngleBetweenPoints(DxfVertex startPoint, DxfVertex endPoint) {
        double x = endPoint.getX() - startPoint.getX();
        double y = endPoint.getY() - startPoint.getY();
        return getAngle(x, y);
    }

    public static double getAngleFromPoints(DxfVertex startVertex, DxfVertex viaVertex, DxfVertex endVertex) {
        double angle1 = Math.atan2(endVertex.getY() - viaVertex.getY(), endVertex.getX() - viaVertex.getX());
        double angle2 = Math.atan2(startVertex.getY() - viaVertex.getY(), startVertex.getX() - viaVertex.getX());
        return adjustAngle(angle1 - angle2);
    }

    public static DxfVertex getPolarCoordinates(double radius, double angle) {
        DxfVertex v = new DxfVertex();
        v.setX(radius * Math.cos(angle));
        v.setY(radius * Math.sin(angle));
        v.setZ(0.0);

        return v;
    }

    public static DxfVertex addPoints(DxfVertex p1, DxfVertex p2) {
        DxfVertex newPoint = new DxfVertex();
        newPoint.setX(p1.getX() + p2.getX());
        newPoint.setY(p1.getY() + p2.getY());
        newPoint.setZ(p1.getZ() + p2.getZ());
        return newPoint;
    }

    public static DxfVertex subtractPoints(DxfVertex p1, DxfVertex p2) {
        DxfVertex newPoint = new DxfVertex();
        newPoint.setX(p1.getX() - p2.getX());
        newPoint.setY(p1.getY() - p2.getY());
        newPoint.setZ(p1.getZ() - p2.getZ());
        return newPoint;
    }

    public static DxfVertex getCenterPoint(DxfVertex p1, DxfVertex p2, double radius) {
        double radsq = radius * radius;
        double x1 = p1.getX();
        double y1 = p1.getY();
        double x2 = p2.getX();
        double y2 = p2.getY();

        double q = Math.sqrt(((x2 - x1) * (x2 - x1)) + ((y2 - y1) * (y2 - y1)));
        double x3 = (x1 + x2) / 2;
        double y3 = (y1 + y2) / 2;

        DxfVertex centerPoint = new DxfVertex();
        centerPoint.setX(x3 + Math.sqrt(radsq - ((q / 2) * (q / 2))) * ((y1 - y2) / q));
        centerPoint.setY(y3 + Math.sqrt(radsq - ((q / 2) * (q / 2))) * ((x2 - x1) / q));
        return centerPoint;
    }

    public static Point2D.Double getCenterPoint(Path2D.Double path) {
        Rectangle2D bbox = path.getBounds2D();
        Point2D.Double centerPoint = new Point2D.Double();
        centerPoint.x = bbox.getX() + (bbox.getWidth() / 2);
        centerPoint.y = bbox.getY() + (bbox.getHeight() / 2);
        return centerPoint;
    }

    public static boolean isAngleBetween(double a, double a1, double a2, boolean reversed) {
        if (reversed) {
            double temp = a2;
            a2 = a1;
            a1 = temp;
        }
        if (getAngleDifferenceU(a2, a1) < RS_TOLERANCE_ANGLE) {
            return true;
        }

        double tol = 0.5 * RS_TOLERANCE_ANGLE;
        double diff0 = adjustAngle(a2 - a1) + tol;

        return diff0 >= adjustAngle(a - a1) || diff0 >= adjustAngle(a2 - a);
    }

    public static double getRadiansForDegree(double degree) {
        return degree * RADIANS_PER_DEGREE;
    }

    public static double getAngleLength(double angle1, double angle2, boolean reversed) {
        double ret;
        if (reversed) {
            double temp = angle2;
            angle2 = angle1;
            angle1 = temp;
        }
        ret = adjustAngle(angle2 - angle1);
        double val = Math.abs(ret % 2.0 * M_PI);
        if (val < RS_TOLERANCE_ANGLE) {
            ret = 2 * M_PI;
        }
        return ret;
    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    // For information about AutoCAD Bulges, goto this page: https://www.afralisp.net/archive/lisp/Bulges1.htm

    public static double calculatePerimeter(List<IDxfLwPolyLineDataPoint> dataList) {
        List<IDxfLwPolyLineDataPoint> workList = new ArrayList<>(dataList);
        workList.add(workList.get(0));

        double perimeter = 0;

        DxfVertex prevVertex = null;
        DxfBulge currentBulge = null;
        DxfVertex nextVertex = null;

        int idx = 0;

        while (idx < workList.size()) {
            IDxfLwPolyLineDataPoint dp = workList.get(idx);
            if (dp instanceof DxfVertex) {
                if (prevVertex == null) {
                    prevVertex = (DxfVertex) dp;
                } else {
                    nextVertex = (DxfVertex) dp;
                }
            } else if (dp instanceof DxfBulge) {
                currentBulge = (DxfBulge) dp;
            }
            if ((prevVertex != null) && (nextVertex != null)) {
                double length = 0;
                if (currentBulge == null) {
                    length = getDistanceBetweenPoints(prevVertex, nextVertex);
                } else {
                    length += calculateBulgePerimeter(prevVertex, currentBulge.value, nextVertex);
                }
                prevVertex = nextVertex;
                nextVertex = null;
                currentBulge = null;
                perimeter += length;
            }
            idx++;
        }
        return perimeter;
    }

    public static DxfVertex getMidPointBetweenPoints(DxfVertex v1, DxfVertex v2) {
        return getMidPointBetweenPoints(v1.getX(), v1.getY(), v2.getX(), v2.getY());
    }

    public static DxfVertex getMidPointBetweenPoints(double x1, double y1, double x2, double y2) {
        double distanceX = Math.abs(x1 - x2);
        double distanceY = Math.abs(y1 - y2);
        double x = Math.min(x1, x2) + (distanceX / 2);
        double y = Math.min(y1, y2) + (distanceY / 2);
        return new DxfVertex(x, y);
    }

    public static double calculateArea(List<IDxfLwPolyLineDataPoint> dataList) {
        List<ConvBulge> bulgeVertexList = new ArrayList<>();
        List<DxfVertex> polyLineVertexList = new ArrayList<>();

        fillBulgeAndPolyLineLists(dataList, bulgeVertexList, polyLineVertexList);

        double polyLineArea = calculatePolyLineArea(polyLineVertexList);
        double bulgeSegmentsArea = calculateBulgeSegmentArea(bulgeVertexList);
        return (polyLineArea + bulgeSegmentsArea);
    }

    public static double calculateArea(DxfEntity dxfEntity) {
        double area = 0;
        if (dxfEntity instanceof DxfLwPolyLine) {
            DxfLwPolyLine dlpl = (DxfLwPolyLine) dxfEntity;
            area = calculateArea(dlpl.dataList);
        } else if (dxfEntity instanceof DxfCircle) {
            DxfCircle circle = (DxfCircle) dxfEntity;
            double r = circle.radius;
            area = Math.PI * Math.pow(r, 2);
        } else {
            System.out.println("****** calculateArea - need to calculate area for type " + dxfEntity.getClass().getName());
        }
        return area;
    }

    // For more information, go to https://www.w3.org/TR/SVG/implnote.html#ArcConversionEndpointToCenter
    public static DxfVertex getCenterPointFromArc(double x1, double y1, double radiusX, double radiusY,
                                                  double angle,
                                                  double largeArcFlag, double sweepFlag,
                                                  double x2, double y2) {
        if ((radiusX == 0) || (radiusY == 0)) {
            return getMidPointBetweenPoints(x1, y1, x2, y2);
        }
        radiusX = Math.abs(radiusX);
        radiusY = Math.abs(radiusY);
        DxfVertex primeCoord = getPrimeCoordinate(x1, y1, x2, y2, angle);
        double radiusAdjustment = getRadiusAdjustment(primeCoord.getX(), primeCoord.getY(), radiusX, radiusY);
        if (radiusAdjustment > 1) {
            double squareRootAdjustment = Math.sqrt(radiusAdjustment);
            radiusX = squareRootAdjustment * radiusX;
            radiusY = squareRootAdjustment * radiusY;
        }
        DxfVertex primeCenterPoint = calculatePrimeCenterPoint(primeCoord.getX(), primeCoord.getY(), radiusX, radiusY,
                largeArcFlag, sweepFlag);
        return convertTransformCoordinateToAbsolute(primeCenterPoint.getX(), primeCenterPoint.getY(), x1, y1, x2, y2, angle);
    }

    public static DxfVertex getPrimeCoordinate(double x1, double y1, double x2, double y2, double angle) {
        double angleInRadians = convertDegreesToRadians(angle);
        double cosineAngle = Math.cos(angleInRadians);
        double sineAngle = Math.sin(angleInRadians);
        double halfXLength = (x1 - x2) / 2;
        double halfYLength = (y1 - y2) / 2;

        double xPrime = ((cosineAngle * halfXLength) + (sineAngle * halfYLength));
        double yPrime = ((sineAngle * -1 * halfXLength) + (cosineAngle * halfYLength));
        return new DxfVertex(xPrime, yPrime);
    }

    public static DxfVertex calculatePrimeCenterPoint(double x1Prime, double y1Prime, double radiusX, double radiusY,
                                                      double largeArcFlag, double sweepFlag) {
        double rxSquared = Math.pow(radiusX, 2);
        double rySquared = Math.pow(radiusY, 2);
        double x1Squared = Math.pow(x1Prime, 2);
        double y1Squared = Math.pow(y1Prime, 2);
        double numerator = ((rxSquared * rySquared) - (rxSquared * y1Squared) - (rySquared * x1Squared));
        double denominator = ((rxSquared * y1Squared) + (rySquared * x1Squared));
        double ratio = Math.sqrt(numerator / denominator);
        double xFormula = ((radiusX * y1Prime) / radiusY);
        double yFormula = ((radiusY * x1Prime) / radiusX) * -1;

        double centerX = ratio * xFormula;
        double centerY = ratio * yFormula;

        if (largeArcFlag == sweepFlag) {
            centerX *= -1;
            centerY *= -1;
        }
        return new DxfVertex(centerX, centerY);
    }

    // for information on the following methods, refer to
    // https://www.w3.org/TR/SVG/implnote.html#ArcConversionEndpointToCenter
    // for discussion on obtaining theta (start angle) and theta difference (included/extended angle)
    public static double getStartAngle(double x1, double y1, double x2, double y2, double radiusX, double radiusY, double xAngle,
                                       double largeArcFlag, double sweepFlag) {
        DxfVertex transformCoord = getPrimeCoordinate(x1, y1, x2, y2, xAngle);
        DxfVertex centerPrime = calculatePrimeCenterPoint(transformCoord.getX(), transformCoord.getY(),
                radiusX, radiusY, largeArcFlag, sweepFlag);
        return getStartAngle(transformCoord, centerPrime, radiusX, radiusY);
    }

    public static double getStartAngle(DxfVertex primeCoord, DxfVertex centerPrime, double radiusX, double radiusY) {
        double[] u = new double[]{1, 0};
        double[] v = new double[2];
        v[0] = ((primeCoord.getX() - centerPrime.getX()) / radiusX);
        v[1] = ((primeCoord.getY() - centerPrime.getY()) / radiusY);

        return getAngleBetweenTwoVectors(u, v);
    }

    public static double getExtentAngle(DxfVertex primeCoordinate, DxfVertex centerPrime, double radiusX, double radiusY, double sweepFlag) {
        double[] u = new double[2];
        double[] v = new double[2];

        u[0] = ((primeCoordinate.getX() - centerPrime.getX()) / radiusX);
        u[1] = ((primeCoordinate.getY() - centerPrime.getY()) / radiusY);
        v[0] = (((primeCoordinate.getX() * -1) - centerPrime.getX()) / radiusX);
        v[1] = (((primeCoordinate.getY() * -1) - centerPrime.getY()) / radiusY);

        double extentAngle = getAngleBetweenTwoVectors(u, v);
        extentAngle = extentAngle % 360;

        if (sweepFlag == 0) {
            if (extentAngle > 0) {
                extentAngle -= 360;
            }
        } else {
            if (extentAngle < 0) {
                extentAngle += 360;
            }
        }
        return extentAngle;
    }

    public static DxfVertex convertTransformCoordinateToAbsolute(double xPrime, double yPrime, double x1, double y1, double x2, double y2,
                                                                 double angle) {
        double angleInRadians = convertDegreesToRadians(angle);
        double cosineAngle = Math.cos(angleInRadians);
        double sineAngle = Math.sin(angleInRadians);
        double xLength = (x1 + x2) / 2;
        double yLength = (y1 + y2) / 2;

        double alpha = ((cosineAngle * xPrime) + (sineAngle * -1 * yPrime));
        double beta = ((sineAngle * xPrime) + (cosineAngle * yPrime));

        double x = alpha + xLength;
        double y = beta + yLength;
        return new DxfVertex(x, y);
    }

    public static Path2D.Double convertToPath(Rectangle2D.Double rect) {
        Path2D.Double path = new Path2D.Double();
        double left = rect.x;
        double top = rect.y;
        double right = rect.x + rect.width;
        double bottom = rect.y + rect.height;

        path.moveTo(left, top);
        path.lineTo(right, top);
        path.lineTo(right, bottom);
        path.lineTo(left,bottom);
        path.closePath();
        return path;
    }

    public static Path2D.Double rotatePath(Path2D.Double path, double angle, Point2D.Double rotationPoint) {
        PathIterator pi = path.getPathIterator(null);
        Path2D.Double rotatedPath = new Path2D.Double();
        while (!pi.isDone()) {
            double[] coordinates = new double[6];
            int type = pi.currentSegment(coordinates);
            switch (type) {
                case PathIterator.SEG_MOVETO:
                    Point2D.Double rotatedPoint = rotatePoint(coordinates[0], coordinates[1], rotationPoint, angle);
                    rotatedPath.moveTo(rotatedPoint.x, rotatedPoint.y);
                    break;
                case PathIterator.SEG_LINETO:
                    rotatedPoint = rotatePoint(coordinates[0], coordinates[1], rotationPoint, angle);
                    rotatedPath.lineTo(rotatedPoint.x, rotatedPoint.y);
                    break;
                case PathIterator.SEG_CLOSE:
                    rotatedPath.closePath();
                    break;
                default:
                    break;
            }
            pi.next();
        }
        return rotatedPath;
    }

    protected static Point2D.Double rotatePoint(double x, double y, Point2D.Double rotationPoint, double angle) {
        Point2D.Double newPoint = new Point2D.Double();
        double angleRads = convertDegreesToRadians(angle);
        double cosineAngle = Math.cos(angleRads);
        double sineAngle = Math.sin(angleRads);
        Point2D.Double q = new Point2D.Double();
        q.x = x - rotationPoint.x;
        q.y = y - rotationPoint.y;

        newPoint.x = (float) ((q.x * cosineAngle) + (q.y * sineAngle * -1));
        newPoint.y = (float) ((q.x * sineAngle) + (q.y * cosineAngle));

        newPoint.x += rotationPoint.x;
        newPoint.y += rotationPoint.y;

        return newPoint;
    }

    protected static double getAngleBetweenTwoVectors(double[] u, double[] v) {
        double dpUV = getDotProduct(u, v);
        double dpUU = getDotProduct(u, u);
        double dpVV = getDotProduct(v, v);

        double magnitudeU = Math.sqrt(dpUU);
        double magnitudeV = Math.sqrt(dpVV);
        double magnitudeProduct = magnitudeU * magnitudeV;
        double expression = dpUV / magnitudeProduct;
        double angle = Math.acos(expression);

        double uxvy = u[0] * v[1];
        double uyvx = u[1] * v[0];
        double difference = uxvy - uyvx;
        if (difference < 0) {
            angle = angle * -1;
        }
        angle = convertRadiansToDegrees(angle);
        return angle;
    }

    protected static double getDotProduct(double[] v1, double[] v2) {
        double dotProduct = 0;
        for (int i = 0; i < v1.length; i++) {
            dotProduct += (v1[i] * v2[i]);
        }
        return dotProduct;
    }

    protected static double calculateBulgePerimeter(DxfVertex prevVertex, double bulgeValue, DxfVertex nextVertex) {
        double includedAngle = Math.atan(Math.abs(bulgeValue)) * 4;
        double c = getDistanceBetweenPoints(prevVertex, nextVertex);
        double s = ((c / 2) * Math.abs(bulgeValue));
        double r = (Math.pow((c / 2), 2) + Math.pow(s, 2)) / (s * 2);

        return (r * includedAngle);
    }

    protected static double calculatePolyLineArea(List<DxfVertex> vertices) {
        List<DxfVertex> workList = new ArrayList<>(vertices);
        workList.add(workList.get(0));

        double sumOfProducts1 = 0;
        for (int i = 0; i < workList.size() - 1; i++) {
            sumOfProducts1 += (workList.get(i).getX() * workList.get(i + 1).getY());
        }

        double sumOfProducts2 = 0;
        for (int i = 0; i < workList.size() - 1; i++) {
            sumOfProducts2 += (workList.get(i + 1).getX() * workList.get(i).getY());
        }

        double difference = sumOfProducts1 - sumOfProducts2;
        return Math.abs(difference / 2);
    }

    protected static double calculateBulgeSegmentArea(List<ConvBulge> bulgeList) {
        double bulgeArea = 0;
        for (ConvBulge cb : bulgeList) {
            double area = calculateBulgeSegmentArea(cb.start, cb.bulge.value, cb.end);
            bulgeArea += area;
        }

        return bulgeArea;
    }

    protected static double calculateBulgeSegmentArea(DxfVertex prevVertex, double bulgeValue, DxfVertex nextVertex) {
        double includedAngle = Math.atan(Math.abs(bulgeValue)) * 4;
        double c = getDistanceBetweenPoints(prevVertex, nextVertex);
        double s = ((c / 2) * Math.abs(bulgeValue));
        double r = (Math.pow((c / 2), 2) + Math.pow(s, 2)) / (s * 2);

        return ((Math.pow(r, 2)) * (includedAngle - Math.sin(includedAngle))) / 2;
    }

    public static void fillBulgeAndPolyLineLists(List<IDxfLwPolyLineDataPoint> dataList, List<ConvBulge> bulgeVertexList,
                                                    List<DxfVertex> polyLineVertexList) {
        for (int i = 0; i < dataList.size(); i++) {
            IDxfLwPolyLineDataPoint current = dataList.get(i);
            if (current instanceof DxfBulge) {
                ConvBulge cb = new ConvBulge();
                cb.start = (DxfVertex) dataList.get(i - 1);
                cb.bulge = (DxfBulge) current;
                if ((i + 1) < dataList.size()) {
                    cb.end = (DxfVertex) dataList.get(i + 1);
                } else {
                    cb.end = (DxfVertex) dataList.get(0);
                }
                bulgeVertexList.add(cb);
            }
            if (current instanceof DxfVertex) {
                polyLineVertexList.add((DxfVertex) current);
            }
        }
    }

    protected static double getAngle(double x, double y) {
        return adjustAngle(Math.atan2(y, x));
    }

    protected static double getAngleDifferenceU(double angle1, double angle2) {
        return getUnsignedAngle(angle1 - angle2);
    }

    protected static double adjustAngle(double angle) {
        return ((M_PI + Math.IEEEremainder(angle - M_PI, TWO_PI)) % TWO_PI);
    }

    protected static double getUnsignedAngle(double angle) {
        return Math.abs(Math.IEEEremainder(angle, TWO_PI));
    }

    protected static double getRadiusAdjustment(Double xPrime, Double yPrime, double radiusX, double radiusY) {
        return ((Math.pow(xPrime, 2) / Math.pow(radiusX, 2)) + (Math.pow(yPrime, 2) / Math.pow(radiusY, 2)));
    }

    public static double getAngleFromBulge(double bulgeValue) {
        return (4 * Math.atan(Math.abs(bulgeValue)));
    }

    public static DxfVertex getArcMidPointFromBulge(DxfVertex startPoint, DxfVertex endPoint, 
                                            double bulgeValue) {
        double theta = GeometryUtility.getAngleFromBulge(bulgeValue);
        // Refer to https://www.afralisp.net/archive/lisp/Bulges1.htm
        // Figures 1, 2, and 3
        double c = GeometryUtility.getDistanceBetweenPoints(startPoint, endPoint);
        double s = ((c / 2) * Math.abs(bulgeValue));
        double radius = (Math.pow((c / 2), 2) + Math.pow(s, 2)) / (s * 2);

        double phi = 90 - (theta / 4);
        double eta = (theta / 2);

        DxfVertex centerPoint = AutoCadFunctions.polar(startPoint, radius, phi);
        return AutoCadFunctions.polar(centerPoint, radius, eta);
    }

    public static DxfVertex getVertexFromAngle(double angle) {
        DxfVertex v = new DxfVertex();
        v.setX(Math.cos(angle));
        v.setY(Math.sin(angle));
        v.setZ(0.0);
        return v;
    }
}
