package logicole.servers.catalog.dao;


import logicole.common.datamodels.abi.ControlledInventoryItemCode;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.regex.Pattern;


@Dependent
public class ControlledInventoryItemCodeDao extends BaseCatalogDao<ControlledInventoryItemCode> {
    private static final String COLLECTION_NAME = "ControlledInventoryItemCode";

    public ControlledInventoryItemCodeDao() {
        super(ControlledInventoryItemCode.class, COLLECTION_NAME);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public ControlledInventoryItemCode getByCode(String code) {
        Query<ControlledInventoryItemCode> query = this.getQuery();
        query.criteria("code").equal(code);
        return query.get();
    }
}