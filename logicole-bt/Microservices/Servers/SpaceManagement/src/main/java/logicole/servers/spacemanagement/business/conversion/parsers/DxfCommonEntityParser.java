package logicole.servers.spacemanagement.business.conversion.parsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DxfCommonEntityParser {
    public DxfEntity parseCommonEntityGroup(DxfParser p, DxfEntity entity) {
        DxfGroup grp = p.getCurrentGroup();
        switch (grp.code) {
            case 5:
                entity.handle = grp.value.toString();
                break;
            case 6:
                entity.lineTypeName = grp.value.toString();
                break;
            case 8:
                entity.layerName = grp.value.toString();
                break;
            case 62:
                entity.colorNumber = (Integer)grp.value;
                break;
            case 330:
                entity.blockRecordHandle = grp.value.toString();
                break;
            case 60:
                entity.isInvisibleFlag = (Integer)grp.value;
                break;
            case 67:
                entity.isPaperSpaceFlag = (Integer)grp.value;
                break;
            case 102:
                String appGroup = grp.value.toString();
                switch (appGroup) {
                    case "{ACAD_REACTORS":
                        entity.persistentReactorsGroup = readAppGroupStringData(p, 330);
                        break;
                    case "{ACAD_XDICTIONARY":
                        entity.extensionDictionaryGroup = readAppGroupStringData(p, 360);
                        break;
                    default:
                        break;
                }
                break;
            default:
                break;
        }
        return entity;
    }

    private static List<String> readAppGroupStringData(DxfParser p, int appGroupCode) {
        List<String> list = new ArrayList<>();
        while(true) {
            DxfGroup grp = p.getNextGroup();
            if (grp.code == appGroupCode) {
                list.add(grp.value.toString());
            } else if (grp.code == 102) {
                break;
            }
        }
        return ((list.isEmpty()) ? null : list);
    }
}
