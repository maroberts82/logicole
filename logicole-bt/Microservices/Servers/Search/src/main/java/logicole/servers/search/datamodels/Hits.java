package logicole.servers.search.datamodels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Hits {
    public HitsTotal total;
    public Float max_score;
    public List<Hit> hits;
    public ObjectNode inner_hits;
}
