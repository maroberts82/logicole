package logicole.servers.abi.dao.staging;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.abi.staging.CommodityType;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class CommodityTypeDao extends BaseAbiDao<CommodityType> {

    public CommodityTypeDao() {
        super(CommodityType.class, COMMODITY_TYPE, true);
    }

    @Inject
    private ObjectMapper objectMapper;

    private static final String UNSPSC_CODE = "unspscCode";
    private static final String OTHER = "Other";
    private static final String COMMODITY_TYPE = "commodityType";

    public List<String> getCommodityTypeList() {
        Query query = this.getQuery();

        List<String> valueList = query.distinct(COMMODITY_TYPE, new BasicDBObject());
        if (!valueList.contains(OTHER)) {
            valueList.add(OTHER);
        }
        if (!valueList.contains("Equipment")) {
            valueList.add("Equipment");
        }
        valueList.sort((left, right) ->
                (left.compareTo(right))
        );
        return valueList;
    }

    public CommodityType findByUnspscCode(Integer unspscCode) {
        Query<CommodityType> query = getQuery();
        query.criteria(UNSPSC_CODE).equal(unspscCode);
        return query.get();
    }

    public List<CommodityType> getAllData() {
        Query<CommodityType> query = getQuery();
        return query.asList();
    }


    public List<CommodityType> getData(String collectionQueryObject) {
        Query<CommodityType> query = getQuery();
        CommodityType queryObject = null;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(CommodityType.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.commodityType)) {
                query.criteria(COMMODITY_TYPE).equalIgnoreCase(queryObject.commodityType);
            }
            if (!StringUtil.isBlankOrNull(queryObject.classTitle)) {
                query.criteria("classTitle").equalIgnoreCase(queryObject.classTitle);
            }
            if (queryObject.unspscCode != null) {
                query.criteria(UNSPSC_CODE).equal(queryObject.unspscCode);
            }
        }
        return query.asList();
    }

    public Long getRecordCount() {
        Query<CommodityType> query = getQuery();
        return query.count();
    }

    public String getCommodityType(Integer unspscCode) {
        String commodityType = OTHER;
        Integer unspscClassCode = Math.floorDiv(unspscCode, 100) * 100;
        Query<CommodityType> query = getQuery();
        query.criteria(UNSPSC_CODE).equal(unspscClassCode);
        CommodityType type = query.get();
        if (type != null) commodityType = type.commodityType;
        return commodityType;
    }
}
