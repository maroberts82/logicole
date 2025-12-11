package logicole.common.datamodels.equipment.record;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.*;

public class AbiCountAdjustment {
    public List<String> ecriGuids = new ArrayList<>();
    public List<Integer> counts = new ArrayList<>();

    @JsonIgnore
    public void add(String ecriGuid, Integer i) {
        if (ecriGuids.contains(ecriGuid)) {
            int pos = ecriGuids.indexOf(ecriGuid);
            Integer currentCount = counts.get(pos);
            currentCount += i;
            counts.set(pos, currentCount);
        } else {
            ecriGuids.add(ecriGuid);
            counts.add(i);
        }
    }

    @JsonIgnore
    public Set<Map.Entry<String, Integer>> getItems() {
        Map map = new HashMap(ecriGuids.size());
        for (int i = 0; i < ecriGuids.size(); i++) {
            map.put(ecriGuids.get(i), counts.get(i));
        }
        return map.entrySet();
    }
}
