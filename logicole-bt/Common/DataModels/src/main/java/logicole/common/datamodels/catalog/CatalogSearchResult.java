package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogSearchResult {
    public String source;
    public String enterpriseItemIdentifier;
    public String catalogItemIdentifier;
}
