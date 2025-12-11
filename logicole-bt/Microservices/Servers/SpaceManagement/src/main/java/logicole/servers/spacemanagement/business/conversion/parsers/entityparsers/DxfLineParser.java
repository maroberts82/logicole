package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfLine;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import java.util.List;

public class DxfLineParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseLine(DxfParser p, List<DxfEntity> entities) {
        DxfLine entity = new DxfLine();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 39:
                    entity.thickness = (Double) grp.value;
                    break;
                case 10:
                    entity.startPoint.setX((Double) grp.value);
                    break;
                case 20:
                    entity.startPoint.setY((Double) grp.value);
                    break;
                case 30:
                    entity.startPoint.setZ((Double) grp.value);
                    break;
                case 11:
                    entity.endPoint.setX((Double) grp.value);
                    break;
                case 21:
                    entity.endPoint.setY((Double) grp.value);
                    break;
                case 31:
                    entity.endPoint.setZ((Double) grp.value);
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
