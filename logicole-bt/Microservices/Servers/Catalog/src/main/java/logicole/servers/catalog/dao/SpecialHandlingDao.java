package logicole.servers.catalog.dao;

import logicole.common.datamodels.catalog.SpecialHandling;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.Dependent;
import java.util.regex.Pattern;

@Dependent
public class SpecialHandlingDao extends BaseCatalogDao<SpecialHandling> {
    private static final String COLLECTION_NAME = "SpecialHandling";

    public SpecialHandlingDao() {
        super(SpecialHandling.class, COLLECTION_NAME);
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }
}
