package logicole.common.datamodels.general.search;

import java.util.ArrayList;
import java.util.List;

public class SimpleSearchResult<T extends Object> {
    public Long total;
	public Integer limit;
	public List<T> results = new ArrayList<>();
}
