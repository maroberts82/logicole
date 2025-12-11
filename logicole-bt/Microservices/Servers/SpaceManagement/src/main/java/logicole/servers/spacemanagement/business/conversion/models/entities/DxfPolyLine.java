package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfPolyLine extends DxfEntity {
    public String subclassMarker;
    public DxfVertex origin;
    public Double thickness;
    public Integer polyLineFlag;
    public Double defaultStartWidth;
    public Double defaultEndWidth;
    public Integer meshMVertexCount;
    public Integer meshNVertexCount;
    public Double smoothSurfaceMDensity;
    public Double smoothSurfaceNDensity;
    public Integer curvesAndSmoothSurfaceType;
    public DxfVertex extrusionDirection;

    public DxfPolyLine() {
        origin = new DxfVertex();
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
    }
}
