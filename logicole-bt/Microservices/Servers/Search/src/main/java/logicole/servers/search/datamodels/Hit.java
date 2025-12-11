package logicole.servers.search.datamodels;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Hit {
    public String _index;
    public String _type;
    public String _id;
    public Float _score;
    public ObjectNode _source;
    public List<Object> sort;
    public ObjectNode inner_hits;
}
