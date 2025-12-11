package logicole.servers.spacemanagement.business.conversion.models;

import logicole.servers.spacemanagement.business.conversion.models.sections.*;

public class DxfDocument {
    public DxfHeaderSection headerSection;
    public DxfClassesSection classesSection;
    public DxfTablesSection tablesSection;
    public DxfBlocksSection blocksSection;
    public DxfEntitiesSection entitiesSection;
    public DxfObjectsSection objectsSection;

    public DxfSpaceInformation dxfSpaceInformation;

    public String filename;

    public DxfDocument() {
        headerSection = new DxfHeaderSection();
        classesSection = new DxfClassesSection();
        tablesSection = new DxfTablesSection();
        blocksSection = new DxfBlocksSection();
        entitiesSection = new DxfEntitiesSection();
        objectsSection = new DxfObjectsSection();
        dxfSpaceInformation = new DxfSpaceInformation();
    }
}
