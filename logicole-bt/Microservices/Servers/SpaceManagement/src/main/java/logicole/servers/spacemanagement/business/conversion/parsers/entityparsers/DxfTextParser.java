package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfText;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfTextParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseText(DxfParser p, List<DxfEntity> entities) {
        DxfText entity = new DxfText();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        while (true) {
            if (p.atEndOfFile()) {
                break;
            }
            switch (grp.code) {
                case 10:
                    entity.firstAlignmentPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 11:
                    entity.secondAlignmentPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 40:
                    entity.textHeight = (Double)grp.value;
                    break;
                case 50:
                    entity.textRotation = (Double) grp.value;
                    break;
                case 1:
                    entity.value = (String)grp.value;
                    break;
                case 7:
                    entity.textStyleName = (String)grp.value;
                    break;
                case 72:
                    entity.horizontalJustification = (Integer)grp.value;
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
                case 39:
                    entity.thickness = (Double) grp.value;
                    break;
                case 41:
                    entity.xScaleFactorWidth = (Double) grp.value;
                    break;
                case 51:
                    entity.obliqueAngle = (Double) grp.value;
                    break;
                case 71:
                    entity.textGenerationFlags = (Integer) grp.value;
                    break;
                case 73:
                    entity.verticalJustification = (Integer) grp.value;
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
