package logicole.servers.spacemanagement.business.conversion.models;

import logicole.common.general.exception.ApplicationException;
import logicole.servers.spacemanagement.business.conversion.DxfParser;

public class DxfVertex implements IDxfLwPolyLineDataPoint {
    private Double x;
    private Double y;
    private Double z;

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getZ() {
        return z;
    }

    public void setZ(Double z) {
        this.z = z;
    }

    public DxfVertex() {
        x = 0.0;
        y = 0.0;
        z = 0.0;
    }

    public DxfVertex(double x, double y) {
        super();
        this.x = x;
        this.y = y;
    }

    public static DxfVertex parseVertex(DxfParser p, DxfGroup grp) {
        DxfVertex vertex = new DxfVertex();
        Integer code = grp.code;

        vertex.x = (Double) grp.value;
        code += 10;

        grp = p.getNextGroup();
        if (!grp.code.equals(code)) {
            throw new ApplicationException("Expected code for point value to be " + code + " but got " + grp.code + ".");
        }
        vertex.y = (Double) grp.value;

        code += 10;
        grp = p.getNextGroup();
        if (!grp.code.equals(code)) {
            p.rewindToPreviousGroup();
            return vertex;
        }
        vertex.z = (Double) grp.value;

        return vertex;
    }
}
