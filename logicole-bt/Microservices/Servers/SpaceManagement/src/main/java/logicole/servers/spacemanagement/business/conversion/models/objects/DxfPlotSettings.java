package logicole.servers.spacemanagement.business.conversion.models.objects;

public class DxfPlotSettings extends DxfObject {
    // Reference: https://www.autodesk.com/techpubs/autocad/acad2000/dxf/plotsettings_dxf_07.htm
    public String startOfPersistentReactorsGroup;
    public String softPointerId;
    public String endOfPersistentReactorsGroup;
    public String handleToOwnerObject;
    public String subclassMarker;
    public String pageSetupName;
    public String nameOfSystemPrinterOrPlotConfigurationFile;
    public String paperSize;
    public String plotViewName;
    public Double leftMarginMillimeters;
    public Double bottomMarginMillimeters;
    public Double rightMarginMillimeters;
    public Double topMarginMillimeters;
    public Double paperWidthMillimeters;
    public Double paperHeightMillimeters;
    public Double xPlotOriginMillimeters;
    public Double yPlotOriginMillimeters;
    public Double xLowerLeftWindow;
    public Double yLowerLeftWindow;
    public Double xUpperRightWindow;
    public Double yUpperRightWindow;
    public Double customPrintScaleNumerator;
    public Double customPrintScaleDenominator;
    public Integer plotLayoutFlag;
    public Integer plotPaperUnits;
    public Integer plotRotation;
    public Integer plotType;
    public String currentStyleSheet;
    public Integer standardScaleType;
    public Double scaleFactor;
    public Double xPaperImageOrigin;
    public Double yPaperImageOrigin;
}
