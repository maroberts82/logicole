package logicole.gateway.services.abi.stagingrequest;

import logicole.common.general.util.string.StringUtil;

import java.util.ArrayList;
import java.util.List;

public class DistinctListUtil {
    private List<String> list;

    public DistinctListUtil() {
        list = new ArrayList<>();
    }

    public boolean addIfNotInList(String value) {
        if ((!StringUtil.isEmptyOrNull(value)) && (!list.contains(value))) {
            list.add(value);
            return true;
        } else {
            return StringUtil.isEmptyOrNull(value);
        }
    }
}
