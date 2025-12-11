package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfText extends DxfEntity {
    public String subClass;
    public DxfVertex firstAlignmentPoint;
    public Double textHeight;
    public String value;
    public String textStyleName;
    public Integer horizontalJustification;
    public DxfVertex secondAlignmentPoint;
    public Double textRotation;
    public DxfVertex extrusionDirection;

    public Double thickness;
    public Double xScaleFactorWidth;
    public Double obliqueAngle;
    public Integer textGenerationFlags;
    public Integer verticalJustification;

    public DxfText() {
        firstAlignmentPoint = new DxfVertex();
        secondAlignmentPoint = new DxfVertex();
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);

        thickness = 0.0;
        textRotation = 0.0;
        xScaleFactorWidth = 1.0;
        obliqueAngle = 0.0;
        textStyleName = "STANDARD";
        textGenerationFlags = 0;
        horizontalJustification = 0;
        verticalJustification = 0;
    }
}
