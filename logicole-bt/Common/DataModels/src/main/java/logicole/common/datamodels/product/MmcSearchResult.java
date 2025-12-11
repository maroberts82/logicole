package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

public class MmcSearchResult extends PersistedEntity {
    public Integer foundCount;
    public Integer returnedCount;
    public List<MmcItem> products = new ArrayList<>();

    @JsonIgnore
    public String id;
    @JsonIgnore
    public String _metadata;
}
