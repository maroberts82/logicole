package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfPlotSettings;

public class DxfPlotSettingsParser {

    private DxfCommonObjectParser dxfCommonObjectParser = new DxfCommonObjectParser();

    public DxfPlotSettings parsePlotSettings(DxfParser p) {
        DxfPlotSettings obj = new DxfPlotSettings();
        obj.objectType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        boolean readingPlotSettings = true;
        while (readingPlotSettings) {
            switch (grp.code) {
                case 102:
                    if (obj.startOfPersistentReactorsGroup == null) {
                        obj.startOfPersistentReactorsGroup = grp.value.toString();
                    } else if (obj.endOfPersistentReactorsGroup == null) {
                        obj.endOfPersistentReactorsGroup = grp.value.toString();
                    }
                    break;
                case 330:
                    if (obj.softPointerIdToOwnerDictionary == null) {
                        obj.softPointerIdToOwnerDictionary = grp.value.toString();
                    } else if (obj.softPointerIdToOwnerObject == null) {
                        obj.softPointerIdToOwnerObject = grp.value.toString();
                    }
                    break;
                case 100:
                    String subclass = grp.value.toString();
                    switch (subclass) {
                        case "AcDbPlotSettings":
                            obj.subclassMarker = grp.value.toString();
                            break;
                        case "AcDbLayout":
                            grp = p.rewindToPreviousGroup();
                            readingPlotSettings = false;
                            break;
                        default:
                            break;
                    }
                    break;
                case 1:
                    obj.pageSetupName = grp.value.toString();
                    break;
                case 2:
                    obj.nameOfSystemPrinterOrPlotConfigurationFile = grp.value.toString();
                    break;
                case 4:
                    obj.paperSize = grp.value.toString();
                    break;
                case 6:
                    obj.plotViewName = grp.value.toString();
                    break;
                case 40:
                    obj.leftMarginMillimeters = (Double) grp.value;
                    break;
                case 41:
                    obj.bottomMarginMillimeters = (Double) grp.value;
                    break;
                case 42:
                    obj.rightMarginMillimeters = (Double) grp.value;
                    break;
                case 43:
                    obj.topMarginMillimeters = (Double) grp.value;
                    break;
                case 44:
                    obj.paperWidthMillimeters = (Double) grp.value;
                    break;
                case 45:
                    obj.paperHeightMillimeters = (Double) grp.value;
                    break;
                case 46:
                    obj.xPlotOriginMillimeters = (Double) grp.value;
                    break;
                case 47:
                    obj.yPlotOriginMillimeters = (Double) grp.value;
                    break;
                case 48:
                    obj.xLowerLeftWindow = (Double) grp.value;
                    break;
                case 49:
                    obj.yLowerLeftWindow = (Double) grp.value;
                    break;
                case 140:
                    obj.xUpperRightWindow = (Double) grp.value;
                    break;
                case 141:
                    obj.yUpperRightWindow = (Double) grp.value;
                    break;
                case 142:
                    obj.customPrintScaleNumerator = (Double) grp.value;
                    break;
                case 143:
                    obj.customPrintScaleDenominator = (Double) grp.value;
                    break;
                case 70:
                    obj.plotLayoutFlag = (Integer) grp.value;
                    break;
                case 72:
                    obj.plotPaperUnits = (Integer) grp.value;
                    break;
                case 73:
                    obj.plotRotation = (Integer) grp.value;
                    break;
                case 74:
                    obj.plotType = (Integer) grp.value;
                    break;
                case 7:
                    obj.currentStyleSheet = grp.value.toString();
                    break;
                case 75:
                    obj.standardScaleType = (Integer) grp.value;
                    break;
                case 147:
                    obj.scaleFactor = (Double) grp.value;
                    break;
                case 148:
                    obj.xPaperImageOrigin = (Double) grp.value;
                    break;
                case 149:
                    obj.yPaperImageOrigin = (Double) grp.value;
                    break;
                default:
                    dxfCommonObjectParser.parse(p, grp, obj);
                    break;
            }
            if (readingPlotSettings) {
                grp = p.getNextGroup();
            }
        }
        return obj;
    }
}
