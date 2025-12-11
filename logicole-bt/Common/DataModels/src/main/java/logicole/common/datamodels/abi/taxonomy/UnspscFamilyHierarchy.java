package logicole.common.datamodels.abi.taxonomy;

import java.util.ArrayList;
import java.util.List;

public class UnspscFamilyHierarchy extends UnspscFamily {
    public List<UnspscClassHierarchy> classes;
    public UnspscFamilyHierarchy() {
        super();
        classes = new ArrayList<>();
    }
}
