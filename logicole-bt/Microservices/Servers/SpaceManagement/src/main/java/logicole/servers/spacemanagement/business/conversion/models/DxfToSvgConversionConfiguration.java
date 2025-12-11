package logicole.servers.spacemanagement.business.conversion.models;

import java.util.ArrayList;
import java.util.List;

public class DxfToSvgConversionConfiguration {
    public List<String> roomNumberLayerNamesList;
    public List<String> roomNameLayerNamesList;
    public List<String> structuralLayersList;
    public String polyLineAreaLayerName;
    public String svgBackgroundColor;
    public String dxfSourceFileAttributeName;
    public String conversionDateAttributeName;
    public String drawingUnitTypeAttributeName;
    public String drawingUnitAttributeName;
    public String linearFormatAttributeName;
    public String linearPrecisionAttributeName;
    public String perimeterUnitAttributeName;
    public String areaUnitAttributeName;
    public String logicoleAreaAttributeName;
    public String logicolePerimeterAttributeName;
    public String dxfAreaAttributeName;
    public String dxfPerimeterAttributeName;
    public String formattedAreaAttributeName;
    public String formattedPerimeterAttributeName;
    public String roomNumberAttributeName;
    public String roomNameAttributeName;
    public String defaultImperialPerimeterUnitValue;
    public String defaultMetricPerimeterUnitValue;
    public String defaultImperialAreaUnitValue;
    public String defaultMetricAreaUnitValue;
    public String defaultImperialLineWidth;

    public DxfToSvgConversionConfiguration() {
        roomNumberLayerNamesList = new ArrayList<>();
        roomNameLayerNamesList = new ArrayList<>();
    }
}
