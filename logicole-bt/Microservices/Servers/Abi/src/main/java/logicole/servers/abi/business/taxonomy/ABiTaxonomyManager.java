package logicole.servers.abi.business.taxonomy;

import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.taxonomy.*;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ABiTaxonomyManager extends BaseManager {

    @Inject
    private ABiTaxonomyDao abiTaxonomyDao;

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = abiTaxonomyDao;
    }

    public List<UnspscSegment> getSegments() {
        return this.abiTaxonomyDao.getSegments();
    }

    public List<UnspscFamily> getFamilies(String segmentId) {
        return this.abiTaxonomyDao.getFamilies(segmentId);
    }

    public List<UnspscClass> getClasses(String familyId) {
        return this.abiTaxonomyDao.getClasses(familyId);
    }


    public List<UnspscCommodity> getCommodities(String classId) {
        return this.abiTaxonomyDao.getCommodities(classId);
    }

    public UnspscSegmentHierarchy getSegmentHierarchy(String segmentId) {
        return this.abiTaxonomyDao.getSegmentHierarchy(segmentId);
    }

    public UnspscLevelDetails getTaxonomyLevelDetails(String level, String levelId) {
        return this.abiTaxonomyDao.getTaxonomyLevelDetails(level, levelId);
    }

    public UnspscLevelDetails getTaxonomyLevelDetailsByUnspscCode(Integer unspscCode) {
        return this.abiTaxonomyDao.getTaxonomyLevelDetailsByUnspscCode(unspscCode);
    }

    public List<UnspscRecord> search(String code, String title) {
        return abiTaxonomyDao.search(code, title);
    }

    public List<UnspscRecord> getSegmentRecords() {
        return abiTaxonomyDao.getSegmentRecords();
    }

    public List<UnspscRecord> getFamilyRecords(String segmentId) {
        return abiTaxonomyDao.getFamilyRecords(segmentId);
    }

    public List<UnspscRecord> getClassRecords(String familyId) {
        return abiTaxonomyDao.getClassRecords(familyId);
    }

    public List<UnspscRecord> getCommodityRecords(String classId) {
        return abiTaxonomyDao.getCommodityRecords(classId);
    }


    public List<String> getDistinctProductNouns() {
        return abiCatalogStagingDao.distinct(String.class, "productNoun");
    }

    public List<Integer> getUnspscCodesForProductNoun(String productNoun) {
        List<AbiCatalogStaging> records = getRecordsWithUnspscCodeByProductNoun(productNoun);
        List<Integer> unspscCodes = new ArrayList<>();
        for (AbiCatalogStaging record : records) {
            if (!unspscCodes.contains(record.unspscCode)) {
                unspscCodes.add(record.unspscCode);
            }
        }
        unspscCodes.sort((left, right) -> {
            return Integer.compare(left, right);
        });
        return unspscCodes;
    }

    public List<UnspscRecord> getUnspscRecordsByUnspscCodeList(List<Integer> unspscCodeList) {
        StringBuilder filterStr= new StringBuilder();
        filterStr.append("{ ");
        filterStr.append("  \"commodity\": { $in: [ " + toCommaSeparatedStringList(unspscCodeList) + "] }");
        filterStr.append("}");

        Document filter = Document.parse(filterStr.toString());
        List<UnspscRecord> records = abiTaxonomyDao.find(filter).into(new ArrayList<>());
        return records;
    }

    private String toCommaSeparatedStringList(List<Integer> unspscCodeList) {
        List<String> codeStrList = new ArrayList<>();
        for (Integer unspscCode : unspscCodeList) {
            codeStrList.add("\"" + unspscCode.toString() + "\"");
        }
        return String.join(",", codeStrList);
    }

    private List<AbiCatalogStaging> getRecordsWithUnspscCodeByProductNoun(String productNoun) {
        Document filter = Document.parse(
                "{ " +
                        "  \"productNoun\": \"" + productNoun + "\", " +
                        "  \"unspscCode\": { $exists: true }" +
                        "}");
        List<AbiCatalogStaging> records = abiCatalogStagingDao.find(filter).into(new ArrayList<>());
        return records;
    }
//
//    Document filter = Document.parse("{ organizationIdentifier: \"" + organizationIdentifier + "\", enterpriseItemIdentifier: \"" + enterpriseItemIdentifier + "\"}");
//       return find(filter).limit(LIMIT).into(new ArrayList<>());

}
