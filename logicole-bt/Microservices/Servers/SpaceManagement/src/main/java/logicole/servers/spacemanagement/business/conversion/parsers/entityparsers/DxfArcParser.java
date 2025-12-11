package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfArc;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfArcParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseArc(DxfParser p, List<DxfEntity> entities) {
        DxfArc entity = new DxfArc();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 39:
                    entity.thickness = (Double) grp.value;
                    break;
                case 10:
                    entity.centerPoint.setX((Double) grp.value);
                    break;
                case 20:
                    entity.centerPoint.setY((Double) grp.value);
                    break;
                case 30:
                    entity.centerPoint.setZ((Double) grp.value);
                    break;
                case 40:
                    entity.radius = (Double) grp.value;
                    break;
                case 50:
                    entity.startAngle = (Double) grp.value;
                    break;
                case 51:
                    entity.endAngle = (Double) grp.value;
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
