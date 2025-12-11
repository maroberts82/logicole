package logicole.common.datamodels.realpropertyproject;

import java.util.ArrayList;
import java.util.List;

public class RequirementPackage {
    public List<PackageChild> packageChildList;
    public List<String> spaceIdsToRemove = new ArrayList<>();
    public List<String> zoneIdsToRemove = new ArrayList<>();
    public List<String> sectionIdsToRemove = new ArrayList<>();
}
