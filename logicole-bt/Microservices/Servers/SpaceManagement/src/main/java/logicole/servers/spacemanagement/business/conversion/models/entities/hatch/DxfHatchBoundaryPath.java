package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import java.util.ArrayList;
import java.util.List;

public class DxfHatchBoundaryPath {
    public Integer boundaryPathTypeFlag;
    public DxfHatchPolyLineBoundary hatchPolyLineBoundary;
    public Integer numberOfEdges;
    public List<DxfHatchEdgeBoundaryBaseType> edgeData;
    public Integer numberOfSourceBoundaryObjects;
    public List<String> referenceToSourceBoundaryObjects;

    public DxfHatchBoundaryPath() {
        edgeData = new ArrayList<>();
        referenceToSourceBoundaryObjects = new ArrayList<>();
    }
}
