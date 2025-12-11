package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfViewport;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import java.util.List;

public class DxfViewportParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseViewport(DxfParser p, List<DxfEntity> entities) {
        DxfViewport entity = new DxfViewport();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 100:
                    entity.subclassMarker = grp.value.toString();
                    break;
                case 10:
                    entity.centerPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 40:
                    entity.widthInPaperSpaceUnits = (Double) grp.value;
                    break;
                case 41:
                    entity.heightInPaperSpaceUnits = (Double) grp.value;
                    break;
                case 68:
                    entity.viewportStatusField = (Integer) grp.value;
                    break;
                case 69:
                    entity.viewportId = (Integer) grp.value;
                    break;
                case 12:
                    entity.dcsCenterPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 13:
                    entity.snapBasePoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 14:
                    entity.snapSpacing = DxfVertex.parseVertex(p, grp);
                    break;
                case 15:
                    entity.gridSpacing = DxfVertex.parseVertex(p, grp);
                    break;
                case 16:
                    entity.viewDirection = DxfVertex.parseVertex(p, grp);
                    break;
                case 17:
                    entity.viewTargetPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 42:
                    entity.perspectiveLensLength = (Double) grp.value;
                    break;
                case 43:
                    entity.frontClipPlaneZValue = (Double) grp.value;
                    break;
                case 44:
                    entity.backClipPlaneZValue = (Double) grp.value;
                    break;
                case 45:
                    entity.viewHeightInModelSpaceUnits = (Double) grp.value;
                    break;
                case 50:
                    entity.snapAngle = (Double) grp.value;
                    break;
                case 51:
                    entity.viewTwistAngle = (Double) grp.value;
                    break;
                case 72:
                    entity.circleZoomPercent = (Integer) grp.value;
                    break;
                case 341:
                    entity.frozenLayerObjectHandles.add(grp.value.toString());
                    break;
                case 90:
                    entity.viewportStatusFlags = (Integer) grp.value;
                    break;
                case 340:
                    entity.viewportClippingBoundryEntityHandle = grp.value.toString();
                    break;
                case 1:
                    entity.plotStyleSheetName = grp.value.toString();
                    break;
                case 281:
                    entity.renderMode = (Integer) grp.value;
                    break;
                case 71:
                    entity.ucsPerViewportFlag = (Integer) grp.value;
                    break;
                case 74:
                    entity.displayUcsIconAtOriginFlag = (Integer) grp.value;
                    break;
                case 110:
                    entity.ucsOrigin = DxfVertex.parseVertex(p, grp);
                    break;
                case 111:
                    entity.ucsXAxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 112:
                    entity.ucsYAxis = DxfVertex.parseVertex(p, grp);
                    break;
                case 345:
                    entity.namedUcsTableRecordHandle = grp.value.toString();
                    break;
                case 346:
                    entity.orthographicUcsTableRecordHandle = grp.value.toString();
                    break;
                case 79:
                    entity.orthographicTypeOfUcs = (Integer) grp.value;
                    break;
                case 146:
                    entity.elevation = (Double) grp.value;
                    break;
                default:
                    dxfCommonEntityParser.parseCommonEntityGroup(p, entity);
                    break;
            }
            grp = p.getNextGroup();
            if (grp.code == 0) {
                entities.add(entity);
                break;
            }
        }
        return grp;
    }
}
