package logicole.servers.help.dao;

import logicole.common.datamodels.help.HelpAssetFormat;
import logicole.common.datamodels.help.HelpSearchCriteria;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.help.business.HelpManager;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class HelpAssetFormatDao extends BaseMongoDao<HelpAssetFormat> {

    private static final String DBNAME = "dmlesHelp";
    private static final String COLLECTION_NAME = "HelpAssetFormat";

    private static final String ASSET_ID_FLD = "assetId";
    private static final String RELEASE_FLD = "release";
    private static final String FORMAT_TYPE_FLD = "formatType";

    public HelpAssetFormatDao() {
        super(HelpAssetFormat.class, DBNAME, COLLECTION_NAME);
    }

    public List<HelpAssetFormat> getHelpAssetFormatList(HelpSearchCriteria searchCriteria) {
        Query<HelpAssetFormat> query = getQuery();

        setQueryValue(query, ASSET_ID_FLD, searchCriteria.assetId);
        setQueryValue(query, FORMAT_TYPE_FLD, searchCriteria.formatType);
        setQueryValue(query, RELEASE_FLD, searchCriteria.release);

        if ((searchCriteria.assetIdList != null) && (searchCriteria.assetIdList.size() != 0)) {
            query.field(ASSET_ID_FLD).in(searchCriteria.assetIdList);
        }

        if (!StringUtil.isEmptyOrNull(searchCriteria.releaseLike)) {
            Pattern contains = getPattern(searchCriteria.releaseLike);
            query.criteria(RELEASE_FLD).regexMatchIgnoreCase(contains.pattern());
        }

        if ((searchCriteria.releaseList != null) && (searchCriteria.releaseList.size() != 0)) {
            query.field(RELEASE_FLD).in(searchCriteria.releaseList);
        }

        return query.asList();
    }

    private Pattern getPattern(String patternStr) {
        String trimmedFilterData = patternStr.trim();
        String quotedString = StringUtil.escapeRegExSpecialCharacters(trimmedFilterData);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    private boolean setQueryValue(Query<HelpAssetFormat> query, String fld, String val) {
        if (!StringUtil.isEmptyOrNull(val) && !val.equals(HelpManager.ANY_VALUE)) {
            query.field(fld).equal(val);
            return true;
        }
        return false;
    }

    public List<HelpAssetFormat> getHelpAssetFormats(String assetId, String release, String formatType) {
        Query<HelpAssetFormat> query = getQuery();
        query.field(ASSET_ID_FLD).equal(assetId);
        query.field(RELEASE_FLD).equal(release);
        query.field(FORMAT_TYPE_FLD).equal(formatType);
        return query.asList();
    }

    public HelpAssetFormat deleteHelpAssetFormat(HelpAssetFormat helpAssetFormat) {
        super.delete(helpAssetFormat, true);
        return helpAssetFormat;
    }

    public void forceDeleteAllHelpAssetFormat() {
        boolean temp = this.allowDelete;
        this.allowDelete = true;
        Query<HelpAssetFormat> query = getQuery();
        super.forceDeleteMany(query.getFilter());
        this.allowDelete = temp;
    }
}
