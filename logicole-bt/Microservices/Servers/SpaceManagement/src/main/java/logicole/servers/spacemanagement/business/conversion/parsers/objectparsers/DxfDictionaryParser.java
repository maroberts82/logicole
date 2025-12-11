package logicole.servers.spacemanagement.business.conversion.parsers.objectparsers;

import java.util.List;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfDictionaryEntryObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfDictionaryObject;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;

public class DxfDictionaryParser {
    private DxfCommonObjectParser dxfCommonObjectParser = new DxfCommonObjectParser();

    public DxfGroup parseDictionaryObject(DxfParser p, List<DxfObject> objects) {
        DxfDictionaryObject obj = new DxfDictionaryObject();
        obj.objectType = p.getCurrentGroup().value.toString();
        DxfGroup grp = p.getNextGroup();
        DxfDictionaryEntryObject entryObject = new DxfDictionaryEntryObject();

        while (true) {
            switch (grp.code) {
                case 3:
                    entryObject.entryName = grp.value.toString();
                    break;
                case 350:
                    entryObject.entryHandle = grp.value.toString();
                    p.getDxfDocument().objectsSection.entryLookup.put(entryObject.entryHandle, entryObject);
                    obj.entryObjects.put(entryObject.entryHandle, entryObject);
                    entryObject = new DxfDictionaryEntryObject();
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
