package logicole.servers.spacemanagement.business.conversion.models.sections;

import logicole.servers.spacemanagement.business.conversion.models.tables.*;

import java.util.ArrayList;
import java.util.List;

public class DxfTablesSection {
    public List<DxfDimStyle> dimStyles;
    public List<DxfLType> lTypes;
    public List<DxfLayer> layers;
    public List<DxfVport> viewports;
    public List<DxfBlockRecord> blockRecords;

    public DxfTablesSection() {
        dimStyles = new ArrayList<>();
        lTypes = new ArrayList<>();
        layers = new ArrayList<>();
        viewports = new ArrayList<>();
        blockRecords = new ArrayList<>();
    }
}
