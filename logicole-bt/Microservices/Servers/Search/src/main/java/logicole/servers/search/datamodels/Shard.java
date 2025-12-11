package logicole.servers.search.datamodels;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;

public class Shard {
    public Integer total;
    public Integer successful;
    public Integer failed;
    @JsonIgnore
    public Integer skipped;
    public List<ObjectNode> failures;
}
