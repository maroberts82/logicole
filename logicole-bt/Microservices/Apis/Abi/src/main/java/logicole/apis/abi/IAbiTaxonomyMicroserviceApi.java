package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.taxonomy.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/taxonomy")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiTaxonomyMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getSegments")
    List<UnspscSegment> getSegments();

    @GET
    @Path("/getFamilies")
    List<UnspscFamily> getFamilies(@QueryParam("segmentId") String segmentId);

    @GET
    @Path("/getClasses")
    List<UnspscClass> getClasses(@QueryParam("familyId") String familyId);

    @GET
    @Path("/getCommodities")
    List<UnspscCommodity> getCommodities(@QueryParam("classId") String classId);

    @GET
    @Path("/getSegmentHierarchy")
    UnspscSegmentHierarchy getSegmentHierarchy(@QueryParam("segmentId") String segmentId);

    @GET
    @Path("/getTaxonomyLevelDetails")
    UnspscLevelDetails getTaxonomyLevelDetails(@QueryParam("level") String level,
                                               @QueryParam("levelId") String levelId);

    @GET
    @Path("/getTaxonomyLevelDetailsByUnspscCode")
    UnspscLevelDetails getTaxonomyLevelDetailsByUnspscCode(@QueryParam("unspscCode") Integer unspscCode);

    @GET
    @Path("/search")
    List<UnspscRecord> search(@QueryParam("code") String code, @QueryParam("title") String title);

    @GET
    @Path("/getSegmentRecords")
    List<UnspscRecord> getSegmentRecords();

    @GET
    @Path("/getFamilyRecords")
    List<UnspscRecord> getFamilyRecords(@QueryParam("segmentId") String segmentId);

    @GET
    @Path("/getClassRecords")
    List<UnspscRecord> getClassRecords(@QueryParam("familyId") String familyId);

    @GET
    @Path("/getCommodityRecords")
    List<UnspscRecord> getCommodityRecords(@QueryParam("classId") String classId);


    @GET
    @Path("/getDistinctProductNouns")
    List<String> getDistinctProductNouns();

    @GET
    @Path("/getUnspscCodesForProductNoun")
    List<Integer> getUnspscCodesForProductNoun(@QueryParam("productNoun") String productNoun);

    @POST
    @Path("/getUnspscRecordsByUnspscCodeList")
    List<UnspscRecord> getUnspscRecordsByUnspscCodeList(List<Integer> unspscCodeList);
}
