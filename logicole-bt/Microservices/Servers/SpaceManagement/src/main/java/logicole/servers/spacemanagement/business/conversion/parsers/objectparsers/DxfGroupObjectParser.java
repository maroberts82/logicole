package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfGroupObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import java.util.List;
import java.util.Objects;

public class DxfGroupObjectParser {
    private DxfCommonObjectParser dxfCommonObjectParser = new DxfCommonObjectParser();

    public DxfGroup parseGroupObject(DxfParser p, List<DxfObject> objects) {
        DxfGroupObject obj = new DxfGroupObject();
        obj.objectType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();

        while (true) {
            switch (grp.code) {
                case 300:
                    obj.groupDescription = grp.value.toString();
                    break;
                case 330:
                    if (Objects.isNull(obj.dictionaryHandle)) {
                        obj.dictionaryHandle = grp.value.toString();
                    } else if (Objects.isNull(obj.ownerObjectHandle)) {
                        obj.ownerObjectHandle = grp.value.toString();
                    }
                    break;
                case 70:
                    obj.unnamedFlag = (int) grp.value;
                    break;
                case 71:
                    obj.selectabilityFlag = (int) grp.value;
                    break;
                case 340:
                    obj.groupEntityHandles.add(grp.value.toString());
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
