package logicole.servers.search.business;


import com.fasterxml.jackson.databind.node.ObjectNode;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.general.exception.InvalidDataException;
import logicole.servers.search.datamodels.Hit;
import logicole.servers.search.datamodels.SearchResults;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ResponseEntityConverter {

    public DmlesSearchResponse convert(SearchResults rre, boolean includeScore)  {
        if (rre == null) {
            throw new InvalidDataException("Entity cannot be null");
        }
        DmlesSearchResponse response = new DmlesSearchResponse();
        response.total = String.valueOf(rre.hits.total.value);
        response.took = rre.took;
        response.hits.max_score = rre.hits.max_score;

        for (Hit hit : rre.hits.hits) {

            ObjectNode source = hit._source;
            if (includeScore) {
                source.put("_score", hit._score);
            }
            source.put("id", hit._id);
            if (hit.inner_hits != null) {
                source.put("inner_hits", hit.inner_hits);
            }
            response.hits.fields.add(source);
        }

        response.aggregations = rre.aggregations;

        return response;
    }
}
