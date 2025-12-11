package logicole.servers.catalog.dao;

import logicole.common.datamodels.catalog.CommodityClass;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.regex.Pattern;


@Dependent
public class CommodityClassDao extends BaseCatalogDao<CommodityClass> {
    private static final String COLLECTION_NAME = "CommodityClass";

    public CommodityClassDao() {
        super(CommodityClass.class, COLLECTION_NAME);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public CommodityClass getByName(String commodityClassName, String militaryServiceCode) {
        Query<CommodityClass> query = this.getQuery();
        Pattern pattern = buildPattern(commodityClassName);
        query.criteria("commodityClassName").regexMatchIgnoreCase(pattern.pattern());
        query.criteria("militaryServiceCode").equal(militaryServiceCode);
        return query.get();
    }
}