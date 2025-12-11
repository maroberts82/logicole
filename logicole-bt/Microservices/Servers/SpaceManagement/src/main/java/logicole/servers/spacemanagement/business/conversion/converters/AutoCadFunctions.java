package logicole.servers.spacemanagement.business.conversion.converters;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class AutoCadFunctions {
    private AutoCadFunctions() { }

    // POLAR : Returns the UCS 3D point at a specified angle and distance from a
    // point.
    public static DxfVertex polar(DxfVertex bPoint, double radius, double angleInRadians) {
        // https://forums.autodesk.com/t5/visual-lisp-autolisp-and-general/lisp-to-c-net/td-p/5288807
        double x = bPoint.getX() + radius * Math.cos(angleInRadians);
        double y = bPoint.getY() + radius * Math.sin(angleInRadians);
        return new DxfVertex(x, y);

    }
}
