package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfImageDefReactor;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class DxfImageDefReactorParser {
    private DxfCommonObjectParser dxfCommonObjectParser = new DxfCommonObjectParser();

    public DxfGroup parseImageDefReactor(DxfParser p, List<DxfObject> objects) {
        DxfImageDefReactor obj = new DxfImageDefReactor();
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
                case 330:
                    obj.objectIdForAssociatedImageObject = grp.value.toString();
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
