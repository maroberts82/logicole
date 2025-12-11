package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfEllipse extends DxfEntity {
    public DxfVertex centerPoint;
    public DxfVertex majorAxisEndpoint;
    public DxfVertex extrusionDirection;
    public Double minorToMajorAxisRatio;
    public Double startParameter;
    public Double endParameter;

    public DxfEllipse() {
        centerPoint = new DxfVertex();
        majorAxisEndpoint = new DxfVertex();
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
    }
}
