package logicole.common.datamodels.abi.taxonomy;

import java.util.ArrayList;
import java.util.List;

public class UnspscClassHierarchy extends UnspscClass {
    public List<UnspscCommodity> commodities;
    public UnspscClassHierarchy() {
        super();
        commodities = new ArrayList<>();
    }
}
