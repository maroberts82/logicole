package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfInsert extends DxfEntity {
    public Integer variableAttributesFollowFlag;
    public String blockName;
    public DxfVertex insertionPoint;
    public DxfVertex scaleFactor;
    public Double rotationAngle;
    public Integer columnCount;
    public Integer rowCount;
    public Double columnSpacing;
    public Double rowSpacing;
    public DxfVertex extrusionDirection;

    public DxfInsert() {
        insertionPoint = new DxfVertex();
        scaleFactor = new DxfVertex();
        scaleFactor.setX(1.0);
        scaleFactor.setY(1.0);
        scaleFactor.setZ(1.0);
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
        columnCount = 1;
        rowCount = 1;
        rotationAngle = 0.0;
        columnSpacing = 0.0;
        rowSpacing = 0.0;
    }
}
