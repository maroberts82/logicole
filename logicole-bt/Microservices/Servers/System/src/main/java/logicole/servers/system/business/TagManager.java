package logicole.servers.system.business;

import logicole.common.datamodels.system.Tag;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.TagDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TagManager extends BaseManager {

    @Inject
    private TagDao tagDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = tagDao;
    }

    public void verifyNewTags(List<Tag> tags) {
        for (Tag tag : tags) {
            Tag tagExists = tagDao.findExisting(tag);
            if (tagExists != null) {
                throw new ApplicationException("Tag " + tagExists.name + " already exists");
            }
        }
    }

    public List<Tag> verifyAndAddTags(List<Tag> tags) {
        List<Tag> newTags = new ArrayList<>();
        verifyNewTags(tags);
        for (Tag tag : tags) {
            newTags.add(addTag(tag));
        }
        return newTags;
    }

    public Tag getTagByName(String name, String businessArea) {
        return tagDao.getTagByName(name, businessArea);
    }

    public List<TagRef> getTagRefsForBusinessArea(String businessArea) {
        return tagDao.getTagRefsForBusinessArea(businessArea);
    }

    public List<TagRef> getTagRefsForBusinessAreaByNodes(String businessArea, List<String> nodeIds) {
        return tagDao.getTagRefsForBusinessAreaByNodes(businessArea, nodeIds);
    }

    public Tag addTag(Tag tag) {
        return tagDao.save(tag);
    }

    public Tag updateTag(Tag tag) {
        return tagDao.update(tag);
    }

    public Tag getTagById(String tagId) {
        return tagDao.findById(tagId);
    }

    public List<Tag> getAllTags(String businessArea) {
        return tagDao.getAllTags(businessArea);
    }

    public List<Tag> getAllTagsByNodes(String businessArea, List<String> nodeIds) {
        return tagDao.getAllTagsByNodes(businessArea, nodeIds);
    }

    public List<Tag> getTagSearchResults(String searchString) {
        return tagDao.getTagSearchResults(searchString);
    }

    public List<Tag> getTagSearchResultsByNodes(String searchString, List<String> nodeIds) {
        return tagDao.getTagSearchResultsByNodes(searchString, nodeIds);
    }

    public void deleteTag(Tag tag) {
        tagDao.delete(tag);
    }
}
