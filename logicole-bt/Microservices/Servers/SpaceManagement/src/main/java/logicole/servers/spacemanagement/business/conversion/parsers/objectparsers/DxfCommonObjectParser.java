package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.common.general.util.string.StringUtil;
import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DxfCommonObjectParser {
    public DxfObject parse(DxfParser p, DxfGroup grp, DxfObject obj) {
        switch (grp.code) {
            case 5:
                obj.handle = grp.value.toString();
                break;
            case 102:
                String val = grp.value.toString();
                if (val.contains("ACAD_REACTORS")) {
                    obj.hasAcadReactorsGroup = true;
                } else if (val.contains("ACAD_XDICTIONARY")) {
                    obj.hasAcadDictionaryGroup = true;
                }
                break;
            case 330:
                if (obj.hasAcadReactorsGroup && StringUtil.isEmptyOrNull(obj.softPointerIdToOwnerDictionary)) {
                    obj.softPointerIdToOwnerDictionary = grp.value.toString();
                } else {
                    obj.softPointerIdToOwnerObject = grp.value.toString();
                }
                break;
            case 360:
                obj.hardPointerIdToOwnerDictionary = grp.value.toString();
                break;
        }
        return obj;
    }
}
