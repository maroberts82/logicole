package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.product.Capacity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Features {
    public List<Capacity> capacity = new ArrayList<>();
    public List<Specification> specifications = new ArrayList<>();
    public Set<EEnvironmentalHazard> hazards = new HashSet<>();
}
