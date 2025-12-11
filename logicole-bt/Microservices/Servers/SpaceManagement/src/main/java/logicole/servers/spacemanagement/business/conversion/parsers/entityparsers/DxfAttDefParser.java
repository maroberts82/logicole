package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfAttDef;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfAttDefParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseAttributeDefinition(DxfParser p, List<DxfEntity> entities) {
        DxfAttDef entity = new DxfAttDef();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 39:
                    entity.thickness = (Double) grp.value;
                    break;
                case 10:
                    entity.firstAlignmentPoint.setX((Double) grp.value);
                    break;
                case 20:
                    entity.firstAlignmentPoint.setY((Double) grp.value);
                    break;
                case 30:
                    entity.firstAlignmentPoint.setZ((Double) grp.value);
                    break;
                case 11:
                    entity.secondAlignmentPoint.setX((Double) grp.value);
                    break;
                case 21:
                    entity.secondAlignmentPoint.setY((Double) grp.value);
                    break;
                case 31:
                    entity.secondAlignmentPoint.setZ((Double) grp.value);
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
                    entity.textHeight = (Double) grp.value;
                    break;
                case 1:
                    entity.defaultValue = grp.value.toString();
                    break;
                case 50:
                    entity.textRotation = (Double) grp.value;
                    break;
                case 41:
                    entity.relativeXScaleFactor = (Double) grp.value;
                    break;
                case 51:
                    entity.obliqueAngle = (Double) grp.value;
                    break;
                case 7:
                    entity.textStyleName = grp.value.toString();
                    break;
                case 71:
                    entity.textGenerationFlags = (Integer) grp.value;
                    break;
                case 72:
                    entity.horizontalTextJustificationType = (Integer) grp.value;
                    break;
                case 3:
                    entity.promptString = grp.value.toString();
                    break;
                case 2:
                    entity.tagString = grp.value.toString();
                    break;
                case 70:
                    entity.attributeFlags = (Integer) grp.value;
                    break;
                case 73:
                    entity.fieldLength = (Integer) grp.value;
                    break;
                case 74:
                    entity.verticalTextJustificationType = (Integer) grp.value;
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
