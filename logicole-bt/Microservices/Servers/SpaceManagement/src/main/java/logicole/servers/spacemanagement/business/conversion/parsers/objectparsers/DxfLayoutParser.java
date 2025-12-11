package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfLayout;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import java.util.List;

public class DxfLayoutParser {

    private DxfPlotSettingsParser dxfPlotSettingsParser = new DxfPlotSettingsParser();
    private DxfCommonObjectParser dxfCommonObjectParser = new DxfCommonObjectParser();

    public DxfGroup parseLayoutObject(DxfParser p, List<DxfObject> objects) {
        DxfLayout obj = new DxfLayout();
        obj.objectType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        while (true) {
            switch (grp.code) {
                case 102:
                    if (obj.startOfPersistentReactorsGroup == null) {
                        obj.startOfPersistentReactorsGroup = grp.value.toString();
                    } else {
                        obj.endOfPersistentReactorsGroup = grp.value.toString();
                    }
                    break;
                case 330:
                    if (obj.softPointerId == null) {
                        obj.softPointerId = grp.value.toString();
                    } else if (obj.softPointerIdToOwnerObject == null) {
                        obj.softPointerIdToOwnerObject = grp.value.toString();
                    } else {
                        obj.paperSpaceBlockTableRecordHandle = grp.value.toString();
                    }
                    break;
                case 100:
                    String subclass = grp.value.toString();
                    switch (subclass) {
                        case "AcDbPlotSettings":
                            obj.plotSettings = dxfPlotSettingsParser.parsePlotSettings(p);
                            break;
                        case "AcDbLayout":
                        default:
                            break;
                    }
                    break;
                case 1:
                    obj.layoutName = grp.value.toString();
                    break;
                case 70:
                    obj.controlFlag = (Integer) grp.value;
                    break;
                case 71:
                    obj.tabOrder = (Integer) grp.value;
                    break;
                case 10:
                    obj.minimumLimits = DxfVertex.parseVertex(p, grp);
                    break;
                case 11:
                    obj.maximumLimits = DxfVertex.parseVertex(p, grp);
                    break;
                case 12:
                    obj.insertionBasePoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 14:
                    obj.minimumExtents = DxfVertex.parseVertex(p, grp);
                    break;
                case 15:
                    obj.maximumExtents = DxfVertex.parseVertex(p, grp);
                    break;
                case 146:
                    obj.elevation = (Double) grp.value;
                    break;
                case 13:
                    obj.ucsOrigin = DxfVertex.parseVertex(p, grp);
                    break;
                case 16:
                    obj.ucsXAxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 17:
                    obj.ucsYAxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 76:
                    obj.orthographicType = (Integer) grp.value;
                    break;
                case 331:
                    obj.lastActiveViewportHandle = grp.value.toString();
                    break;
                case 345:
                    obj.namedUcsTableRecordHandle = grp.value.toString();
                    break;
                case 346:
                    obj.baseUcsTableRecordHandle = grp.value.toString();
                    break;
                default:
                    dxfCommonObjectParser.parse(p, grp, obj);
                    break;
            }
            grp = p.getNextGroup();
            if (grp.code == 0) {
                objects.add(obj);
                break;
            }
        }
        return grp;
    }
}
