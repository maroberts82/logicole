package logicole.servers.abi.dao.taxonomy;

import com.mongodb.BasicDBObject;
import com.mongodb.client.MongoCursor;
import logicole.common.datamodels.abi.taxonomy.*;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Dependent
public class ABiTaxonomyDao extends BaseAbiDao<UnspscRecord> {

    private static final String SEGMENT_TITLE = "segmentTitle";
    private static final String FAMILY_TITLE = "familyTitle";
    private static final String CLASS = "class";
    private static final String SEGMENT = "segment";
    private static final String CLASS_TITLE = "classTitle";
    private static final String COMMODITY_TITLE = "commodityTitle";
    private static final String DEFINITION = "definition";
    private static final String COMMODITY = "commodity";
    private static final String FAMILY = "family";
    private static final String COUNT = "count";
    private static final String SEGMENT_DEFINITION = "segmentDefinition";

    private static final String DOLLAR_GROUP = "$group";
    private static final String DOLLAR_SEGMENT = "$segment";
    private static final String DOLLAR_CLASS_TITLE = "$classTitle";
    private static final String DOLLAR_CLASS = "$class";
    private static final String DOLLAR_FAMILY = "$family";
    private static final String DOLLAR_FAMILY_TITLE = "$familyTitle";
    private static final String DOLLAR_MATCH = "$match";
    private static final String DOLLAR_SEGMENT_TITLE = "$segmentTitle";

    private static final Integer RESULT_LIMIT = 1000;

    public ABiTaxonomyDao() {
        super(UnspscRecord.class, "unspsc");
    }

    public List<UnspscSegment> getSegments() {
        MongoCursor<Document> rows = aggregate(Arrays.asList(
                        new Document(DOLLAR_GROUP, new Document("_id",
                                new Document(SEGMENT, DOLLAR_SEGMENT)
                                        .append(SEGMENT_TITLE, DOLLAR_SEGMENT_TITLE)
                        )
                                .append(COUNT, new Document("$sum", 1))
                        )
                        )
                )
                .iterator();
        List<UnspscSegment> segmentRecords = new ArrayList<>();
        while (rows.hasNext()) {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String segmentTitle = id.get(SEGMENT_TITLE, String.class);
            UnspscSegment rec = new UnspscSegment();
            rec.segmentId = segment;
            rec.segmentTitle = segmentTitle;
            segmentRecords.add(rec);
        }
        segmentRecords.sort((UnspscSegment o1, UnspscSegment o2) -> {
            int result = 0;
            if ((o1 == null) && (o2 == null)) {
                result = 0;
            } else if (o1 == null) {
                result = -1;
            } else if (o2 == null) {
                result = 1;
            } else if ((o1.segmentId == null) && (o2.segmentId == null)) {
                result = 0;
            } else if (o1.segmentId == null) {
                result = 1;
            } else if (o2.segmentId == null) {
                result = -1;
            } else {
                result = o1.segmentId.compareTo(o2.segmentId);
            }
            return result;
        });
        return segmentRecords;
    }

    public List<UnspscFamily> getFamilies(String segmentId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(SEGMENT, segmentId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(FAMILY, DOLLAR_FAMILY)
                                                .append(FAMILY_TITLE, DOLLAR_FAMILY_TITLE)
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        List<UnspscFamily> familyRecords = new ArrayList<>();
        while (rows.hasNext()) {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String family = id.get(FAMILY, String.class);
            String familyTitle = id.get(FAMILY_TITLE, String.class);
            UnspscFamily rec = new UnspscFamily();
            rec.segmentId = segment;
            rec.familyId = family;
            rec.familyTitle = familyTitle;
            familyRecords.add(rec);
        }
        familyRecords.sort((UnspscFamily o1, UnspscFamily o2) -> {
            int result = 0;
            if ((o1 == null) && (o2 == null)) {
                result = 0;
            } else if (o1 == null) {
                result = 1;
            } else if (o2 == null) {
                result = -1;
            } else if ((o1.familyId == null) && (o2.familyId == null)) {
                result = 0;
            } else if (o1.familyId == null) {
                result = 1;
            } else if (o2.familyId == null) {
                result = -1;
            } else {
                result = o1.familyId.compareTo(o2.familyId);
            }
            return result;
        });
        return familyRecords;
    }

    public List<UnspscClass> getClasses(String familyId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(FAMILY, familyId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(FAMILY, DOLLAR_FAMILY)
                                                .append(CLASS, DOLLAR_CLASS)
                                                .append(CLASS_TITLE, DOLLAR_CLASS_TITLE)
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        List<UnspscClass> classRecords = new ArrayList<>();
        while (rows.hasNext()) {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String family = id.get(FAMILY, String.class);
            String classId = id.get(CLASS, String.class);
            String classTitle = id.get(CLASS_TITLE, String.class);
            UnspscClass rec = new UnspscClass();
            rec.segmentId = segment;
            rec.familyId = family;
            rec.classId = classId;
            rec.classTitle = classTitle;
            classRecords.add(rec);
        }
        classRecords.sort((UnspscClass o1, UnspscClass o2) -> {
            int result = 0;
            if ((o1 == null) && (o2 == null)) {
                result = 0;
            } else if (o1 == null) {
                result = -1;
            } else if (o2 == null) {
                result = 1;
            } else if ((o1.classId == null) && (o2.classId == null)) {
                result = 0;
            } else if (o1.classId == null) {
                result = 1;
            } else if (o2.classId == null) {
                result = -1;
            } else {
                result = o1.classId.compareTo(o2.classId);
            }
            return result;
        });
        return classRecords;
    }

    public List<UnspscCommodity> getCommodities(String classId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(CLASS, classId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(FAMILY, DOLLAR_FAMILY)
                                                .append(CLASS, DOLLAR_CLASS)
                                                .append(COMMODITY, "$commodity")
                                                .append(COMMODITY_TITLE, "$commodityTitle")
                                                .append(DEFINITION, "$definition")
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        List<UnspscCommodity> commodityRecords = new ArrayList<>();
        while (rows.hasNext()) {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String family = id.get(FAMILY, String.class);
            String classIdVal = id.get(CLASS, String.class);
            String commodity = id.get(COMMODITY, String.class);
            String commodityTitle = id.get(COMMODITY_TITLE, String.class);
            String definition = id.get(DEFINITION, String.class);
            UnspscCommodity rec = new UnspscCommodity();
            rec.segmentId = segment;
            rec.familyId = family;
            rec.classId = classIdVal;
            rec.commodityId = commodity;
            rec.commodityTitle = commodityTitle;
            rec.definition = definition;
            commodityRecords.add(rec);
        }
        commodityRecords.sort((UnspscCommodity o1, UnspscCommodity o2) -> {
            int result = 0;
            if ((o1 == null) && (o2 == null)) {
                result = 0;
            } else if (o1 == null) {
                result = -1;
            } else if (o2 == null) {
                result = 1;
            } else if ((o1.commodityId == null) && (o2.commodityId == null)) {
                result = 0;
            } else if (o1.commodityId == null) {
                result = 1;
            } else if (o2.commodityId == null) {
                result = -1;
            } else {
                result = o1.commodityId.compareTo(o2.commodityId);
            }
            return result;

        });
        return commodityRecords;
    }

    public UnspscSegmentHierarchy getSegmentHierarchy(String segmentId) {
        UnspscSegmentHierarchy segmentHierarchy = new UnspscSegmentHierarchy();
        UnspscRecord segment = getSegment(segmentId);
        segmentHierarchy.segmentId = segment.segmentId;
        segmentHierarchy.segmentTitle = segment.segmentTitle;

        for (UnspscFamily family : getFamilies(segmentHierarchy.segmentId)) {
            UnspscFamilyHierarchy familyHierarchy = new UnspscFamilyHierarchy();
            familyHierarchy.familyId = family.familyId;
            familyHierarchy.familyTitle = family.familyTitle;
            for (UnspscClass classRec : getClasses(familyHierarchy.familyId)) {
                UnspscClassHierarchy classHierarchy = new UnspscClassHierarchy();
                classHierarchy.classId = classRec.classId;
                classHierarchy.classTitle = classRec.classTitle;
                List<UnspscCommodity> commodities = getCommodities(classHierarchy.classId);
                classHierarchy.commodities.addAll(commodities);
                familyHierarchy.classes.add(classHierarchy);
            }
            segmentHierarchy.families.add(familyHierarchy);
        }
        return segmentHierarchy;
    }

    public UnspscLevelDetails getTaxonomyLevelDetails(String level, String levelId) {
        UnspscLevelDetails details = new UnspscLevelDetails();
        details.level = level;
        details.levelId = levelId;

        switch (StringUtil.safeToLowercase(level)) {
            case SEGMENT:
                UnspscRecord segment = getSegment(levelId);
                if (segment == null) {
                    details = null;
                } else {
                    details.segmentTitle = getStringOrDefault(segment.segmentTitle, "");
                }
                break;
            case FAMILY:
                UnspscRecord family = getFamily(levelId);
                if (family == null) {
                    details = null;
                } else {
                    details.segmentTitle = getStringOrDefault(family.segmentTitle, "");
                    details.familyTitle = getStringOrDefault(family.familyTitle, "");
                }
                break;
            case CLASS:
                UnspscRecord classRec = getClass(levelId);
                if (classRec == null) {
                    details = null;
                } else {
                    details.segmentTitle = getStringOrDefault(classRec.segmentTitle, "");
                    details.familyTitle = getStringOrDefault(classRec.familyTitle, "");
                    details.classTitle = getStringOrDefault(classRec.classTitle, "");
                }
                break;
            case COMMODITY:
                UnspscRecord commodity = getCommodity(levelId);
                if (commodity == null) {
                    details = null;
                } else {
                    details.segmentTitle = getStringOrDefault(commodity.segmentTitle, "");
                    details.familyTitle = getStringOrDefault(commodity.familyTitle, "");
                    details.classTitle = getStringOrDefault(commodity.classTitle, "");
                    details.commodityTitle = getStringOrDefault(commodity.commodityTitle, "");
                }
                break;
            default:
                break;
        }
        return details;
    }

    public UnspscLevelDetails getTaxonomyLevelDetailsByUnspscCode(Integer unspscCode) {
        String levelId = unspscCode.toString();
        String level = "";
        if (levelId.endsWith("000000")) {
            level = SEGMENT;
        } else if (levelId.endsWith("0000")) {
            level = FAMILY;
        } else if (levelId.endsWith("00")) {
            level = CLASS;
        } else {
            level = COMMODITY;
        }
        return getTaxonomyLevelDetails(level, levelId);
    }

    private UnspscRecord getSegment(String segmentId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(SEGMENT, segmentId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(SEGMENT_TITLE, DOLLAR_SEGMENT_TITLE)
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        UnspscRecord segmentRecord;
        if (rows == null || ! rows.hasNext()){
            segmentRecord = null;
        } else {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String segmentTitle = id.get(SEGMENT_TITLE, String.class);
            segmentRecord = new UnspscRecord();
            segmentRecord.segmentId = segment;
            segmentRecord.segmentTitle = segmentTitle;
        }
        return segmentRecord;
    }

    private UnspscRecord getFamily(String familyId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(FAMILY, familyId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(SEGMENT_TITLE, DOLLAR_SEGMENT_TITLE)
                                                .append(FAMILY, DOLLAR_FAMILY)
                                                .append(FAMILY_TITLE, DOLLAR_FAMILY_TITLE)
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        UnspscRecord familyRecord;
        if (rows == null || ! rows.hasNext()){
            familyRecord = null;
        } else {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String segmentTitle = id.get(SEGMENT_TITLE, String.class);
            String family = id.get(FAMILY, String.class);
            String familyTitle = id.get(FAMILY_TITLE, String.class);
            familyRecord = new UnspscRecord();
            familyRecord.segmentId = segment;
            familyRecord.segmentTitle = segmentTitle;
            familyRecord.familyId = family;
            familyRecord.familyTitle = familyTitle;
        }
        return familyRecord;
    }

    private UnspscRecord getClass(String classId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(CLASS, classId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(SEGMENT_TITLE, DOLLAR_SEGMENT_TITLE)
                                                .append(FAMILY, DOLLAR_FAMILY)
                                                .append(FAMILY_TITLE, DOLLAR_FAMILY_TITLE)
                                                .append(CLASS, DOLLAR_CLASS)
                                                .append(CLASS_TITLE, DOLLAR_CLASS_TITLE)
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        UnspscRecord classRecord;
        if (rows == null || ! rows.hasNext()){
            classRecord = null;
        } else {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String segmentTitle = id.get(SEGMENT_TITLE, String.class);
            String family = id.get(FAMILY, String.class);
            String familyTitle = id.get(FAMILY_TITLE, String.class);
            String classIdVal = id.get(CLASS, String.class);
            String classTitle = id.get(CLASS_TITLE, String.class);
            classRecord = new UnspscRecord();
            classRecord.segmentId = segment;
            classRecord.segmentTitle = segmentTitle;
            classRecord.familyId = family;
            classRecord.familyTitle = familyTitle;
            classRecord.classId = classIdVal;
            classRecord.classTitle = classTitle;
        }
        return classRecord;
    }

    private UnspscRecord getCommodity(String commodityId) {
        MongoCursor<Document> rows = aggregate(
                        Arrays.asList(
                                new Document(DOLLAR_MATCH, new Document(COMMODITY, commodityId)),
                                new Document(DOLLAR_GROUP, new Document("_id",
                                        new Document(SEGMENT, DOLLAR_SEGMENT)
                                                .append(SEGMENT_TITLE, DOLLAR_SEGMENT_TITLE)
                                                .append(FAMILY, DOLLAR_FAMILY)
                                                .append(FAMILY_TITLE, DOLLAR_FAMILY_TITLE)
                                                .append(CLASS, DOLLAR_CLASS)
                                                .append(CLASS_TITLE, DOLLAR_CLASS_TITLE)
                                                .append(COMMODITY, "$commodity")
                                                .append(COMMODITY_TITLE, "$commodityTitle")
                                                .append(DEFINITION, "$definition")
                                )
                                        .append(COUNT, new Document("$sum", 1))
                                )
                        )
                )
                .iterator();
        UnspscRecord commodityRecord;
        if (rows == null || ! rows.hasNext()){
            commodityRecord = null;
        } else {
            Document row = rows.next();
            Document id = row.get("_id", Document.class);
            String segment = id.get(SEGMENT, String.class);
            String segmentTitle = id.get(SEGMENT_TITLE, String.class);
            String family = id.get(FAMILY, String.class);
            String familyTitle = id.get(FAMILY_TITLE, String.class);
            String classIdVal = id.get(CLASS, String.class);
            String classTitle = id.get(CLASS_TITLE, String.class);
            String commodity = id.get(COMMODITY, String.class);
            String commodityTitle = id.get(COMMODITY_TITLE, String.class);
            String definition = id.get(DEFINITION, String.class);

            commodityRecord = new UnspscRecord();
            commodityRecord.segmentId = segment;
            commodityRecord.segmentTitle = segmentTitle;
            commodityRecord.familyId = family;
            commodityRecord.familyTitle = familyTitle;
            commodityRecord.classId = classIdVal;
            commodityRecord.classTitle = classTitle;
            commodityRecord.commodityId = commodity;
            commodityRecord.commodityTitle = commodityTitle;
            commodityRecord.definition = definition;
        }
        return commodityRecord;
    }

    public UnspscRecord getCommodityRecord(String commodityId) {
        Query<UnspscRecord> query = getQuery();
        query.criteria("commodity").equal(commodityId);
        return query.get();
    }

    private String getStringOrDefault(Object obj, String defaultValue) {
        String returnValue = defaultValue;
        if (obj != null) {
            returnValue = obj.toString();
        }
        return returnValue;
    }

    public List<UnspscRecord> getUnspscRecordQuery() {
        Query<UnspscRecord> query = this.getQuery();
        return query.asList();
    }

    public List<UnspscRecord> search(String code, String title) {
        List<UnspscRecord> results = null;

        if (StringUtil.isBlankOrNull(code)) {
            code = null;
        } else {
            code = code.trim();
        }
        if (StringUtil.isBlankOrNull(title)) {
            title = null;
        } else {
            title = title.trim();
        }

        if ((code != null) || (title != null)) {
            Query<UnspscRecord> query = this.getQuery();
            if (!StringUtil.isEmptyOrNull(code)) {
                addCodeQueryPart(query, code);
            }
            if (!StringUtil.isEmptyOrNull(title)) {
                addTitleQueryPart(query, title);
            }
            query.order(SEGMENT);
            query.order(FAMILY);
            query.order(CLASS);
            query.order(COMMODITY);
            query.limit(RESULT_LIMIT);
            results = query.asList();

            results = getDistinctRecords(results);
            if (!StringUtil.isEmptyOrNull(code)) {
                results = addAncestorRecords(results, code);
                results = sortUnspscRecordList(results);
            }
        }
        return results;
    }

    public List<UnspscRecord> getSegmentRecords() {
        Query<UnspscRecord> query = this.getQuery();
        List<String> segmentIds = query.distinct(SEGMENT, new BasicDBObject());

        query = this.getQuery();
        query.criteria(SEGMENT).in(segmentIds);
        query.project(SEGMENT, true);
        query.project(SEGMENT_TITLE, true);
        query.project(SEGMENT_DEFINITION, true);
        query.order(SEGMENT);

        List<UnspscRecord> records = query.asList();

        return getDistinctRecordsBySegmentId(records, segmentIds);
    }


    public List<UnspscRecord> getFamilyRecords(String segmentId) {
        Query<UnspscRecord> query = this.getQuery();
        query.criteria(SEGMENT).equal(segmentId);
        List<UnspscRecord> familyRecords = query.asList();

        List<String> familyIds = new ArrayList<>();
        for (UnspscRecord familyRecord : familyRecords) {
            String familyId = familyRecord.familyId;
            if (null != familyId && !familyIds.contains(familyId)) {
                familyIds.add(familyId);
            }
        }

        query = this.getQuery();
        query.criteria(FAMILY).in(familyIds);
        query.project(SEGMENT, true);
        query.project(SEGMENT_TITLE, true);
        query.project(SEGMENT_DEFINITION, true);
        query.project(FAMILY, true);
        query.project(FAMILY_TITLE, true);
        query.order(FAMILY);
        List<UnspscRecord> records = query.asList();
        return getDistinctRecordsByFamilyId(records, familyIds);
    }

    public List<UnspscRecord> getClassRecords(String familyId) {
        Query<UnspscRecord> query = this.getQuery();
        query.criteria(FAMILY).equal(familyId);
        List<UnspscRecord> classRecords = query.asList();

        List<String> classIds = new ArrayList<>();
        for (UnspscRecord classRecord : classRecords) {
            String classId = classRecord.classId;
            if (null != classId && !classIds.contains(classId)) {
                classIds.add(classId);
            }
        }

        query = this.getQuery();
        query.criteria(CLASS).in(classIds);
        query.project(SEGMENT, true);
        query.project(SEGMENT_TITLE, true);
        query.project(SEGMENT_DEFINITION, true);
        query.project(FAMILY, true);
        query.project(FAMILY_TITLE, true);
        query.project(CLASS, true);
        query.project(CLASS_TITLE, true);
        query.order(CLASS);

        List<UnspscRecord> records = query.asList();
        return getDistinctRecordsByClassId(records, classIds);
    }

    public List<UnspscRecord> getCommodityRecords(String classId) {
        Query<UnspscRecord> query = this.getQuery();
        query.criteria(CLASS).equal(classId);
        query.order(COMMODITY);
        List<UnspscRecord> records = query.asList();
        return getDistinctRecords(records);
    }

    protected List<UnspscRecord> getDistinctRecordsByClassId(List<UnspscRecord> records, List<String> ids) {
        List<UnspscRecord> distinctRecords = new ArrayList<>();
        for (UnspscRecord record : records
        ) {
            if (ids.contains(record.classId)) {
                distinctRecords.add(record);
                ids.remove(record.classId);
            }
        }
        return distinctRecords;
    }

    protected List<UnspscRecord> getDistinctRecordsByFamilyId(List<UnspscRecord> records, List<String> ids) {
        List<UnspscRecord> distinctRecords = new ArrayList<>();
        for (UnspscRecord record : records
        ) {
            if (ids.contains(record.familyId)) {
                distinctRecords.add(record);
                ids.remove(record.familyId);
            }
        }
        return distinctRecords;
    }

    protected List<UnspscRecord> getDistinctRecordsBySegmentId(List<UnspscRecord> records, List<String> ids) {
        List<UnspscRecord> distinctRecords = new ArrayList<>();
        for (UnspscRecord record : records
        ) {
            if (ids.contains(record.segmentId)) {
                distinctRecords.add(record);
                ids.remove(record.segmentId);
            }
        }
        return distinctRecords;
    }

    protected List<UnspscRecord> getDistinctRecords(List<UnspscRecord> unspscRecordDOList) {
        List<UnspscRecord> distinctList = new ArrayList<>();

        String currentRec = null;
        for (UnspscRecord record : unspscRecordDOList) {
            String thisRec = record.toString();
            if (!thisRec.equals(currentRec)) {
                currentRec = thisRec;
                distinctList.add(record);
            }
        }
        return distinctList;
    }

    protected void addCodeQueryPart(Query<UnspscRecord> query, String code) {
        if (!StringUtil.isBlankOrNull(code)) {
            String trimmedCode = removeTrailingZeroPairs(code);
            int codeLength = trimmedCode.length();
            List<Constraint> constraints = new ArrayList<>();
            if (codeLength > 6) {
                constraints.add(query.criteria(COMMODITY).startsWithIgnoreCase(trimmedCode));
            } else if (codeLength > 4) {
                constraints.add(query.criteria(CLASS).startsWithIgnoreCase(trimmedCode));
            } else if (codeLength > 2) {
                constraints.add(query.criteria(FAMILY).startsWithIgnoreCase(trimmedCode));
            } else if (codeLength > 0) {
                constraints.add(query.criteria(SEGMENT).startsWithIgnoreCase(trimmedCode));
            } else {
                constraints.add(query.criteria(SEGMENT).startsWithIgnoreCase(code));
            }
            query.or(constraints.toArray(new Constraint[constraints.size()]));
        }
    }

    protected void addTitleQueryPart(Query<UnspscRecord> query, String title) {
        query.or(
                query.criteria(COMMODITY_TITLE).regexMatchIgnoreCase(title),
                query.criteria(DEFINITION).regexMatchIgnoreCase(title)
        );
    }

    protected List<UnspscRecord> addAncestorRecords(List<UnspscRecord> unspscRecordList, String code) {
        if (!StringUtil.isEmptyOrNull(code)) {
            String trimmedCode = removeTrailingZeroPairs(code);
            int trimmedCodeLength = trimmedCode.length();
            List<String> segmentsAdded = new ArrayList<>();
            List<String> familiesAdded = new ArrayList<>();
            List<String> classesAdded = new ArrayList<>();
            List<UnspscRecord> ancestorList = new ArrayList<>();
            for (UnspscRecord record : unspscRecordList) {
                if ((trimmedCodeLength <= 2) && (!segmentsAdded.contains(record.segmentId))) {
                    segmentsAdded.add(record.segmentId);
                    ancestorList.add(createSegmentRecord(record));
                }
                if ((trimmedCodeLength <= 4) && (!familiesAdded.contains(record.familyId))) {
                    familiesAdded.add(record.familyId);
                    ancestorList.add(createFamilyRecord(record));
                }
                if ((trimmedCodeLength <= 6) && (!classesAdded.contains(record.classId))) {
                    classesAdded.add(record.classId);
                    ancestorList.add(createClassRecord(record));
                }
            }
            unspscRecordList.addAll(ancestorList);
        }
        return unspscRecordList;
    }

    private UnspscRecord createSegmentRecord(UnspscRecord record) {
        UnspscRecord segmentRecord = new UnspscRecord();
        segmentRecord.segmentTitle = record.segmentTitle;
        segmentRecord.segmentId = record.segmentId;
        segmentRecord.segmentDefinition = record.segmentDefinition;
        return segmentRecord;
    }

    private UnspscRecord createFamilyRecord(UnspscRecord record) {
        UnspscRecord familyRecord = createSegmentRecord(record);
        familyRecord.familyId = record.familyId;
        familyRecord.familyTitle = record.familyTitle;
        return familyRecord;
    }

    private UnspscRecord createClassRecord(UnspscRecord record) {
        UnspscRecord classRecord = createFamilyRecord(record);
        classRecord.classId = record.classId;
        classRecord.classTitle = record.classTitle;
        return classRecord;
    }

    protected List<UnspscRecord> sortUnspscRecordList(List<UnspscRecord> results) {
        results.sort((left, right) -> {
            String leftId = getLowestLevelId(left);
            String rightId = getLowestLevelId(right);
            if ((Objects.isNull(leftId)) && (Objects.isNull(rightId))) {
                return 0;
            } else if (Objects.isNull(leftId)) {
                return 1;
            } else {
                return leftId.compareTo(rightId);
            }
        });
        return results;
    }

    protected String getLowestLevelId(UnspscRecord record) {
        String id = record.commodityId;
        if (Objects.isNull(id)) {
            id = record.classId;
        }
        if (Objects.isNull(id)) {
            id = record.familyId;
        }
        if (Objects.isNull(id)) {
            id = record.segmentId;
        }
        return id;
    }

    protected String removeTrailingZeroPairs(String code) {
        String trimmedCode = code;
        if (!StringUtil.isEmptyOrNull(trimmedCode)) {
            while (trimmedCode.endsWith("00")) {
                trimmedCode = trimmedCode.substring(0, trimmedCode.length() - 2);
            }
        }
        return trimmedCode;
    }
}
