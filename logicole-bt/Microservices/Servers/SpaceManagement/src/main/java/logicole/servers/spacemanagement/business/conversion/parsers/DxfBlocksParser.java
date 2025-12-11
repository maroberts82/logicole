package logicole.servers.spacemanagement.business.conversion.parsers;

import logicole.servers.spacemanagement.business.conversion.DxfParser;
import logicole.servers.spacemanagement.business.conversion.models.DxfBlock;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.DxfVertex;
import logicole.servers.spacemanagement.business.conversion.parsers.entityparsers.DxfEntityParser;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DxfBlocksParser {

    private DxfEntityParser dxfEntityParser = new DxfEntityParser();

    public DxfGroup parseBlocks(DxfParser p) {
        DxfGroup grp = null;
        boolean looping = true;
        while (looping) {
            if (p.atEndOfFile()) {
                break;
            }
            grp = p.getNextGroup();
            if ((grp == null) || (grp.isGroup(0, "EOF"))) {
                break;
            }
            if (grp.code == 0) {
                String val = grp.value.toString();
                switch (val) {
                    case "ENDSEC":
                        looping = false;
                        break;
                    case "BLOCK":
                        p.onSubsectionChanged(val);
                        grp = parseBlock(p);
                        break;
                    default:
                        break;
                }
            }
        }
        return grp;
    }

    private DxfGroup parseBlock(DxfParser p) {
        DxfBlock block = new DxfBlock();
        DxfGroup grp = p.getNextGroup();
        DxfDocument dxfDocument = p.getDxfDocument();

        while (!grp.valueMatches("EOF")) {
            if (p.atEndOfFile()) {
                break;
            }
            switch (grp.code) {
                case 1:
                    block.xRefPath = grp.value.toString();
                    break;
                case 2:
                    block.name = grp.value.toString();
                    p.onSubsectionChanged(block.name);
                    break;
                case 3:
                    block.name2 = grp.value.toString();
                    break;
                case 4:
                    block.description = grp.value.toString();
                    break;
                case 5:
                    block.handle = grp.value.toString();
                    break;
                case 8:
                    block.layer = grp.value.toString();
                    break;
                case 10:
                    block.position = DxfVertex.parseVertex(p, grp);
                    break;
                case 67:
                    block.paperSpace = grp.getBooleanValue();
                    break;
                case 70:
                    if (grp.valueMatches(0)) {
                        block.blockType = grp.value;
                    }
                    break;
                case 100:
                    // subclass marker (AcDbEntity)
                    if (block.layerMarker == null) {
                        block.layerMarker = grp.value.toString();
                    } else {
                        block.blockMarker = grp.value.toString();
                    }
                    break;
                case 102:
                    // skip application defined group
                    while (true) {
                        grp = p.getNextGroup();
                        if (grp.code == 102) {
                            break;
                        }
                    }
                    break;
                case 330:
                    block.ownerHandle = grp.value.toString();
                    break;
                case 0:
                    if ("ENDBLK".equalsIgnoreCase(grp.value.toString())) {
                        if (block != null) {
                            dxfDocument.blocksSection.blocks.add(block);
                        }
                        boolean lookingForBlockEnd = true;
                        while (lookingForBlockEnd) {
                            if (grp.isGroup(100, "AcDbBlockEnd")) {
                                break;
                            }
                            grp = p.getNextGroup();
                        }
                        block = null;
                        break;
                    }
                    else if ("ENDSEC".equalsIgnoreCase(grp.value.toString())) {
                        if (block != null) {
                            dxfDocument.blocksSection.blocks.add(block);
                        }
                        p.rewindToPreviousGroup();
                        block = null;
                        break;
                    }
                    if ("BLOCK".equalsIgnoreCase(grp.value.toString())) {
                        p.rewindToPreviousGroup();
                    } else {
                        p.rewindToPreviousGroup();
                        grp = dxfEntityParser.parseEntities(p, block);
                    }
                    break;
                default:
                    break;
            }
            if (grp.code == 0) {
                break;
            }
            grp = p.getNextGroup();
        }
        return grp;
    }
}
