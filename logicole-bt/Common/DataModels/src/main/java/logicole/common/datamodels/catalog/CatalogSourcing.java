package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.PackagingDetail;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogSourcing {
    public String catalogItemIdentifier;
    public CatalogItem templateRecord;
    public List<Catalog> catalogSourcingRecords;
}
