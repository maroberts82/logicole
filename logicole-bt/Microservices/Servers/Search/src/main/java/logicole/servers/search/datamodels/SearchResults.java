package logicole.servers.search.datamodels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchResults {

    public Long took;
    public boolean timed_out;
    public Integer num_reduce_phases;
    public Shard _shards;
    public Hits hits;
    public Map<String, Map<String, Object>> aggregations;
}
