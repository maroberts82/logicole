package logicole.servers.abi.business.search;

import logicole.common.datamodels.search.request.Aggregation;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class AbiAggregations {

    private List<Aggregation> aggregations;

    @PostConstruct
    public void init() {
        aggregations = new ArrayList<>();
        aggregations.add(new Aggregation("manufacturers", "manufacturer", 5000, "asc"));
        aggregations.add(new Aggregation("productCompositions", "productComposition", 5000, "asc"));
        aggregations.add(new Aggregation("trademarkBrandnamess", "trademarkBrandnames", 5000, "asc"));
        aggregations.add(new Aggregation("ages", "age", 5000, "asc"));
        aggregations.add(new Aggregation("genders", "gender", 5000, "asc"));
        aggregations.add(new Aggregation("sizeShapes", "sizeShape", 5000, "asc"));
        aggregations.add(new Aggregation("colors", "color", 5000, "asc"));
        aggregations.add(new Aggregation("flavors", "flavor", 5000, "asc"));
        aggregations.add(new Aggregation("fragrances", "fragrance", 5000, "asc"));
        aggregations.add(new Aggregation("sterileNonsteriles", "sterileNonsterile", 5000, "asc"));
        aggregations.add(new Aggregation("latexCodes", "latexCode", 5000, "asc"));
        aggregations.add(new Aggregation("disposibleReuseables", "disposibleReuseable", 5000, "asc"));
        aggregations.add(new Aggregation("diameters", "diameter", 5000, "asc"));
        aggregations.add(new Aggregation("volumes", "volume", 5000, "asc"));
        aggregations.add(new Aggregation("weights", "weight", 5000, "asc"));
        aggregations.add(new Aggregation("lengthWidthHeights", "lengthWidthHeight", 5000, "asc"));
        aggregations.add(new Aggregation("lengthWidthHeight2s", "lengthWidthHeight2", 5000, "asc"));
        aggregations.add(new Aggregation("productPropertiess", "productProperties", 5000, "asc"));
        aggregations.add(new Aggregation("locationss", "locations", 5000, "asc"));
        aggregations.add(new Aggregation("miscellaneouses", "miscellaneous", 5000, "asc"));
        aggregations.add(new Aggregation("unspscSegments", "unspscSegment", 5000, "asc"));
        aggregations.add(new Aggregation("unspscFamilies", "unspscFamily", 5000, "asc"));
        aggregations.add(new Aggregation("unspscClasses", "unspscClass", 5000, "asc"));
        aggregations.add(new Aggregation("unspscCommodities", "unspscCommodity", 5000, "asc"));
        aggregations.add(new Aggregation("productNouns", "productNoun", 5000, "asc"));
        aggregations.add(new Aggregation("productTypes", "productType", 5000, "asc"));
        aggregations.add(new Aggregation("commodityTypes", "commodityType", 5000, "asc"));
        aggregations.add(new Aggregation("deviceClasses", "deviceClassText", 5000, "asc"));
        aggregations.add(new Aggregation("devices", "deviceText", 5000, "asc"));
    }

    public List<Aggregation> getAggregations() {
        return this.aggregations;
    }
}
