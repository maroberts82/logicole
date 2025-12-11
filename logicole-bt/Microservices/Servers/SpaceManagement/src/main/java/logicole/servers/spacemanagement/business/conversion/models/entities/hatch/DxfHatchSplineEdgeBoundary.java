package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

import java.util.List;

public class DxfHatchSplineEdgeBoundary extends DxfHatchEdgeBoundaryBaseType {
    public Integer degree;
    public Integer rational;
    public Integer periodic;
    public Integer numberOfKnots;
    public Integer numberOfControlPoints;
    public List<Double> knotValues;
    public List<DxfVertex> controlPoints;
    public Double weights;
}
