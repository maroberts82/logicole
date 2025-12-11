package logicole.servers.spacemanagement.business.conversion.parsers.entityparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfImage;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfCommonEntityParser;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfImageParser {
    public static final DxfCommonEntityParser dxfCommonEntityParser = new DxfCommonEntityParser();

    public DxfGroup parseImage(DxfParser p, List<DxfEntity> entities) {
        DxfImage entity = new DxfImage();
        entity.entityType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 100:
                    entity.subclassMarker = grp.value.toString();
                    break;
                case 90:
                    entity.classVersion = (Integer) grp.value;
                    break;
                case 10:
                    entity.insertionPoint = DxfVertex.parseVertex(p, grp);
                    break;
                case 11:
                    entity.uVector = DxfVertex.parseVertex(p, grp);
                    break;
                case 12:
                    entity.vVector = DxfVertex.parseVertex(p, grp);
                    break;
                case 13:
                    entity.imageSizePixelsU = (Double) grp.value;
                    break;
                case 23:
                    entity.imageSizePixelsV = (Double) grp.value;
                    break;
                case 340:
                    entity.hardReferenceToImageDef = grp.value.toString();
                    break;
                case 70:
                    entity.imageDisplayProperties = (Integer) grp.value;
                    break;
                case 280:
                    entity.clippingState = (Integer) grp.value;
                    break;
                case 281:
                    entity.brightnessValue = (Integer) grp.value;
                    break;
                case 282:
                    entity.contrastValue = (Integer) grp.value;
                    break;
                case 283:
                    entity.fadeValue = (Integer) grp.value;
                    break;
                case 360:
                    entity.hardReferenceToImageDefReactor = grp.value.toString();
                    break;
                case 71:
                    entity.clippingBoundaryType = (Integer) grp.value;
                    break;
                case 91:
                    entity.numberOfClipBoundaryVertices = (Integer) grp.value;
                    break;
                case 14:
                    DxfVertex v = DxfVertex.parseVertex(p, grp);
                    entity.clipBoundaryVertices.add(v);
                    break;
                case 0:
                    break;
                default:
                    dxfCommonEntityParser.parseCommonEntityGroup(p, entity);
                    break;
            }
            if (grp.code == 0) {
                entities.add(entity);
                break;
            } else {
                grp = p.getNextGroup();
            }
        }
        return grp;
    }
}
