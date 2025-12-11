package logicole.servers.spacemanagement.business.conversion.models.tables;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

import java.util.ArrayList;
import java.util.List;

public class DxfLTypeElement {
    public Double dashDotSpaceLength;
    public Integer complexLineTypeElementType;
    public Integer shapeNumber;
    public String pointerToStyleObject;
    public Double scaleValue;
    public Double relativeOrAbsolute;
    public List<DxfVertex> vertexList;
    public String textString;

    public DxfLTypeElement() {
        vertexList = new ArrayList<>();
    }
}
