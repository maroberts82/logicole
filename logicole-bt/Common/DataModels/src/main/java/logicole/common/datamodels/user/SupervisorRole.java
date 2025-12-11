package logicole.common.datamodels.user;

import java.util.ArrayList;
import java.util.List;

public class SupervisorRole extends RoleWithOptions<SupervisorRole.Options> {

    public class Options extends RoleWithOptions.Options{
        List<String> functionalAreas = new ArrayList<>();

    }
}
