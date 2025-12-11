package logicole.servers.abi.dao.packageunit;

import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class PackageUnitDao extends BaseAbiDao<PackageUnit> {

    @Inject
    private ObjectMapper objectMapper;

    public static final String PACK_TEXT_FIELD = "packText";

    public PackageUnitDao() {
        super(PackageUnit.class, "PackageUnit");
    }

    public PackageUnit getPackageUnitByDodPackUnit(String dodPackUnit) {
        Document filter = Document.parse("{dodPackUnit:'" + dodPackUnit + "'}");
        return findFirst(filter);
    }

    public PackageUnit getPackageUnitByAnsiPackUnit(String ansiPackUnit) {
        Document filter = Document.parse("{ansiPackUnit:'" + ansiPackUnit + "'}");
        return findFirst(filter);
    }

    public List<PackageUnit> getPackageUnitList() {
        Query<PackageUnit> query = getQuery();
        query.criteria("isPackUnit").equal(true);
        query.order(PACK_TEXT_FIELD);
        return query.asList();
    }

    public List<PackageUnit> getSizeUnitList() {
        Query<PackageUnit> query = getQuery();
        query.criteria("isSizeUnit").equal(true);
        query.order(PACK_TEXT_FIELD);
        return query.asList();
    }

    public List<PackageUnit> getWeightUnitList() {
        Query<PackageUnit> query = getQuery();
        query.criteria("isWeightUnit").equal(true);
        query.order(PACK_TEXT_FIELD);
        return query.asList();
    }

    public PackageUnit getPackageUnitByCode(String packageUnit) {
        Query<PackageUnit> query = getQuery();
        query.criteria("ansiPackUnit").equal(packageUnit);
        return query.get();
    }

    public PackageUnit getPackageUnitByName(String packText) {
        Query<PackageUnit> query = getQuery();
        query.criteria(PACK_TEXT_FIELD).equal(packText);
        return query.get();
    }

    public List<PackageUnit> getData(String collectionQueryObject) {
        Query<PackageUnit> query = getQuery();
        PackageUnit queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(PackageUnit.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.ansiPackUnit) ) {
                query.criteria("ansiPackUnit").equalIgnoreCase(queryObject.ansiPackUnit);
            }
            if (!StringUtil.isBlankOrNull(queryObject.dodPackUnit) ) {
                query.criteria("dodPackUnit").equalIgnoreCase(queryObject.dodPackUnit);
            }
            if (!StringUtil.isBlankOrNull(queryObject.packText) ) {
                query.criteria(PACK_TEXT_FIELD).equalIgnoreCase(queryObject.packText);
            }

            query.criteria("isPackUnit").equal(queryObject.isPackUnit);
            query.criteria("isSizeUnit").equal(queryObject.isSizeUnit);
            query.criteria("isWeightUnit").equal(queryObject.isWeightUnit);

        }
        return query.asList();
    }

    public List<PackageUnit> getAllData() {
        Query<PackageUnit> query = getQuery();
        return query.asList();
    }

    public SearchResult<PackageUnit> getPackageUnitsByCodeOrName(String unitType, String searchText,
                                                         Integer offset,
                                                         Integer limit) {
        SearchResult<PackageUnit> result = new SearchResult<>();
        result.aggregations = new ArrayList<>();

        Query<PackageUnit> query = this.getQuery();
        switch (unitType) {
            case "sizeunit":
                query.criteria("isSizeUnit").equal(true);
                break;
            case "weightunit":
                query.criteria("isWeightUnit").equal(true);
                break;
            case "packunit":
            default:
                query.criteria("isPackUnit").equal(true);
                break;
        }
        query.or(
                query.criteria("ansiPackUnit").regexMatchIgnoreCase(searchText),
                query.criteria("packText").regexMatchIgnoreCase(searchText)
        );

        result.total = query.count();
        query.order("packText");
        query.offset(offset);
        query.limit(limit);
        result.limit = limit;
        result.results = query.asList();
        return result;
    }

}
