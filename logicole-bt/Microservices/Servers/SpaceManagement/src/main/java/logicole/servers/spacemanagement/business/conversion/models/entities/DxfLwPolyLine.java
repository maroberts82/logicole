package logicole.servers.spacemanagement.business.conversion.models.entities;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.IDxfLwPolyLineDataPoint;

import java.util.ArrayList;
import java.util.List;

public class DxfLwPolyLine extends DxfEntity {
    public String subClass;
    public Integer numberOfVertices;
    public Integer polyLineFlag;
    public Double constantWidth;
    public Double elevation;
    public Double thickness;
    public DxfVertex extrusionDirection;
    public List<IDxfLwPolyLineDataPoint> dataList;

    public DxfLwPolyLine() {
        extrusionDirection = new DxfVertex();
        extrusionDirection.setZ(1.0);
        this.dataList = new ArrayList<>();
        polyLineFlag = 0;
        constantWidth = 0.0;
    }
}
