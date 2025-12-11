package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfHatchEllipseEdgeBoundary extends DxfHatchEdgeBoundaryBaseType {
    public DxfVertex centerPoint;
    public DxfVertex endpointOfMajorAxis;
    public Double lengthOfMinorAxis;
    public Double startAngle;
    public Double endAngle;
    public Integer isCounterClockwise;
}
