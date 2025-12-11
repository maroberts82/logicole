package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfLine extends DxfEntity {
    public Double thickness;
    public DxfVertex startPoint;
    public DxfVertex endPoint;
    public DxfVertex extrusionDirection;

    public DxfLine() {
        startPoint = new DxfVertex();
        endPoint = new DxfVertex();
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
        thickness = 0.0;
    }
}
