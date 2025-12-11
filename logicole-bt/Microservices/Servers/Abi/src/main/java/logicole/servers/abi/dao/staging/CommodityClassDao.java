package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class CommodityClassDao extends BaseAbiDao<CommodityClass> {

    public CommodityClassDao() {
        super(CommodityClass.class, "commodityClass", true);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public CommodityClass getByName(String commodityClassName, String milServiceId) {
        Query<CommodityClass> query = this.getQuery();
        Pattern pattern = buildPattern(commodityClassName);
        query.criteria("commodityClassName").regexMatchIgnoreCase(pattern.pattern());
        query.criteria("milServiceId").equal(milServiceId);
        return query.get();
    }

    public List<CommodityClass> getCommodityClasses(String militaryServiceCode) {
        Query<CommodityClass> query = getQuery();
        query.field("militaryServiceCode").equal(militaryServiceCode);
        return query.asList();
    }
}
