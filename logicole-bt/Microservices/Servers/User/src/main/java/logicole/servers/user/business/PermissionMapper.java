package logicole.servers.user.business;

import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.RoleFunctionalArea;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PermissionMapper {

    List<RoleFunctionalArea> mapRoleFunctionalAreas(List<? extends Permission> permissions) {
        Map<String, RoleFunctionalArea> map = new HashMap<>();
        for (Permission permission : permissions) {
            if (map.containsKey(permission.functionalArea)) {
                map.get(permission.functionalArea).permissions.add(permission);
            } else {
                RoleFunctionalArea rfa = new RoleFunctionalArea();
                rfa.functionalArea = permission.functionalArea;
                List<Permission> rfaPermList = new ArrayList<>();
                rfaPermList.add(permission);
                rfa.permissions = rfaPermList;
                map.put(rfa.functionalArea, rfa);
            }
        }
        return new ArrayList<>(map.values());
    }
}
