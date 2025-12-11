package logicole.servers.spacemanagement.business.conversion.parsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVariable;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DxfHeaderParser {

    public DxfGroup parseHeader(DxfParser p) {
        DxfGroup grp = p.getNextGroup();
        DxfVariable currVar = new DxfVariable();
        String currVarName = null;
        DxfDocument dxfDocument = p.getDxfDocument();

        while (true) {
            if (p.atEndOfFile()) {
                break;
            }
            if ((grp.isGroup(0, "ENDSEC") && (currVarName != null))) {
                currVar.name = currVarName;
                dxfDocument.headerSection.variables.put(currVarName, currVar);
                p.rewindToPreviousGroup();
                break;
            }
            switch (grp.code) {
                case 9:
                    if (currVarName != null) {
                        currVar.name = currVarName;
                        dxfDocument.headerSection.variables.put(currVarName, currVar);
                        currVar = new DxfVariable();
                    }
                    currVarName = grp.value.toString();
                    p.onSubsectionChanged(currVarName);
                    break;
                case 10:
                    currVar.isSimple = false;
                    currVar.x = (double)grp.value;
                    currVar.value = new DxfVertex();
                    DxfVertex v = (DxfVertex) currVar.value;
                    v.setX(currVar.x);
                    break;
                case 20:
                    currVar.isSimple = false;
                    currVar.y = (double)grp.value;
                    v = (DxfVertex) currVar.value;
                    v.setY(currVar.y);
                    break;
                case 30:
                    currVar.isSimple = false;
                    currVar.z = (double)grp.value;
                    v = (DxfVertex) currVar.value;
                    v.setZ(currVar.z);
                    break;
                default:
                    currVar.isSimple = true;
                    currVar.value = grp.value;
                    break;
            }
            grp = p.getNextGroup();
        }
        return grp;
    }
}
