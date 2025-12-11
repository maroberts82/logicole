package logicole.servers.abi.dao;


import logicole.common.datamodels.abi.Restriction;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.regex.Pattern;


@Dependent
public class RestrictionDao extends BaseAbiDao<Restriction> {
    private static final String COLLECTION_NAME = "Restriction";

    public RestrictionDao() {
        super(Restriction.class, COLLECTION_NAME);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public Restriction getByCode(String code) {
        Query<Restriction> query = this.getQuery();
        query.criteria("code").equal(code);
        return query.get();
    }
}