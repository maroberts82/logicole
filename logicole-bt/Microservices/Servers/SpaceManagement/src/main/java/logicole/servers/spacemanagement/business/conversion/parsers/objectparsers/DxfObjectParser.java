package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfOtherObject;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DxfObjectParser {

    private DxfImageDefParser dxfImageDefParser = new DxfImageDefParser();
    private DxfImageDefReactorParser dxfImageDefReactorParser = new DxfImageDefReactorParser();
    private DxfGroupObjectParser dxfGroupObjectParser = new DxfGroupObjectParser();
    private DxfLayoutParser dxfLayoutParser = new DxfLayoutParser();
    private DxfDictionaryParser dxfDictionaryParser = new DxfDictionaryParser();
    
    public DxfGroup parseObjects(DxfParser p) {
        List<DxfObject> objects = new ArrayList<>();
        DxfGroup grp = addToObjectsList(p, objects);
        p.getDxfDocument().objectsSection.objects.addAll(objects);
        return grp;
    }

    private DxfGroup addToObjectsList(DxfParser p, List<DxfObject> objects) {
        DxfGroup grp = p.getNextGroup();
        while (true) {
            p.onSubsectionChanged(grp.value.toString());
            switch (grp.value.toString()) {
                case "IMAGEDEF":
                    grp = dxfImageDefParser.parseImageDef(p, objects);
                    break;
                case "IMAGEDEF_REACTOR":
                    grp = dxfImageDefReactorParser.parseImageDefReactor(p, objects);
                    break;
                case "GROUP":
                    grp = dxfGroupObjectParser.parseGroupObject(p, objects);
                    break;
                case "LAYOUT":
                    grp = dxfLayoutParser.parseLayoutObject(p, objects);
                    break;
                case "DICTIONARY":
                    grp = dxfDictionaryParser.parseDictionaryObject(p, objects);
                    break;
                case "ACAD_PROXY_OBJECT":
                case "ACDBDICTIONARYWDFLT":
                case "ACDBPLACEHOLDER":
                case "DICTIONARYVAR":
                case "IDBUFFER":
                case "LAYER_INDEX":
                case "MLINESTYLE":
                case "OBJECT_PTR":
                case "PLOTSETTINGS":
                case "RASTERVARIABLES":
                case "SPATIAL_INDEX":
                case "SPATIAL_FILTER":
                case "SORTENTSTABLE":
                case "XRECORD":
                default:
                    DxfOtherObject obj = new DxfOtherObject();
                    obj.objectType = grp.value.toString();
                    while (true) {
                        grp = p.getNextGroup();
                        if (grp.code == 0) {
                            objects.add(obj);
                            break;
                        } else {
                            obj.groups.add(grp);
                        }
                    }
                    break;
            }
            if (grp.isGroup(0, "ENDSEC")) {
                grp = p.rewindToPreviousGroup();
                break;
            }
        }
        return grp;
    }
}
