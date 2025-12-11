package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.system.Tag;
import logicole.common.datamodels.system.TagRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/tag")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ITagMicroserviceApi extends IMicroserviceApi {
    @POST
    @Path("/verifyAndAddTags")
    List<Tag> verifyAndAddTags(List<Tag> tags);

    @GET
    @Path("/getTagByName")
    Tag getTagByName(@QueryParam("name") String name, @QueryParam("businessArea") String businessArea);

    @GET
    @Path("/getTagRefsForBusinessArea")
    List<TagRef> getTagRefsForBusinessArea(@QueryParam("businessArea") String businessArea);

    @POST
    @Path("/getTagRefsForBusinessAreaByNodes")
    List<TagRef> getTagRefsForBusinessAreaByNodes(@QueryParam("businessArea") String businessArea, List<String> nodeIds);

    @POST
    @Path("/addTag")
    Tag addTag(Tag tag);

    @POST
    @Path("/updateTag")
    Tag updateTag(Tag tag);

    @GET
    @Path("/getTagById")
    Tag getTagById(@QueryParam("tagId") String tagId);

    @GET
    @Path("/getAllTags")
    List<Tag> getAllTags(@NotNull @QueryParam("businessArea") String businessArea);

    @POST
    @Path("/getAllTagsByNodes")
    List<Tag> getAllTagsByNodes(@NotNull @QueryParam("businessArea") String businessArea, List<String> nodeIds);

    @GET
    @Path("/getTagSearchResults")
    List<Tag> getTagSearchResults(@QueryParam("searchString") String searchString);

    @POST
    @Path("/getTagSearchResultsByNodes")
    List<Tag> getTagSearchResultsByNodes(@QueryParam("searchString") String searchString, List<String> nodeIds);

    @POST
    @Path("/deleteTag")
    void deleteTag(Tag tag);
}
