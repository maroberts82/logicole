package logicole.servers.system.dao;

import logicole.common.datamodels.system.EBusinessArea;
import logicole.common.datamodels.system.Tag;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class TagDao extends BaseSystemDao<Tag> {

    private static final String COLLECTION_NAME = "Tag";
    private static final boolean ALLOW_DELETE = false;
    private static final String BUSINESS_AREA = "businessArea";
    private static final String NAME = "name";
    private static final String MANAGED_BY_NODE_ID = "tagManagedByNodeRef.id";

    public TagDao() {
        super(Tag.class, COLLECTION_NAME, TagRef.class, ALLOW_DELETE);
    }

    public Tag getTagByName(String name, String businessArea) {
        Query<Tag> query = getQuery();
        query.field(NAME).equal(name);
        query.or(
                query.field(BUSINESS_AREA).equal(businessArea),
                query.field(BUSINESS_AREA).equal(EBusinessArea.ANY.name())
        );
        return query.get();
    }

    public List<TagRef> getTagRefsForBusinessArea(String businessArea) {
        Query<Tag> query = getQuery();
        query.or(
            query.field(BUSINESS_AREA).equal(businessArea),
            query.field(BUSINESS_AREA).equal(EBusinessArea.ANY.name())
        );
        query.order(NAME);
        return query.asList();
    }

    public List<TagRef> getTagRefsForBusinessAreaByNodes(String businessArea, List<String> nodeIds) {
        Query<Tag> query = getQuery();
        query.or(
                query.field(BUSINESS_AREA).equal(businessArea),
                query.field(BUSINESS_AREA).equal(EBusinessArea.ANY.name())
        );
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        query.order(NAME);
        return query.asList();
    }

    public List<Tag> getTagSearchResults(String searchString) {
        Query<Tag> query = getQuery();
        if (!StringUtil.isEmptyOrNull(searchString)) {
            query.field(NAME).regexMatchIgnoreCase(searchString);
        }
        return query.asList();
    }

    public List<Tag> getTagSearchResultsByNodes(String searchString, List<String> nodeIds) {
        Query<Tag> query = getQuery();
        if (!StringUtil.isEmptyOrNull(searchString)) {
            query.field(NAME).regexMatchIgnoreCase(searchString);
        }
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        return query.asList();
    }

    public Tag findExisting(Tag tag) {
        Query<Tag> query = getQuery();
        query.field(BUSINESS_AREA).equal(tag.businessArea.name());
        query.field(NAME).regexMatchIgnoreCase(tag.name);
        return query.get();
    }

    public List<Tag> getAllTags(String businessArea) {
        Query<Tag> query = getQuery();
        query.or(
                query.field(BUSINESS_AREA).equal(businessArea),
                query.field(BUSINESS_AREA).equal(EBusinessArea.ANY.name())
        );
        return query.asList();
    }

    public List<Tag> getAllTagsByNodes(String businessArea, List<String> nodeIds) {
        Query<Tag> query = getQuery();
        query.or(
                query.field(BUSINESS_AREA).equal(businessArea),
                query.field(BUSINESS_AREA).equal(EBusinessArea.ANY.name())
        );
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        return query.asList();
    }
}
