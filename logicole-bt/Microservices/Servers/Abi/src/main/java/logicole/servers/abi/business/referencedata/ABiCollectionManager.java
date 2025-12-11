package logicole.servers.abi.business.referencedata;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.collection.*;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.CommodityType;
import logicole.common.datamodels.abi.staging.EnterpriseProductIdentifierType;
import logicole.common.datamodels.abi.staging.NetContentTextList;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.AbiStagingMicroservice;
import logicole.servers.abi.business.EnterpriseCatalogLookupDataManager;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.BusinessDao;
import logicole.servers.abi.dao.ProductNounDao;
import logicole.servers.abi.dao.ProductTypeDao;
import logicole.servers.abi.dao.WordSubstitutionDao;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import logicole.servers.abi.dao.staging.*;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import logicole.servers.abi.utils.FieldOrderUtility;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.*;

@ApplicationScoped
public class ABiCollectionManager extends BaseManager {
    @Inject
    private HcpcsImplantDao hcpcsImplantDao;
    @Inject
    private GenericIdUnspscMapDao genericIdUnspscMapDao;
    @Inject
    private CommodityTypeDao commodityTypeDao;
    @Inject
    private FieldOrderUtility fieldOrderUtility;
    @Inject
    private CommodityTypeValidator commodityTypeValidator;
    @Inject
    private GenericIdUnspscMapValidator genericIdUnspscMapValidator;
    @Inject
    private MmcNsnMapDao mmcNsnMapDao;
    @Inject
    private MmcNsnMapValidator mmcNsnMapValidator;
    @Inject
    private EnterpriseProductIdentifierTypeDao enterpriseProductIdentifierTypeDao;
    @Inject
    private EnterpriseProductIdentifierTypeValidator enterpriseProductIdentifierTypeValidator;
    @Inject
    private PackageUnitDao packageUnitDao;
    @Inject
    private BusinessDao businessDao;
    @Inject
    private BusinessValidator businessValidator;
    @Inject
    private ProductNounDao productNounDao;
    @Inject
    private ProductNounValidator productNounValidator;
    @Inject
    private ProductTypeDao productTypeDao;
    @Inject
    private ProductTypeValidator productTypeValidator;
    @Inject
    private AbiNetContentTextListDao abiNetContentTextListDao;
    @Inject
    private AbiNetContentTextListValidator abiNetContentTextListValidator;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private ABiDeltaStagingRecordDao aBiDeltaStagingRecordDao;
    @Inject
    private AbiCatalogStagingValidator abiCatalogStagingValidator;
    @Inject
    private AbiStagingMicroservice abiStagingMicroservice;
    @Inject
    private CriticalItemCategoryDao criticalItemCategoryDao;
    @Inject
    private CriticalItemCategoryValidator criticalItemCategoryValidator;
    @Inject
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;
    @Inject
    private UnspscCriticalItemCategoryMapValidator unspscCriticalItemCategoryMapValidator;
    @Inject
    private WordSubstitutionDao wordSubstitutionDao;
    @Inject
    private WordSubstitutionValidator wordSubstitutionValidator;
    @Inject
    private HcpcsImplantValidator hcpcsImplantValidator;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private PostProcessManager postProcessManager;
    @Inject
    private ABiTaxonomyDao aBiTaxonomyDao;
    @Inject
    private EnterpriseCatalogLookupDataManager enterpriseCatalogLookupDataManager;


    private static Map<String, Class> collectionsLookup;

    private static final String HCPCS_IMPLANT = "hcpcsImplant";
    private static final String GENERIC_ID_UNSPSC_MAP = "genericIdUnspscMap";
    private static final String COMMODITY_TYPE = "commodityType";
    private static final String MMC_NSN_MAP = "mmcNsnMap";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = "enterpriseProductIdentifierType";
    private static final String PACKAGE_UNIT = "packageUnit";
    private static final String ITEM_RESEARCH = "abiCatalogStaging";
    private static final String CRITICAL_ITEM_CATEGORY = "criticalItemCategory";
    private static final String UNSPSC_CRITICAL_ITEM_CATEGORY_MAP = "unspscCriticalItemCategoryMap";
    private static final String WORD_SUBSTITUTION = "wordSubstitution";
    private static final String PRODUCT_NOUN = "productNoun";
    private static final String PRODUCT_TYPE = "productType";
    private static final String BUSINESS_NAME = "businessName";
    private static final String NET_CONTENT_TEXT = "abiNetContentTextList";

    private Map<String, ICollectionValidator> validatorsLookup = null;

    static {
        collectionsLookup = new HashMap<>();
        collectionsLookup.put(HCPCS_IMPLANT, HcpcsImplant.class);
        collectionsLookup.put(GENERIC_ID_UNSPSC_MAP, GenericIdUnspscMap.class);
        collectionsLookup.put(COMMODITY_TYPE, CommodityType.class);
        collectionsLookup.put(MMC_NSN_MAP, MmcNsnMap.class);
        collectionsLookup.put(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE, EnterpriseProductIdentifierType.class);
        collectionsLookup.put(PACKAGE_UNIT, PackageUnit.class);
        collectionsLookup.put(ITEM_RESEARCH, AbiCatalogStaging.class);
        collectionsLookup.put(CRITICAL_ITEM_CATEGORY, CriticalItemCategory.class);
        collectionsLookup.put(UNSPSC_CRITICAL_ITEM_CATEGORY_MAP, UnspscCriticalItemCategoryMap.class);
        collectionsLookup.put(WORD_SUBSTITUTION, WordSubstitution.class);
        collectionsLookup.put(PRODUCT_NOUN, ProductNoun.class);
        collectionsLookup.put(PRODUCT_TYPE, ProductNoun.class);
        collectionsLookup.put(BUSINESS_NAME, Business.class);
        collectionsLookup.put(NET_CONTENT_TEXT, NetContentTextList.class);
    }

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = enterpriseProductIdentifierTypeDao;
    }

    public List<String> getCollectionList() {
        List collection = new ArrayList<>(collectionsLookup.keySet());

        // removes list from abi Manage Data Collections
        collection.remove(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE);
        collection.remove(CRITICAL_ITEM_CATEGORY);
        collection.remove(COMMODITY_TYPE);
        collection.remove(GENERIC_ID_UNSPSC_MAP);
        collection.remove(HCPCS_IMPLANT);
        collection.remove(UNSPSC_CRITICAL_ITEM_CATEGORY_MAP);
        collection.remove(BUSINESS_NAME);
        collection.remove(WORD_SUBSTITUTION);
        collection.remove(PRODUCT_NOUN);
        collection.remove(PRODUCT_TYPE);
        collection.remove(PACKAGE_UNIT);
        collection.remove(NET_CONTENT_TEXT);
        return collection;
    }

    public CollectionInfo getCollectionInfo(String collectionName) {
        validateCollectionName(collectionName);
        Class c = collectionsLookup.get(collectionName);
        return createCollectionInfo(collectionName, c);
    }

    public Long getRecordCountForCollection(String collectionName) {
        validateCollectionName(collectionName);
        Long recordCount;
        switch (collectionName) {
            case HCPCS_IMPLANT:
                recordCount = hcpcsImplantDao.getRecordCount();
                break;
            case GENERIC_ID_UNSPSC_MAP:
                recordCount = genericIdUnspscMapDao.getRecordCount();
                break;
            case COMMODITY_TYPE:
                recordCount = commodityTypeDao.getRecordCount();
                break;
            case MMC_NSN_MAP:
                recordCount = mmcNsnMapDao.getRecordCount();
                break;
            case ENTERPRISE_PRODUCT_IDENTIFIER_TYPE:
                recordCount = enterpriseProductIdentifierTypeDao.getRecordCount();
                break;
            case ITEM_RESEARCH:
                recordCount = abiCatalogStagingDao.getRecordCount();
                break;
            case CRITICAL_ITEM_CATEGORY:
                recordCount = criticalItemCategoryDao.getRecordCount();
                break;
            case UNSPSC_CRITICAL_ITEM_CATEGORY_MAP:
                recordCount = unspscCriticalItemCategoryMapDao.getRecordCount();
                break;
            case WORD_SUBSTITUTION:
                recordCount = wordSubstitutionDao.getRecordCount();
                break;
            case PRODUCT_NOUN:
                recordCount = productNounDao.getRecordCount();
                break;
            case PRODUCT_TYPE:
                recordCount = productTypeDao.getRecordCount();
                break;
            case BUSINESS_NAME:
                recordCount = businessDao.getRecordCount();
                break;
            case PACKAGE_UNIT:
                recordCount = packageUnitDao.getRecordCount();
                break;
            case NET_CONTENT_TEXT:
                recordCount = abiNetContentTextListDao.getRecordCount();
                break;
            default:
                recordCount = -1L;
                break;
        }
        return recordCount;
    }

    public String getCollectionData(String collectionName, String collectionQueryObject) {
        validateCollectionName(collectionName);
        String jsonData;
        switch (collectionName) {
            case HCPCS_IMPLANT:
                List<HcpcsImplant> implantList = hcpcsImplantDao.getData(collectionQueryObject);
                jsonData = convertToJson(implantList);
                break;
            case GENERIC_ID_UNSPSC_MAP:
                List<GenericIdUnspscMap> list = genericIdUnspscMapDao.getData(collectionQueryObject);
                jsonData = convertToJson(list);
                break;
            case COMMODITY_TYPE:
                List<CommodityType> commodityTypeList = commodityTypeDao.getData(collectionQueryObject);
                jsonData = convertToJson(commodityTypeList);
                break;
            case MMC_NSN_MAP:
                List<MmcNsnMap> mmcNsnMapList = mmcNsnMapDao.getData(collectionQueryObject);
                jsonData = convertToJson(mmcNsnMapList);
                break;
            case ENTERPRISE_PRODUCT_IDENTIFIER_TYPE:
                List<EnterpriseProductIdentifierType> entProdIdList = enterpriseProductIdentifierTypeDao.getData(collectionQueryObject);
                jsonData = convertToJson(entProdIdList);
                break;
            case CRITICAL_ITEM_CATEGORY:
                List<CriticalItemCategory> criticalItemCategoryList = criticalItemCategoryDao.getData(collectionQueryObject);
                jsonData = convertToJson(criticalItemCategoryList);
                break;
            case UNSPSC_CRITICAL_ITEM_CATEGORY_MAP:
                List<UnspscCriticalItemCategoryMap> unspscCriticalItemCategoryMapList = unspscCriticalItemCategoryMapDao.getData(collectionQueryObject);
                jsonData = convertToJson(unspscCriticalItemCategoryMapList);
                break;
            case WORD_SUBSTITUTION:
                List<WordSubstitution> wordSubstitutionList = wordSubstitutionDao.getData(collectionQueryObject);
                jsonData = convertToJson(wordSubstitutionList);
                break;
            case PRODUCT_NOUN:
                List<ProductNoun> productNounList = productNounDao.getData(collectionQueryObject);
                jsonData = convertToJson(productNounList);
                break;
            case PRODUCT_TYPE:
                List<ProductType> productTypeList = productTypeDao.getData(collectionQueryObject);
                jsonData = convertToJson(productTypeList);
                break;
            case BUSINESS_NAME:
                List<Business> manufacturerPrefixList = businessDao.getData(collectionQueryObject);
                jsonData = convertToJson(manufacturerPrefixList);
                break;
            case PACKAGE_UNIT:
                List<PackageUnit> packageUnitList = packageUnitDao.getData(collectionQueryObject);
                jsonData = convertToJson(packageUnitList);
                break;
            case NET_CONTENT_TEXT:
                List<NetContentTextList> data = abiNetContentTextListDao.getData(collectionQueryObject);
                jsonData = convertToJson(data);
                break;
            default:
                jsonData = null;
                break;
        }
        return jsonData;
    }

    public byte[] getDownloadCollectionData(String collectionName) {
        validateCollectionName(collectionName);
        List<String> columnNames = getColumnNames(collectionName);
        List<String> jsonList = new ArrayList<>();
        switch (collectionName) {
            case HCPCS_IMPLANT:
                List<HcpcsImplant> implantList = hcpcsImplantDao.getAllData();
                for (HcpcsImplant rec : implantList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case GENERIC_ID_UNSPSC_MAP:
                List<GenericIdUnspscMap> list = genericIdUnspscMapDao.getAllData();
                for (GenericIdUnspscMap rec : list) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case COMMODITY_TYPE:
                List<CommodityType> commodityTypeList = commodityTypeDao.getAllData();
                for (CommodityType rec : commodityTypeList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case MMC_NSN_MAP:
                List<MmcNsnMap> mmcNsnMapList = mmcNsnMapDao.getAllData();
                for (MmcNsnMap rec : mmcNsnMapList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case ENTERPRISE_PRODUCT_IDENTIFIER_TYPE:
                List<EnterpriseProductIdentifierType> entProdIdList = enterpriseProductIdentifierTypeDao.getAllData();
                for (EnterpriseProductIdentifierType rec : entProdIdList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case CRITICAL_ITEM_CATEGORY:
                List<CriticalItemCategory> criticalItemCategoryList = criticalItemCategoryDao.findAll();
                for (CriticalItemCategory rec : criticalItemCategoryList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case UNSPSC_CRITICAL_ITEM_CATEGORY_MAP:
                List<UnspscCriticalItemCategoryMap> unspscCriticalItemCategoryMapList = unspscCriticalItemCategoryMapDao.getAllData();

                for (UnspscCriticalItemCategoryMap rec : unspscCriticalItemCategoryMapList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case WORD_SUBSTITUTION:
                List<WordSubstitution> wordSubstitutionList = wordSubstitutionDao.getAllData();

                for (WordSubstitution rec : wordSubstitutionList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case PRODUCT_NOUN:
                List<ProductNoun> productNounList = productNounDao.getAllData();

                for (ProductNoun rec : productNounList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case PRODUCT_TYPE:
                List<ProductType> productTypeList = productTypeDao.getAllData();

                for (ProductType rec : productTypeList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case BUSINESS_NAME:
                List<Business> manufacturerPrefixList = businessDao.getAllData();

                for (Business rec : manufacturerPrefixList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case PACKAGE_UNIT:
                List<PackageUnit> packageUnitList = packageUnitDao.getAllData();

                for (PackageUnit rec : packageUnitList) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            case NET_CONTENT_TEXT:
                List<NetContentTextList> allData = abiNetContentTextListDao.getAllData();

                for (NetContentTextList rec : allData) {
                    String jsonData = convertToJson(rec);
                    jsonList.add(jsonData);
                }
                break;
            default:
                break;
        }
        StringBuilder sb = new StringBuilder(100);
        writeColumnHeader(sb, columnNames);
        for (String jsonData : jsonList) {
            Document doc = Document.parse(jsonData);
            writeDetailRecord(sb, doc, columnNames);
        }

        String buffer = sb.toString();
        return buffer.getBytes();
    }

    public long deleteCollectionRecord(String collectionName, String recordId) {
        validateCollectionName(collectionName);
        long numRecordsDeleted = 1;
        switch (collectionName) {
            case HCPCS_IMPLANT:
                hcpcsImplantDao.deleteById(recordId);
                break;
            case GENERIC_ID_UNSPSC_MAP:
                genericIdUnspscMapDao.deleteById(recordId);
                break;
            case COMMODITY_TYPE:
                commodityTypeDao.deleteById(recordId);
                break;
            case MMC_NSN_MAP:
                mmcNsnMapDao.deleteById(recordId);
                break;
            case ENTERPRISE_PRODUCT_IDENTIFIER_TYPE:
                EnterpriseProductIdentifierType entProdIdRec = enterpriseProductIdentifierTypeDao.findById(recordId);
                if ((entProdIdRec != null) && (entProdIdRec.allowDelete)) {
                    enterpriseProductIdentifierTypeDao.deleteById(recordId);
                } else {
                    numRecordsDeleted = 0;
                }
                break;
            case CRITICAL_ITEM_CATEGORY:
                if (abiCatalogStagingDao.criticalItemCategoryRefCount(recordId) == 0
                        && aBiDeltaStagingRecordDao.criticalItemCategoryRefCount(recordId) == 0) {
                    criticalItemCategoryDao.deleteById(recordId);
                } else {
                    numRecordsDeleted = 0;
                }

                break;
            case UNSPSC_CRITICAL_ITEM_CATEGORY_MAP:
                unspscCriticalItemCategoryMapDao.deleteById(recordId);
                break;
            case WORD_SUBSTITUTION:
                wordSubstitutionDao.deleteById(recordId);
                break;
            case PRODUCT_NOUN:
                productNounDao.deleteById(recordId);
                break;
            case PRODUCT_TYPE:
                productTypeDao.deleteById(recordId);
                break;
            case BUSINESS_NAME:
                businessDao.deleteById(recordId);
                break;
            case PACKAGE_UNIT:
                packageUnitDao.deleteById(recordId);
                break;
            case NET_CONTENT_TEXT:
                abiNetContentTextListDao.deleteById(recordId);
                break;
            default:
                numRecordsDeleted = 0;

        }
        return numRecordsDeleted;
    }


    public CollectionValidationResult validateBeforeUpsert(String collectionName, String recordToUpdateJson) {
        return validateBeforeUpsert(collectionName, recordToUpdateJson, true);
    }

    public CollectionValidationResult validateBeforeUpsert(String collectionName, String recordToUpdateJson, boolean throwException) {
        validateCollectionName(collectionName);
        initializeValidatorsLookup();
        CollectionValidationResult result = new CollectionValidationResult();

        ICollectionValidator validator = null;
        if (validatorsLookup.containsKey(collectionName)) {
            validator = validatorsLookup.get(collectionName);
        }
        if (validator != null) {
            try {
                switch (collectionName) {
                    case HCPCS_IMPLANT:
                        HcpcsImplant implantRecord = convert(recordToUpdateJson, HcpcsImplant.class);
                        result = validator.validateBeforeUpsert(implantRecord);
                        break;
                    case GENERIC_ID_UNSPSC_MAP:
                        GenericIdUnspscMap record = convert(recordToUpdateJson, GenericIdUnspscMap.class);
                        result = validator.validateBeforeUpsert(record);
                        break;
                    case COMMODITY_TYPE:
                        CommodityType commodityTypeRecord = convert(recordToUpdateJson, CommodityType.class);
                        result = validator.validateBeforeUpsert(commodityTypeRecord);
                        break;
                    case MMC_NSN_MAP:
                        MmcNsnMap mmcNsnMapRecord = convert(recordToUpdateJson, MmcNsnMap.class);
                        result = validator.validateBeforeUpsert(mmcNsnMapRecord);
                        break;
                    case ENTERPRISE_PRODUCT_IDENTIFIER_TYPE:
                        EnterpriseProductIdentifierType entProdIdRecord = convert(recordToUpdateJson, EnterpriseProductIdentifierType.class);
                        result = validator.validateBeforeUpsert(entProdIdRecord);
                        break;
                    case ITEM_RESEARCH:
                        AbiCatalogStaging itemResearch = convert(recordToUpdateJson, AbiCatalogStaging.class);
                        if (StringUtil.isEmptyOrNull(itemResearch.enterpriseProductIdentifier)) {
                            itemResearch.enterpriseProductIdentifier = enterpriseCatalogLookupDataManager.getProvisionalEPI(itemResearch.manufacturer, itemResearch.manufacturerCatalogNumber);
                            itemResearch.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
                        }
                        result = validator.validateBeforeUpsert(itemResearch);
                        break;
                    case CRITICAL_ITEM_CATEGORY:
                        CriticalItemCategory criticalItemCategory = convert(recordToUpdateJson, CriticalItemCategory.class);
                        result = validator.validateBeforeUpsert(criticalItemCategory);
                        break;
                    case UNSPSC_CRITICAL_ITEM_CATEGORY_MAP:
                        UnspscCriticalItemCategoryMap unspscCriticalItemCategoryMap = convert(recordToUpdateJson, UnspscCriticalItemCategoryMap.class);
                        result = validator.validateBeforeUpsert(unspscCriticalItemCategoryMap);
                        break;
                    case WORD_SUBSTITUTION:
                        WordSubstitution wordSubstitution = convert(recordToUpdateJson, WordSubstitution.class);
                        result = validator.validateBeforeUpsert(wordSubstitution);
                        break;
                    case PRODUCT_NOUN:
                        ProductNoun productNoun = convert(recordToUpdateJson, ProductNoun.class);
                        result = validator.validateBeforeUpsert(productNoun);
                        break;
                    case PRODUCT_TYPE:
                        ProductType productType = convert(recordToUpdateJson, ProductType.class);
                        result = validator.validateBeforeUpsert(productType);
                        break;
                    case BUSINESS_NAME:
                        Business manufacturerPrefix = convert(recordToUpdateJson, Business.class);
                        result = validator.validateBeforeUpsert(manufacturerPrefix);
                        break;
                    case PACKAGE_UNIT:
                        PackageUnit packageUnit = convert(recordToUpdateJson, PackageUnit.class);
                        result = validator.validateBeforeUpsert(packageUnit);
                        break;
                    case NET_CONTENT_TEXT:
                        NetContentTextList netContentTextList = convert(recordToUpdateJson, NetContentTextList.class);
                        result = validator.validateBeforeUpsert(netContentTextList);
                        break;
                    default:
                        break;

                }
            } catch (ApplicationException ae) {
                result.validationMessages.add(ae.getMessage());
            }
        }
        if ((!result.validationMessages.isEmpty()) && throwException) {
            String message = String.join("; ", result.validationMessages);
            throw new ValidationException(message);
        }
        return result;
    }


    public long upsertCollectionRecord(String collectionName, String recordToUpdateJson) {
        validateCollectionName(collectionName);

        long numRecordsUpdated = 0;
        CollectionValidationResult validationResult = validateBeforeUpsert(collectionName, recordToUpdateJson);
        if (validationResult.isValid()) {
            try {
                numRecordsUpdated = 1;
                switch (collectionName) {
                    case HCPCS_IMPLANT:
                        HcpcsImplant implantRecord = convert(recordToUpdateJson, HcpcsImplant.class);
                        HcpcsImplant existingHcpcsImplantRecord = new HcpcsImplant();
                        if (implantRecord.getId() != null) {
                            existingHcpcsImplantRecord = hcpcsImplantDao.findById(implantRecord.getId());
                        }
                        if (existingHcpcsImplantRecord == null || existingHcpcsImplantRecord.getId() == null) {
                            hcpcsImplantDao.insert(implantRecord);
                        } else {
                            hcpcsImplantDao.update(implantRecord);
                        }
                        break;
                    case GENERIC_ID_UNSPSC_MAP:
                        GenericIdUnspscMap record = convert(recordToUpdateJson, GenericIdUnspscMap.class);
                        record.unspscRef = aBiTaxonomyDao.getCommodityRecord(record.unspscRef.commodityId).getRef();
                        GenericIdUnspscMap existingGenericIdUnspscMapRecord = new GenericIdUnspscMap();
                        if (record.getId() != null) {
                            existingGenericIdUnspscMapRecord = genericIdUnspscMapDao.findById(record.getId());
                        }
                        if (existingGenericIdUnspscMapRecord == null || existingGenericIdUnspscMapRecord.getId() == null) {
                            genericIdUnspscMapDao.insert(record);
                        } else {
                            genericIdUnspscMapDao.update(record);
                        }
                        break;
                    case COMMODITY_TYPE:
                        CommodityType commodityTypeRecord = convert(recordToUpdateJson, CommodityType.class);
                        if (commodityTypeRecord == null) {
                            throw new ApplicationException("Invalid commodity type record");
                        }

                        CommodityType existingCommodityTypeRecord = commodityTypeDao.findByUnspscCode(commodityTypeRecord.unspscCode);

                        if (existingCommodityTypeRecord == null) {
                            commodityTypeDao.insert(commodityTypeRecord);
                        } else {
                            commodityTypeRecord._id = existingCommodityTypeRecord._id;
                            commodityTypeDao.update(commodityTypeRecord);
                        }
                        break;
                    case MMC_NSN_MAP:
                        MmcNsnMap mmcNsnMapRecord = convert(recordToUpdateJson, MmcNsnMap.class);
                        MmcNsnMap existingMmcNsnMapRecord = new MmcNsnMap();
                        if (mmcNsnMapRecord.getId() != null) {
                            existingMmcNsnMapRecord = mmcNsnMapDao.findById(mmcNsnMapRecord.getId());
                        }
                        if (existingMmcNsnMapRecord == null || existingMmcNsnMapRecord.getId() == null) {
                            mmcNsnMapDao.insert(mmcNsnMapRecord);
                        } else {
                            mmcNsnMapDao.update(mmcNsnMapRecord);
                        }
                        break;
                    case ENTERPRISE_PRODUCT_IDENTIFIER_TYPE:
                        EnterpriseProductIdentifierType entProdIdTypeRecord = convert(recordToUpdateJson, EnterpriseProductIdentifierType.class);
                        if (entProdIdTypeRecord != null) {
                            if (entProdIdTypeRecord.getId() == null) {
                                enterpriseProductIdentifierTypeDao.insert(entProdIdTypeRecord);
                            } else {
                                enterpriseProductIdentifierTypeDao.update(entProdIdTypeRecord);
                            }
                        }
                        break;
                    case ITEM_RESEARCH:
                        AbiCatalogStaging itemResearch = convert(recordToUpdateJson, AbiCatalogStaging.class);

                        //add criticalItemCategory from unspsc code to Mongo Record
                        if (itemResearch != null) {
                            if (itemResearch.unspscCode != null) {
                                UnspscCriticalItemCategoryMap unspscCriticalItemCategoryMap = unspscCriticalItemCategoryMapDao.findByUnspscCode(itemResearch.unspscCode);
                                if (unspscCriticalItemCategoryMap != null && unspscCriticalItemCategoryMap.criticalItemCategoryRef != null) {
                                    itemResearch.criticalItemCategoryRef = unspscCriticalItemCategoryMap.criticalItemCategoryRef;
                                }
                            }
                            if (StringUtil.isEmptyOrNull(itemResearch.enterpriseProductIdentifier)) {
                                itemResearch.enterpriseProductIdentifier = enterpriseCatalogLookupDataManager.getProvisionalEPI(itemResearch.manufacturer, itemResearch.manufacturerCatalogNumber);
                                itemResearch.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
                            }
                        }


                        if (itemResearch == null || itemResearch.getId() == null) {
                            abiCatalogStagingDao.insert(itemResearch);
                        } else {
                            abiCatalogStagingDao.update(itemResearch);
                        }

                        // do post insert calculations and updates // nevermind it's in AbiStagingService

                        break;
                    case CRITICAL_ITEM_CATEGORY:
                        CriticalItemCategory criticalItemCategoryRecord = convert(recordToUpdateJson, CriticalItemCategory.class);
                        if (criticalItemCategoryRecord != null) {
                            if (criticalItemCategoryRecord.getId() == null) {
                                criticalItemCategoryDao.insert(criticalItemCategoryRecord);
                            } else {
                                criticalItemCategoryDao.update(criticalItemCategoryRecord);
                                abiStagingManager.updateCriticalItemCategoryRef(criticalItemCategoryRecord.getRef());
                            }
                        }

                        break;
                    case UNSPSC_CRITICAL_ITEM_CATEGORY_MAP:
                        UnspscCriticalItemCategoryMap unspscCriticalItemCategoryMapRecord = convert(recordToUpdateJson, UnspscCriticalItemCategoryMap.class);

                        UnspscCriticalItemCategoryMap existingUnspscCriticalItemCategoryMapRecord = null;
                        if ((unspscCriticalItemCategoryMapRecord != null) && (Objects.nonNull(unspscCriticalItemCategoryMapRecord.getId()))) {
                            existingUnspscCriticalItemCategoryMapRecord = unspscCriticalItemCategoryMapDao.findById(unspscCriticalItemCategoryMapRecord.getId());
                        }

                        if (existingUnspscCriticalItemCategoryMapRecord == null || existingUnspscCriticalItemCategoryMapRecord.getId() == null) {
                            unspscCriticalItemCategoryMapDao.insert(unspscCriticalItemCategoryMapRecord);
                        } else {
                            unspscCriticalItemCategoryMapRecord.setId(existingUnspscCriticalItemCategoryMapRecord.getId());
                            unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef = (CriticalItemCategoryRef) criticalItemCategoryDao.findById(unspscCriticalItemCategoryMapRecord.criticalItemCategoryRef.id).getRef();
                            unspscCriticalItemCategoryMapDao.update(unspscCriticalItemCategoryMapRecord);
                        }
                        break;
                    case WORD_SUBSTITUTION:
                        WordSubstitution wordSubstitutionRecord = convert(recordToUpdateJson, WordSubstitution.class);
                        if (wordSubstitutionRecord != null) {
                            wordSubstitutionRecord.searchWord = StringUtil.safeToUppercase(wordSubstitutionRecord.searchWord);
                            if (wordSubstitutionRecord.getId() == null) {
                                wordSubstitutionDao.insert(wordSubstitutionRecord);
                            } else {
                                wordSubstitutionDao.update(wordSubstitutionRecord);
                            }
                        }

                        break;
                    case PRODUCT_NOUN:
                        ProductNoun productNounRecord = convert(recordToUpdateJson, ProductNoun.class);
                        if (productNounRecord != null) {
                            productNounRecord.productNoun = postProcessManager.applyFormatting(productNounRecord.productNoun);
                            if (productNounRecord.getId() == null) {
                                productNounDao.insert(productNounRecord);
                            } else {
                                productNounDao.update(productNounRecord);
                            }
                        }
                        break;
                    case PRODUCT_TYPE:
                        ProductType productTypeRecord = convert(recordToUpdateJson, ProductType.class);
                        if (productTypeRecord != null) {
                            productTypeRecord.productType = postProcessManager.applyFormatting(productTypeRecord.productType);
                            if (productTypeRecord.getId() == null) {
                                productTypeDao.insert(productTypeRecord);
                            } else {
                                productTypeDao.update(productTypeRecord);
                            }
                        }
                        break;
                    case BUSINESS_NAME:
                        Business manufacturerPrefixRecord = convert(recordToUpdateJson, Business.class);
                        if (manufacturerPrefixRecord != null) {
                            manufacturerPrefixRecord.businessName = manufacturerPrefixRecord.businessName.trim();
                            manufacturerPrefixRecord.prefix = manufacturerPrefixRecord.prefix.trim().toUpperCase();

                            if (manufacturerPrefixRecord.getId() == null) {
                                businessDao.insert(manufacturerPrefixRecord);
                            } else {
                                businessDao.update(manufacturerPrefixRecord);
                            }
                        }
                        break;
                    case PACKAGE_UNIT:
                        PackageUnit packageUnitRecord = convert(recordToUpdateJson, PackageUnit.class);
                        if (packageUnitRecord != null) {
                            if (packageUnitRecord.getId() == null) {
                                packageUnitDao.insert(packageUnitRecord);
                            } else {
                                packageUnitDao.update(packageUnitRecord);
                            }
                        }
                        break;
                    case NET_CONTENT_TEXT:
                        NetContentTextList netContentTextList = convert(recordToUpdateJson, NetContentTextList.class);
                        if (netContentTextList != null) {
                            netContentTextList.name = netContentTextList.name.trim();
                            if (netContentTextList.getId() == null) {
                                abiNetContentTextListDao.insert(netContentTextList);
                            } else {
                                abiNetContentTextListDao.update(netContentTextList);
                            }
                        }
                        break;
                    default:
                        numRecordsUpdated = 0;
                }
            } catch (ApplicationException ae) {
                numRecordsUpdated = 0;
            }
        } else {
            for (String message : validationResult.validationMessages) {
                if (message.contains("already")) {
                    numRecordsUpdated = -1;
                    break;
                }
            }
        }
        return numRecordsUpdated;
    }

    public Integer updateSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        return abiCatalogStagingDao.updateSiteCountForEnterpriseProductIdentifier(enterpriseProductIdentifier, siteCount);
    }

    private void validateCollectionName(String collectionName) {
        if (!collectionsLookup.keySet().contains(collectionName)) {
            throw new FatalProcessingException("CollectionName '" + collectionName + "' is not a valid collection name.");
        }
    }

    private List<String> getColumnNames(String collectionName) {
        List<String> columnNames = new ArrayList<>();
        Class c = collectionsLookup.get(collectionName);
        CollectionInfo info = createCollectionInfo(collectionName, c);
        for (ColumnType ct : info.columns) {
            columnNames.add(ct.columnName);
        }
        return columnNames;
    }

    private CollectionInfo createCollectionInfo(String collectionName, Class c) {
        CollectionInfo collectionInfo = new CollectionInfo();
        List<Field> fieldList = UpdateManager.getInstance().getAllModelFields(c);
        fieldList = fieldOrderUtility.removeFields(fieldList);
        fieldList = fieldOrderUtility.sortFields(fieldList);
        collectionInfo.collectionName = collectionName;
        buildCollectionColumnList(collectionInfo, fieldList);
        return collectionInfo;
    }

    private void buildCollectionColumnList(CollectionInfo collectionInfo, List<Field> fieldList) {
        for (Field field : fieldList) {
            Class c = field.getType();
            String fieldName = field.getName();
            if (c == String.class) {
                collectionInfo.columns.add(new StringColumn(fieldName));
            } else if ((c == int.class) || (c == long.class) || (c == double.class) ||
                    (c == Integer.class) || (c == Long.class) || (c == Double.class)) {
                collectionInfo.columns.add(new NumberColumn(fieldName));
            } else if (c.getSimpleName().equalsIgnoreCase("ObjectId")) {
                collectionInfo.columns.add(new ObjectIdColumn(fieldName));
            } else {
                collectionInfo.columns.add(new StringColumn(fieldName));
            }
        }
    }

    private void writeColumnHeader(StringBuilder sb, List<String> columnNames) {
        if (sb == null) {
            throw new IllegalArgumentException("The provided StringBuilder cannot be null");
        }

        for (String columnName : columnNames) {
            sb.append(columnName);
            sb.append("\t");
        }
        if (sb.length() > 0) {
            sb.deleteCharAt(sb.length() - 1);
        }
        sb.append("\r\n");
    }

    private void writeDetailRecord(StringBuilder sb, Document doc, List<String> columnNames) {
        for (String columnName : columnNames) {
            Object o = doc.get(columnName);
            if (o != null) {
                sb.append(o.toString());
            }
            sb.append("\t");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append("\r\n");
    }

    private String convertToJson(Object o) {
        String json = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        StringWriter sw = new StringWriter();
        try {
            mapper.writeValue(sw, o);
        } catch (IOException e) {
            this.logger.error("ABiCollectionManager.convertToJson error: " + e.getMessage());
        }
        json = sw.toString();
        return json;
    }

    public <T> T convert(String jsonData, Class<T> clazz) throws ApplicationException {
        T returnValue = null;

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            returnValue = mapper.readValue(jsonData, clazz);
        } catch (InvalidFormatException ife) {
            throw new ApplicationException("Could not convert value '" + ife.getValue() + "' to type '" +
                    ife.getTargetType().toString().replace("class java.lang.", "") +
                    ".");
        } catch (IOException e) {
            logger.error("Error converting JSON Data: " + e.getMessage());
        }
        return returnValue;
    }

    private void initializeValidatorsLookup() {
        validatorsLookup = new HashMap<>();
        validatorsLookup.put(COMMODITY_TYPE, commodityTypeValidator);
        validatorsLookup.put(GENERIC_ID_UNSPSC_MAP, genericIdUnspscMapValidator);
        validatorsLookup.put(MMC_NSN_MAP, mmcNsnMapValidator);
        validatorsLookup.put(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE, enterpriseProductIdentifierTypeValidator);
        validatorsLookup.put(ITEM_RESEARCH, abiCatalogStagingValidator);
        validatorsLookup.put(CRITICAL_ITEM_CATEGORY, criticalItemCategoryValidator);
        validatorsLookup.put(UNSPSC_CRITICAL_ITEM_CATEGORY_MAP, unspscCriticalItemCategoryMapValidator);
        validatorsLookup.put(HCPCS_IMPLANT, hcpcsImplantValidator);
        validatorsLookup.put(WORD_SUBSTITUTION, wordSubstitutionValidator);
        validatorsLookup.put(PRODUCT_NOUN, productNounValidator);
        validatorsLookup.put(PRODUCT_TYPE, productTypeValidator);
        validatorsLookup.put(BUSINESS_NAME, businessValidator);
        validatorsLookup.put(NET_CONTENT_TEXT, abiNetContentTextListValidator);
    }
}
