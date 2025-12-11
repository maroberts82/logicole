package logicole.servers.spacemanagement.business.conversion;

import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.business.conversion.converters.IConversionMessageCallback;
import logicole.servers.spacemanagement.business.conversion.models.DxfDocument;
import logicole.servers.spacemanagement.business.conversion.models.DxfGroup;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfEntity;
import logicole.servers.spacemanagement.business.conversion.models.entities.DxfViewport;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfLayout;
import logicole.servers.spacemanagement.business.conversion.models.objects.DxfObject;
import logicole.servers.spacemanagement.business.conversion.models.tables.DxfBlockRecord;
import logicole.servers.spacemanagement.business.conversion.models.tables.DxfLayer;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfBlocksParser;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfHeaderParser;
import logicole.servers.spacemanagement.business.conversion.parsers.DxfTablesParser;
import logicole.servers.spacemanagement.business.conversion.parsers.entityparsers.DxfEntityParser;
import logicole.servers.spacemanagement.business.conversion.parsers.objectparsers.DxfObjectParser;

import javax.enterprise.context.ApplicationScoped;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DxfParser extends BaseManager {

    private DxfHeaderParser dxfHeaderParser = new DxfHeaderParser();
    private DxfEntityParser dxfEntityParser = new DxfEntityParser();
    private DxfBlocksParser dxfBlocksParser = new DxfBlocksParser();
    private DxfTablesParser dxfTablesParser = new DxfTablesParser();
    private DxfObjectParser dxfObjectParser = new DxfObjectParser();

    private String[] lines;
    private int idx = 0;
    private DxfDocument dxfDocument;
    protected DxfGroup currentGroup;

    protected String sectionBeingProcessed;
    protected String subsectionBeingProcessed;

    protected DxfParser() {

    }

    public int getIdx() {
        return idx;
    }

    public DxfDocument getDxfDocument() {
        return this.dxfDocument;
    }

    public DxfDocument parseFile(String filename, IConversionMessageCallback msgCallback) throws IOException {
        File f = new File(filename);
        msgCallback.information("Parsing file " + f.getName());
        List<String> contents = Files.readAllLines(f.toPath());
        msgCallback.information("Read " + contents.size() + " lines.");
        DxfParser p = new DxfParser();
        p.lines = new String[contents.size()];
        p.lines = contents.toArray(p.lines);
        p.dxfDocument = new DxfDocument();
        p.dxfDocument.filename = filename;
        p.buildContent(msgCallback);
        p.identifySpaces();
        return p.dxfDocument;
    }

    public DxfGroup getNextGroup() {
        DxfGroup grp = null;
        if (this.idx < this.lines.length) {
            grp = getGroup(this.idx);
            this.currentGroup = grp;
            this.idx += 2;
        }
        return grp;
    }

    public DxfGroup getCurrentGroup() {
        return this.currentGroup;
    }

    public DxfGroup getGroup(int index) {
        DxfGroup group = null;
        if ((currentGroup != null) && (currentGroup.isGroup(0, "EOF"))) {
            group = currentGroup;
        } else {
            int code = Integer.parseInt(this.lines[index].trim());
            Object value = DxfGroup.parseValue(code, lines[index + 1]);
            group = new DxfGroup();
            group.code = code;
            group.value = value;
        }
        return group;
    }

    public DxfGroup rewindToPreviousGroup() {
        this.idx -= 4;
        DxfGroup grp = null;
        if (this.idx < 0) {
            this.idx = 0;
        }
        grp = getGroup(this.idx);
        this.idx += 2;
        currentGroup = grp;
        return grp;
    }

    public boolean atEndOfFile() {
        return (idx >= lines.length);
    }

    public void onSectionChanged(String newSection) {
        this.sectionBeingProcessed = newSection;
        this.subsectionBeingProcessed = null;
    }

    public void onSubsectionChanged(String newSubsection) {
        this.subsectionBeingProcessed = newSubsection;
    }

    protected void buildContent(IConversionMessageCallback msgCallback) {
        try {
            boolean looping = true;
            msgCallback.information("Parsing sections.");
            while (looping) {
                if (atEndOfFile()) {
                    break;
                }
                DxfGroup grp = getNextGroup();
                if ((grp == null) || (grp.valueMatches("EOF"))) {
                    break;
                }
                String strValue = grp.value.toString();
                switch (strValue) {
                    case "SECTION":
                        break;
                    case "HEADER":
                        onSectionChanged(strValue);
                        dxfHeaderParser.parseHeader(this);
                        break;
                    case "ENTITIES":
                        onSectionChanged(strValue);
                        dxfEntityParser.parseEntities(this);
                        break;
                    case "ENDSEC":
                        break;
                    case "BLOCKS":
                        onSectionChanged(strValue);
                        dxfBlocksParser.parseBlocks(this);
                        break;
                    case "TABLES":
                        onSectionChanged(strValue);
                        dxfTablesParser.parseTables(this);
                        break;
                    case "OBJECTS":
                        onSectionChanged(strValue);
                        dxfObjectParser.parseObjects(this);
                        break;
                    case "CLASSES":
                        onSectionChanged(strValue);
                        do {
                            grp = getNextGroup();
                        } while (!grp.valueMatches("ENDSEC"));
                        getNextGroup();
                        break;
                    case "EOF":
                        looping = false;
                        break;
                    default:
                        break;
                }
                if (!looping) {
                    break;
                }
            }
            msgCallback.information("Parsing complete.");
            msgCallback.information("  Variable Count: " + this.dxfDocument.headerSection.variables.keySet().size());
            msgCallback.information("  Blocks Count: " + this.dxfDocument.blocksSection.blocks.size());
            msgCallback.information("  Table Block Records Count: " + this.dxfDocument.tablesSection.blockRecords.size());
            msgCallback.information("  Styles Count: " + this.dxfDocument.tablesSection.dimStyles.size());
            msgCallback.information("  Line Types Count: " + this.dxfDocument.tablesSection.lTypes.size());
            msgCallback.information("  Entity Count: " + this.dxfDocument.entitiesSection.entities.size());
            msgCallback.information("  Objects Count: " + this.dxfDocument.objectsSection.objects.size());
            msgCallback.information("  Layers Count: " + this.dxfDocument.tablesSection.layers.size() +
                " [ " + String.join(", ", getLayerNameList()) + " ]");
            msgCallback.information("  Text Layers Count: " + 
                this.dxfDocument.entitiesSection.textLayers.size() + " [" + 
                String.join(", ", this.dxfDocument.entitiesSection.textLayers) + " ]");
            msgCallback.information("  Attribute Definition Layers Count: " + 
                this.dxfDocument.entitiesSection.attDefLayers.size() + " [" + 
                String.join(", ", this.dxfDocument.entitiesSection.attDefLayers) + " ]");
        } catch (Exception ex) {
            String message = buildErrorMessage(ex);
            msgCallback.error(message);
            throw new ApplicationException(message);
        }
    }

    private List<String> getLayerNameList() {
        List<String> layerNames = new ArrayList<>();
        this.dxfDocument.tablesSection.layers.forEach(obj -> {
            String layerName = obj.layerName;
            if (StringUtil.isBlankOrNull(layerName)) {
                layerName = "Null";
            }
            layerNames.add(layerName);
        });
        return layerNames;
    }

    protected String buildErrorMessage(Exception ex) {
        StringBuilder buf = new StringBuilder();
        buf.append("Error occurred while parsing DXF file.\r\n");
        buf.append("  Line: " + idx + " of " + lines.length + " lines.\r\n");
        buf.append("  Section being processed: " + sectionBeingProcessed + "\r\n");
        if (!StringUtil.isBlankOrNull(subsectionBeingProcessed + "\r\n")) {
            buf.append("  Subsection being processed: " + subsectionBeingProcessed + "\r\n");
        }
        if (currentGroup != null) {
            buf.append("  Last Code Read: " + currentGroup.code + "\r\n");
            buf.append("  Last Value Read: " + currentGroup.value.toString() + "\r\n");
        } else {
            buf.append("  Current Group is NULL.");
        }
        String exceptionName = ex.getClass().getSimpleName();
        String exMsg = ex.getMessage();
        buf.append("  Message: (" + exceptionName + ") " + exMsg);
        return buf.toString();
    }


    protected void identifySpaces() {
        List<String> blockRecordHandles = getBlockRecordHandlesForEntities(dxfDocument);
        identifyModelAndPaperSpaceBlockRecords(dxfDocument, blockRecordHandles);
        identifyLayoutsAndViewports(dxfDocument);
    }

    protected List<String> getBlockRecordHandlesForEntities(DxfDocument dxfDocument) {
        List<String> blockRecordHandles = new ArrayList<>();
        for (DxfEntity entity : dxfDocument.entitiesSection.entities) {
            String blockRecordHandle = entity.blockRecordHandle;
            if (blockRecordHandle == null) {
                continue;
            }
            if (!listContainsString(blockRecordHandles, blockRecordHandle)) {
                blockRecordHandles.add(blockRecordHandle);
            }
        }
        return blockRecordHandles;
    }

    protected void identifyModelAndPaperSpaceBlockRecords(DxfDocument dxfDocument, List<String> blockRecordHandles) {
        for (String blockRecordHandle : blockRecordHandles) {
            for (DxfBlockRecord blockRecord : dxfDocument.tablesSection.blockRecords) {
                if (blockRecord.handle.equalsIgnoreCase(blockRecordHandle)) {
                    switch (blockRecord.tableName) {
                        case "*Model_Space":
                            dxfDocument.dxfSpaceInformation.modelSpaceBlockRecord = blockRecord;
                            break;
                        case "*Paper_Space":
                            dxfDocument.dxfSpaceInformation.paperSpaceBlockRecord = blockRecord;
                            break;
                        default:
                            break;
                    }
                    if ((dxfDocument.dxfSpaceInformation.modelSpaceBlockRecord != null) &&
                            (dxfDocument.dxfSpaceInformation.paperSpaceBlockRecord != null)) {
                        break;
                    }
                }
            }
        }
    }

    protected void identifyLayoutsAndViewports(DxfDocument dxfDocument) {
        for (DxfObject obj : dxfDocument.objectsSection.objects) {
            if (obj.objectType.equalsIgnoreCase("LAYOUT")) {
                DxfLayout layout = (DxfLayout) obj;
                if (layout.paperSpaceBlockTableRecordHandle.equalsIgnoreCase(dxfDocument.dxfSpaceInformation.modelSpaceBlockRecord.handle)) {
                    dxfDocument.dxfSpaceInformation.modelSpaceLayout = layout;
                } else if ((dxfDocument.dxfSpaceInformation.paperSpaceBlockRecord != null) &&
                        (layout.paperSpaceBlockTableRecordHandle.equalsIgnoreCase(dxfDocument.dxfSpaceInformation.paperSpaceBlockRecord.handle))) {
                    dxfDocument.dxfSpaceInformation.paperSpaceLayout = layout;
                    identifyPaperSpaceViewport(dxfDocument);
                }
            }
        }
    }

    protected void identifyPaperSpaceViewport(DxfDocument dxfDocument) {
        for (DxfEntity ent : dxfDocument.entitiesSection.entities) {
            if (ent.entityType.equalsIgnoreCase("VIEWPORT")) {
                DxfViewport vp = (DxfViewport) ent;
                if (dxfDocument.dxfSpaceInformation.paperSpaceLayout.lastActiveViewportHandle.equalsIgnoreCase(vp.handle)) {
                    dxfDocument.dxfSpaceInformation.paperSpaceViewport = vp;
                }
            }
        }
    }

    protected static boolean listContainsString(List<String> list, String value) {
        boolean found = false;
        for (String entry : list) {
            if (entry.equals(value)) {
                found = true;
                break;
            }
        }
        return found;
    }

}
