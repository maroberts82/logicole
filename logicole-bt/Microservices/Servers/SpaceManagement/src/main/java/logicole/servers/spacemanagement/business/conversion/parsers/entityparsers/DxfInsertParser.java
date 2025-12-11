package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfInsert;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import java.util.List;

public class DxfInsertParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseInsert(DxfParser p, List<DxfEntity> entities) {
        DxfInsert entity = new DxfInsert();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 66:
                    entity.variableAttributesFollowFlag = (Integer) grp.value;
                    break;
                case 2:
                    entity.blockName = grp.value.toString();
                    break;
                case 10:
                    entity.insertionPoint.setX((Double) grp.value);
                    break;
                case 20:
                    entity.insertionPoint.setY((Double) grp.value);
                    break;
                case 30:
                    entity.insertionPoint.setZ((Double) grp.value);
                    break;
                case 41:
                    entity.scaleFactor.setX((Double) grp.value);
                    break;
                case 42:
                    entity.scaleFactor.setY((Double) grp.value);
                    break;
                case 43:
                    entity.scaleFactor.setZ((Double) grp.value);
                    break;
                case 50:
                    entity.rotationAngle = (Double) grp.value;
                    break;
                case 70:
                    entity.columnCount = (Integer) grp.value;
                    break;
                case 71:
                    entity.rowCount = (Integer) grp.value;
                    break;
                case 44:
                    entity.columnSpacing = (Double) grp.value;
                    break;
                case 45:
                    entity.rowSpacing = (Double) grp.value;
                    break;
                case 210:
                    entity.extrusionDirection.setX((Double) grp.value);
                    break;
                case 220:
                    entity.extrusionDirection.setY((Double) grp.value);
                    break;
                case 230:
                    entity.extrusionDirection.setZ((Double) grp.value);
                    break;
                case 67:
                    entity.isPaperSpaceFlag = (Integer) grp.value;
                    break;
                case 60:
                    entity.isInvisibleFlag = (Integer) grp.value;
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
