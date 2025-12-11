package logicole.servers.spacemanagement.business.conversion.models.entities.hatch;

import java.util.ArrayList;
import java.util.List;

public class DxfHatchPatternLine {
    public Double angle;
    public Double basePointX;
    public Double basePointY;
    public Double offsetX;
    public Double offsetY;
    public Integer numberOfDashLengthItems;
    public List<Double> dashLengths;

    public DxfHatchPatternLine() {
        dashLengths = new ArrayList<>();
    }
}
