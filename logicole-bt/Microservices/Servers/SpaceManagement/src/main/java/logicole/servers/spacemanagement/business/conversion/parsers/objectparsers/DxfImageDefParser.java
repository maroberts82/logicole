package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfImageDef;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfImageDefParser {
    private DxfCommonObjectParser dxfCommonObjectParser = new DxfCommonObjectParser();

    public DxfGroup parseImageDef(DxfParser p, List<DxfObject> objects) {
        DxfImageDef obj = new DxfImageDef();
        obj.objectType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 100:
                    obj.subclassMarker = grp.value.toString();
                    break;
                case 90:
                    obj.classVersion = (Integer) grp.value;
                    break;
                case 1:
                    obj.filenameOfImage = grp.value.toString();
                    break;
                case 10:
                    obj.imageSizeInPixelsU = (Double) grp.value;
                    break;
                case 20:
                    obj.imageSizeInPixelsV = (Double) grp.value;
                    break;
                case 11:
                    obj.defaultPixelSizeU = (Double) grp.value;
                    break;
                case 12:
                    obj.defaultPixelSizeV = (Double) grp.value;
                    break;
                case 280:
                    obj.imageIsLoadedFlag = (Integer) grp.value;
                    break;
                case 281:
                    obj.resolutionUnits = (Integer) grp.value;
                    break;
                default:
                    dxfCommonObjectParser.parse(p, grp, obj);
                    break;
            }
            grp = p.getNextGroup();
            if (grp.code == 0) {
                objects.add(obj);
                break;
            }
        }
        return grp;
    }
}
