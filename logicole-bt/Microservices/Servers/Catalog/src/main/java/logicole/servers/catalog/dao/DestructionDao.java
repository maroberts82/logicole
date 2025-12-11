package logicole.servers.catalog.dao;


import logicole.common.datamodels.abi.Destruction;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.regex.Pattern;


@Dependent
public class DestructionDao extends BaseCatalogDao<Destruction> {
    private static final String COLLECTION_NAME = "Destruction";

    public DestructionDao() {
        super(Destruction.class, COLLECTION_NAME);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public Destruction getByCode(String code) {
        Query<Destruction> query = this.getQuery();
        query.criteria("code").equal(code);
        return query.get();
    }
}