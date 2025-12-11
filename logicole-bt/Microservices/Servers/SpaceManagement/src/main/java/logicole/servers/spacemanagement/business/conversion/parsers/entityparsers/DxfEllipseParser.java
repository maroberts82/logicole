package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEllipse;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfEllipseParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseEllipse(DxfParser p, List<DxfEntity> entities) {
        DxfEllipse entity = new DxfEllipse();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 10:
                    entity.centerPoint.setX((Double) grp.value);
                    break;
                case 20:
                    entity.centerPoint.setY((Double) grp.value);
                    break;
                case 30:
                    entity.centerPoint.setZ((Double) grp.value);
                    break;
                case 11:
                    entity.majorAxisEndpoint.setX((Double) grp.value);
                    break;
                case 21:
                    entity.majorAxisEndpoint.setY((Double) grp.value);
                    break;
                case 31:
                    entity.majorAxisEndpoint.setZ((Double) grp.value);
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
                case 40:
                    entity.minorToMajorAxisRatio = (Double) grp.value;
                    break;
                case 41:
                    entity.startParameter = (Double) grp.value;
                    break;
                case 42:
                    entity.endParameter = (Double) grp.value;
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
