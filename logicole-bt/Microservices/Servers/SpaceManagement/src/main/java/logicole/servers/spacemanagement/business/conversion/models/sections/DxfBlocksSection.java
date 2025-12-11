package logicole.servers.spacemanagement.business.conversion.models.sections;

import logicole.servers.spacemanagement.business.conversion.models.DxfBlock;

import java.util.ArrayList;
import java.util.List;

public class DxfBlocksSection {
    public List<DxfBlock> blocks;

    public DxfBlocksSection() {
        blocks = new ArrayList<>();
    }
}
