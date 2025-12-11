package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfPolyLine;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfPolyLineParser {
    private DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parsePolyLine(DxfParser p, List<DxfEntity> entities) {
        DxfPolyLine entity = new DxfPolyLine();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        while (true) {
            if (p.atEndOfFile()) {
                break;
            }
            switch (grp.code) {
                case 100:
                    entity.subclassMarker = grp.value.toString();
                    break;
                case 10:
                    DxfVertex vertex = DxfVertex.parseVertex(p, grp);
                    entity.origin = vertex;
                    break;
                case 39:
                    entity.thickness = (Double)grp.value;
                    break;
                case 70:
                    entity.polyLineFlag = (Integer)grp.value;
                    break;
                case 40:
                    entity.defaultStartWidth = (Double)grp.value;
                    break;
                case 41:
                    entity.defaultEndWidth = (Double)grp.value;
                    break;
                case 71:
                    entity.meshMVertexCount = (Integer)grp.value;
                    break;
                case 72:
                    entity.meshNVertexCount = (Integer)grp.value;
                    break;
                case 73:
                    entity.smoothSurfaceMDensity = (Double)grp.value;
                    break;
                case 74:
                    entity.smoothSurfaceNDensity = (Double)grp.value;
                    break;
                case 75:
                    entity.curvesAndSmoothSurfaceType = (Integer)grp.value;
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
