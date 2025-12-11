package logicole.servers.abi;

import logicole.apis.abi.IAbiTaxonomyMicroserviceApi;
import logicole.common.datamodels.abi.taxonomy.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.taxonomy.ABiTaxonomyManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AbiTaxonomyMicroservice extends Microservice implements IAbiTaxonomyMicroserviceApi {
    @Inject
    private ABiTaxonomyManager abiTaxonomyManager;

    public AbiTaxonomyMicroservice() {
        super("ABi Taxonomy");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiTaxonomyManager;
    }

    public List<UnspscSegment> getSegments() {
        return abiTaxonomyManager.getSegments();
    }

    public List<UnspscFamily> getFamilies(@QueryParam("segmentId") String segmentId) {
        return abiTaxonomyManager.getFamilies(segmentId);
    }

    public List<UnspscClass> getClasses(@QueryParam("familyId") String familyId) {
        return abiTaxonomyManager.getClasses(familyId);
    }

    public List<UnspscCommodity> getCommodities(@QueryParam("classId") String classId) {
        return this.abiTaxonomyManager.getCommodities(classId);
    }

    public UnspscSegmentHierarchy getSegmentHierarchy(@QueryParam("segmentId") String segmentId) {
        return this.abiTaxonomyManager.getSegmentHierarchy(segmentId);
    }

    public UnspscLevelDetails getTaxonomyLevelDetails(@QueryParam("level") String level,
                                                      @QueryParam("levelId") String levelId) {
        return this.abiTaxonomyManager.getTaxonomyLevelDetails(level, levelId);
    }

    public UnspscLevelDetails getTaxonomyLevelDetailsByUnspscCode(@QueryParam("unspscCode") Integer unspscCode) {
        return this.abiTaxonomyManager.getTaxonomyLevelDetailsByUnspscCode(unspscCode);
    }

    public List<UnspscRecord> search(@QueryParam("code") String code, @QueryParam("title") String title) {
        return abiTaxonomyManager.search(code, title);
    }

    public List<UnspscRecord> getSegmentRecords() {
        return abiTaxonomyManager.getSegmentRecords();
    }

    public List<UnspscRecord> getFamilyRecords(@QueryParam("segmentId") String segmentId) {
        return abiTaxonomyManager.getFamilyRecords(segmentId);
    }

    public List<UnspscRecord> getClassRecords(@QueryParam("familyId") String familyId) {
        return abiTaxonomyManager.getClassRecords(familyId);
    }

    public List<UnspscRecord> getCommodityRecords(@QueryParam("classId") String classId) {
        return abiTaxonomyManager.getCommodityRecords(classId);
    }




    public List<String> getDistinctProductNouns() {
        return abiTaxonomyManager.getDistinctProductNouns();
    }

    public List<Integer> getUnspscCodesForProductNoun(@QueryParam("productNoun") String productNoun) {
        return abiTaxonomyManager.getUnspscCodesForProductNoun(productNoun);
    }

    public List<UnspscRecord> getUnspscRecordsByUnspscCodeList(List<Integer> unspscCodeList) {
        return abiTaxonomyManager.getUnspscRecordsByUnspscCodeList(unspscCodeList);
    }
}
