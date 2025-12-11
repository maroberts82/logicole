package logicole.servers.system;

import logicole.apis.system.ITagMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.system.Tag;
import logicole.common.datamodels.system.TagRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.TagManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class TagMicroservice extends Microservice implements ITagMicroserviceApi {

    @Inject
    private TagManager tagManager;

    public TagMicroservice() {
        super("System Tag");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        this.manager = tagManager;
    }

    @Override
    public List<Tag> verifyAndAddTags(List<Tag> tags) {
        return tagManager.verifyAndAddTags(tags);
    }

    @Override
    public Tag getTagByName(String name, String businessArea) {
        return tagManager.getTagByName(name, businessArea);
    }

    @Override
    public List<TagRef> getTagRefsForBusinessArea(String businessArea) {
        return tagManager.getTagRefsForBusinessArea(businessArea);
    }

    @Override
    public List<TagRef> getTagRefsForBusinessAreaByNodes(String businessArea, List<String> nodeIds) {
        return tagManager.getTagRefsForBusinessAreaByNodes(businessArea, nodeIds);
    }

    @Override
    public Tag addTag(Tag tag) {
        return tagManager.addTag(tag);
    }

    @Override
    public Tag updateTag(Tag tag) {
        return tagManager.updateTag(tag);
    }

    @Override
    public Tag getTagById(String tagId) {
        return tagManager.getTagById(tagId);
    }

    @Override
    public List<Tag> getAllTags(@NotNull @QueryParam("businessArea") String businessArea) {
        return tagManager.getAllTags(businessArea);
    }

    @Override
    public List<Tag> getAllTagsByNodes(@NotNull @QueryParam("businessArea") String businessArea, List<String> nodeIds)
    {
        return tagManager.getAllTagsByNodes(businessArea, nodeIds);
    }

    @Override
    public List<Tag> getTagSearchResults(String searchString) {
        return tagManager.getTagSearchResults(searchString);
    }

    @Override
    public List<Tag> getTagSearchResultsByNodes(String searchString, List<String> nodeIds) {
        return tagManager.getTagSearchResultsByNodes(searchString, nodeIds);
    }

    @Override
    public void deleteTag(Tag tag) {
        tagManager.deleteTag(tag);
    }
}
