package logicole.common.datamodels.asset.businesscontact;

import java.util.ArrayList;
import java.util.List;

public class FindContactsQuery {
    public String searchString;
    public String specificSkill;
    public List<String> specificTypes = new ArrayList<>();
    public List<String> searchFields = new ArrayList<>();
}
