package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfBulge;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfLwPolyLine;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

    @ApplicationScoped
public class DxfLwPolyLineParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseLwPolyLine(DxfParser p, List<DxfEntity> entities) {
        DxfLwPolyLine entity = new DxfLwPolyLine();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        while (true) {
            if (p.atEndOfFile()) {
                break;
            }
            switch (grp.code) {
                case 10:
                    DxfVertex vertex = DxfVertex.parseVertex(p, grp);
                    entity.dataList.add(vertex);
                    break;
                case 38:
                    entity.elevation = (Double) grp.value;
                    break;
                case 39:
                    entity.thickness = (Double) grp.value;
                    break;
                case 42:
                    DxfBulge bulge = new DxfBulge();
                    bulge.value = (Double)grp.value;
                    entity.dataList.add(bulge);
                    break;
                case 43:
                    entity.constantWidth = (Double)grp.value;
                    break;
                case 70:
                    entity.polyLineFlag = (Integer)grp.value;
                    break;
                case 90:
                    entity.numberOfVertices = (Integer)grp.value;
                    break;
                case 100:
                    entity.subClass = grp.value.toString();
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
                case 370:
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
