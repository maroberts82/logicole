package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfCircle extends DxfEntity {
    public Double thickness;
    public DxfVertex centerPoint;
    public Double radius;
    public DxfVertex extrusionDirection;

    public DxfCircle() {
        centerPoint = new DxfVertex();
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
        thickness = 0.0;
    }
}
