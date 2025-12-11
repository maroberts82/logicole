package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfHatchArcEdgeBoundary extends DxfHatchEdgeBoundaryBaseType {
    public DxfVertex centerPoint;
    public Double radius;
    public Double startAngle;
    public Double endAngle;
    public Integer isCounterClockwise;
}
