package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

public class DxfAttDef extends DxfEntity {
    public Double thickness;
    public DxfVertex firstAlignmentPoint;
    public Double textHeight;
    public String defaultValue;
    public Double textRotation;
    public Double relativeXScaleFactor;
    public Double obliqueAngle;
    public String textStyleName;
    public Integer textGenerationFlags;
    public Integer horizontalTextJustificationType;
    public DxfVertex secondAlignmentPoint;
    public DxfVertex extrusionDirection;
    public String promptString;
    public String tagString;
    public Integer attributeFlags;
    public Integer fieldLength;
    public Integer verticalTextJustificationType;

    public DxfAttDef() {
        firstAlignmentPoint = new DxfVertex();
        secondAlignmentPoint = new DxfVertex();
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
        thickness = 0.0;
        textRotation = 0.0;
        obliqueAngle = 0.0;
        textStyleName = "STANDARD";
        textGenerationFlags = 0;
        horizontalTextJustificationType = 0;
        fieldLength = 0;
        verticalTextJustificationType = 0;
    }
}
