package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import logicole.servers.spacemanagement.business.conversion.models.IDxfLwPolyLineDataPoint;

import java.util.ArrayList;
import java.util.List;

public class DxfHatchPolyLineBoundary {
    public Integer hasBulge;
    public Integer isClosed;
    public Integer numberOfPolyLineVertices;
    public List<IDxfLwPolyLineDataPoint> polyLineData;

    public DxfHatchPolyLineBoundary() {
        polyLineData = new ArrayList<>();
    }
}
