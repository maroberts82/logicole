package logicole.servers.help.dao;

import java.util.List;
import java.util.regex.Pattern;
import javax.enterprise.context.Dependent;

import logicole.common.datamodels.help.HelpAsset;
import logicole.common.datamodels.help.HelpSearchCriteria;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.help.business.HelpManager;

@Dependent
public class HelpAssetDao extends BaseMongoDao<HelpAsset> {

    private static final String DBNAME = "dmlesHelp";
    private static final String COLLECTION_NAME = "HelpAsset";

    private static final String ASSET_ID_FLD = "assetId";
    private static final String NAME_FLD = "name";
    private static final String DESCRIPTION_FLD = "description";
    private static final String STATUS_FLD = "status";
    private static final String PRIMARY_TYPE_FLD = "primaryType";
    private static final String RELEASE_FLD = "release";
    private static final String APP_AREA_FLD = "appArea";

    public HelpAssetDao() {
        super(HelpAsset.class, DBNAME, COLLECTION_NAME);
    }

    public List<HelpAsset> getHelpAssetVersions(String assetId) {
        Query<HelpAsset> query = getQuery();
        query.field(ASSET_ID_FLD).equal(assetId);
        return query.asList();
    }

    public List<HelpAsset> getHelpAssetList(HelpSearchCriteria searchCriteria) {
        Query<HelpAsset> query = getQuery();

        setQueryValue(query, ASSET_ID_FLD, searchCriteria.assetId);
        if ((searchCriteria.assetIdList != null) && (searchCriteria.assetIdList.size() != 0)) {
            query.field(ASSET_ID_FLD).in(searchCriteria.assetIdList);
        }

        if (!StringUtil.isEmptyOrNull(searchCriteria.containsTxt)) {
            Pattern contains = getPattern(searchCriteria.containsTxt);
            query.or(
                    query.criteria(NAME_FLD).regexMatchIgnoreCase(contains.pattern()),
                    query.criteria(DESCRIPTION_FLD).regexMatchIgnoreCase(contains.pattern())
            );
        }

        setQueryValue(query, PRIMARY_TYPE_FLD, searchCriteria.formatType);

        if (!setQueryValue(query, STATUS_FLD, searchCriteria.status)) {
            query.field(STATUS_FLD).notEqual("Deleted");
        }

        setQueryValue(query, RELEASE_FLD, searchCriteria.release);
        setQueryValue(query, APP_AREA_FLD, searchCriteria.appArea);

        if (!StringUtil.isEmptyOrNull(searchCriteria.releaseLike)) {
            Pattern contains = getPattern(searchCriteria.releaseLike);
            query.criteria(RELEASE_FLD).regexMatchIgnoreCase(contains.pattern());
        }

        if ((searchCriteria.releaseList != null) && (searchCriteria.releaseList.size() != 0)) {
            query.field(RELEASE_FLD).in(searchCriteria.releaseList);
        }

        if (!StringUtil.isEmptyOrNull(searchCriteria.appAreaLike)) {
            Pattern contains = getPattern(searchCriteria.appAreaLike);
            query.criteria(APP_AREA_FLD).regexMatchIgnoreCase(contains.pattern());
        }

        if ((searchCriteria.appAreaList != null) && (searchCriteria.appAreaList.size() != 0)) {
            query.field(APP_AREA_FLD).in(searchCriteria.appAreaList);
        }

        return query.asList();
    }

    private Pattern getPattern(String patternStr) {
        String trimmedFilterData = patternStr.trim();
        String quotedString = StringUtil.escapeRegExSpecialCharacters(trimmedFilterData);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    private boolean setQueryValue(Query<HelpAsset> query, String fld, String val) {
        if (!StringUtil.isEmptyOrNull(val) && !val.equals(HelpManager.ANY_VALUE)) {
            query.field(fld).equal(val);
            return true;
        }
        return false;
    }

    //TODO Revisit.  Do we really need status here?
    public List<HelpAsset> getHelpAssetsForIds(List<String> idList, int status) {
        Query<HelpAsset> query = getQuery();
        query.field(ASSET_ID_FLD).in(idList);
        if (status == HelpManager.PUB_ONLY) {
            query.field(STATUS_FLD).equal(HelpManager.PUBLISHED);
        } else if (status == HelpManager.PUB_OR_DEV) {
            query.or(
                    query.criteria(STATUS_FLD).equal(HelpManager.PUBLISHED),
                    query.criteria(STATUS_FLD).equal(HelpManager.IN_DEVELOPMENT)
            );
        } // else status == ANY_STATUS
        return query.asList();
    }

    public HelpAsset deleteHelpAsset(HelpAsset helpAsset) {
        super.delete(helpAsset, true);
        return helpAsset;
    }

    public void forceDeleteAllHelpContent() {
        boolean temp = this.allowDelete;
        this.allowDelete = true;
        Query<HelpAsset> query = getQuery();
        super.forceDeleteMany(query.getFilter());
        this.allowDelete = temp;
    }
}
