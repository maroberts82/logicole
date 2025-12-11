package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;

import java.util.ArrayList;
import java.util.List;

public class DxfHatch extends DxfEntity {
    public String subclassMarker;
    public DxfVertex elevationPoint;
    public DxfVertex extrusionDirection;
    public String hatchPatternName;
    public Integer solidFillFlag;
    public Integer associativityFlag;
    public Integer numberOfBoundaryPaths;
    public List<DxfHatchBoundaryPath> boundaryPathData;
    public Integer hatchStyle;
    public Integer hatchPatternType;
    public Double hatchPatternAngle;
    public Double hatchPatternScale;
    public Integer hatchPatternDoubleFlag;
    public Integer numberOfPatternDefinitionLines;
    public List<DxfHatchPatternLine> patternLineData;
    public Double pixelSize;
    public Integer numberOfSeedPoints;
    public List<DxfVertex> seedPoints;

    public DxfHatch() {
        boundaryPathData = new ArrayList<>();
        patternLineData = new ArrayList<>();
        seedPoints = new ArrayList<>();
    }
}
