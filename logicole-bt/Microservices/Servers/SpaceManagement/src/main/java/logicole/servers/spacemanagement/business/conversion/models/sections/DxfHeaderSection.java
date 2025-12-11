package logicole.servers.spacemanagement.business.conversion.models.sections;

import logicole.servers.spacemanagement.business.conversion.models.DxfVariable;

import java.util.HashMap;
import java.util.Map;

public class DxfHeaderSection {
    public Map<String, DxfVariable> variables;

    public DxfHeaderSection() {
        variables = new HashMap<String, DxfVariable>();
    }
}
