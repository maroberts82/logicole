package logicole.servers.abi.business;

import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.taxonomy.UnspscRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.FindRecordManager;
import logicole.servers.abi.dao.ConfigurationDao;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.WordSubstitutionDao;
import logicole.servers.abi.dao.staging.MmcProductIdentifierMapDao;
import logicole.servers.abi.dao.staging.UnspscCriticalItemCategoryMapDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.WordUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;

@ApplicationScoped
public class PostProcessManager extends BaseManager {

    @Inject
    private GhxDataManager ghxDataManager;
    @Inject
    private ScriptProDataManager scriptProDataManager;
    @Inject
    private MmcManager mmcManager;
    @Inject
    private MmcProductIdentifierMapDao mmcProductIdentifierMapDao;
    @Inject
    private FindRecordManager findRecordManager;
    @Inject
    private WordSubstitutionDao wordSubstitutionDao;
    @Inject
    private ConfigurationDao abiConfigurationDao;
    @Inject
    private ABiTaxonomyDao abiTaxonomyDao;
    @Inject
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;
    @Inject
    private ItemDao itemDao;

    public AbiCatalogBase postProcessImport(AbiCatalogBase recordToUpdate) throws ApplicationException {

        // Add MMC data before we do anything else
        this.addMmcData(recordToUpdate);

        // Source specific processing
        String catalogSource = recordToUpdate.catalogSource;
        if (catalogSource != null) {
            switch (StringUtil.safeToUppercase(catalogSource)) {
                case "GHX":
                    recordToUpdate = ghxDataManager.addDataToGhx(recordToUpdate);
                    break;
                case "SCRIPTPRO":
                    recordToUpdate = scriptProDataManager.addDataToScriptPro(recordToUpdate);
                    break;
                default:
                    break;
            }

            // Check casing rules for source
            recordToUpdate = applyFormatting(recordToUpdate);

            // Set the Delta Record Status to the corresponding Staging Record Status if possible
            AbiCatalogStaging staging = findRecordManager.findExistingStagingRecord(recordToUpdate);
            if (null != staging) {
                recordToUpdate.recordStatus = staging.recordStatus;
            }

        }
        return recordToUpdate;
    }

    public AbiCatalogBase postProcessRecord(AbiCatalogBase recordToUpdate) throws ApplicationException {

        // Check casing rules for source
        recordToUpdate = applyFormatting(recordToUpdate);

        return recordToUpdate;
    }

    public Item postProcessItem(Item recordToUpdate) {
        return postProcessItem(recordToUpdate, null);
    }

    public Item postProcessItem(Item recordToUpdate, List<String> fieldNames) {
        if (needToCheckField("unspscCode", fieldNames)) {
            populateUnspsc(recordToUpdate);
        }
        if (needToCheckField("criticalItemCategoryRef", fieldNames)) {
            populateCriticalItemCategory(recordToUpdate);
        }
        if (needToCheckField("packaging", fieldNames)) {
            addPackagingDescriptions(recordToUpdate);
        }
        if (needToCheckField("enterpriseProductIdentifier", fieldNames)) {
            if (!Objects.isNull(recordToUpdate.enterpriseProductIdentifier)) {
                recordToUpdate.enterpriseProductIdentifier = recordToUpdate.enterpriseProductIdentifier.toUpperCase();
            }
        }
        if (needToCheckField("manufacturerCatalogNumber", fieldNames)) {
            if (!Objects.isNull(recordToUpdate.manufacturerCatalogNumber)) {
                recordToUpdate.manufacturerCatalogNumber = recordToUpdate.manufacturerCatalogNumber.toUpperCase();
            }
        }
        recordToUpdate = (Item) applyFormatting(recordToUpdate, fieldNames);
        return recordToUpdate;
    }

    private void addMmcData(AbiCatalogBase recordToUpdate) {
        // Check the MMC Product Identifier Map Collection to determine if MMC ID has been mapped to a new one
        updateMmcIdListFromMap(recordToUpdate);

        Item mmcItem;
        String catalogSource = recordToUpdate.catalogSource;
        switch (StringUtil.safeToUppercase(String.valueOf(catalogSource))) {
            case "GHX":
                if ((Objects.nonNull(recordToUpdate.mmcProductIdentifiers)) &&
                        (!recordToUpdate.mmcProductIdentifiers.isEmpty())) {
                    mmcItem = mmcManager.getMmcItem(recordToUpdate.mmcProductIdentifiers.get(0));
                    if (mmcItem != null) {
                        recordToUpdate.mmcPreferredProductIdentifier = mmcItem.mmcPreferredProductIdentifier;
                        recordToUpdate.productUrl = mmcItem.productUrl;
                    }
                }
                break;
            case "SCRIPTPRO":
                mmcItem = mmcManager.getMmcItem(recordToUpdate.ndc);
                if (mmcItem != null) {
                    recordToUpdate.mmcProductIdentifiers.add(mmcItem.mmcProductIdentifiers.get(0));
                    recordToUpdate.mmcPreferredProductIdentifier = mmcItem.mmcPreferredProductIdentifier;
                    recordToUpdate.productUrl = mmcItem.productUrl;
                    String productCatalogNum = mmcItem.manufacturerCatalogNumber;
                    if (productCatalogNum != null) {
                        recordToUpdate.manufacturerCatalogNumber = productCatalogNum;
                    }
                }
                break;
            default:
                break;
        }
    }

    private void updateMmcIdListFromMap(AbiCatalogBase recordToUpdate) {
        // Check to determine if current product_seq_id has been mapped to a new one
        List<Integer> mappedMmcIds = new ArrayList<>();
        if (recordToUpdate != null && recordToUpdate.mmcProductIdentifiers != null) {
            for (Integer mmcId : recordToUpdate.mmcProductIdentifiers) {
                Integer newMmcId = mmcProductIdentifierMapDao.getNewMmcProductIdentifier(mmcId);
                mappedMmcIds.remove(mmcId);
                mappedMmcIds.add(newMmcId);
            }
            recordToUpdate.mmcProductIdentifiers = mappedMmcIds;
        }
    }

    public AbiCatalogBase applyFormatting(AbiCatalogBase recordToUpdate) {
        return applyFormatting(recordToUpdate, null);
    }

    public AbiCatalogBase applyFormatting(AbiCatalogBase recordToUpdate, List<String> fieldNames) {

        List<String> applyCasing = StringUtil.convertCsvToList(abiConfigurationDao.getValue("applyCasingRules"), StringUtil.EIncludeEmpty.No);
        List<String> itemSources = List.of(CatalogSourceConstants.MMC,
                CatalogSourceConstants.ITEM,
                CatalogSourceConstants.LOCAL,
                CatalogSourceConstants.ABI,
                CatalogSourceConstants.CATALOG);
        applyCasing.addAll(itemSources);

        if (applyCasing.contains(String.valueOf(recordToUpdate.catalogSource)) || StringUtils.isEmpty(recordToUpdate.catalogSource)) {
            if (needToCheckField("clinicalDescription", fieldNames)) {
                recordToUpdate.clinicalDescription = applyFormatting(recordToUpdate.clinicalDescription);
            }
            if (needToCheckField("shortItemDescription", fieldNames)) {
                recordToUpdate.shortItemDescription = applyFormatting(recordToUpdate.shortItemDescription);
            }
            if (needToCheckField("longItemDescription", fieldNames)) {
                recordToUpdate.longItemDescription = applyFormatting(recordToUpdate.longItemDescription);
            }
            if (needToCheckField("fullDescription", fieldNames)) {
                recordToUpdate.fullDescription = applyFormatting(recordToUpdate.fullDescription);
            }
            if (needToCheckField("age", fieldNames)) {
                recordToUpdate.age = applyFormatting(recordToUpdate.age);
            }
            if (needToCheckField("color", fieldNames)) {
                recordToUpdate.color = applyFormatting(recordToUpdate.color);
            }
            if (needToCheckField("diameter", fieldNames)) {
                recordToUpdate.diameter = applyFormatting(recordToUpdate.diameter);
            }
            if (needToCheckField("commonModel", fieldNames)) {
                recordToUpdate.commonModel = applyFormatting(recordToUpdate.commonModel);
            }
            if (needToCheckField("disposableReusable", fieldNames)) {
                recordToUpdate.disposableReusable = applyFormatting(recordToUpdate.disposableReusable);
            }
            if (needToCheckField("flavor", fieldNames)) {
                recordToUpdate.flavor = applyFormatting(recordToUpdate.flavor);
            }
            if (needToCheckField("fragrance", fieldNames)) {
                recordToUpdate.fragrance = applyFormatting(recordToUpdate.fragrance);
            }
            if (needToCheckField("gender", fieldNames)) {
                recordToUpdate.gender = applyFormatting(recordToUpdate.gender);
            }
            if (needToCheckField("hazardCode", fieldNames)) {
                recordToUpdate.hazardCode = applyFormatting(recordToUpdate.hazardCode);
            }
            if (needToCheckField("hcpcsDescription", fieldNames)) {
                recordToUpdate.hcpcsDescription = applyFormatting(recordToUpdate.hcpcsDescription);
            }
            if (needToCheckField("hcpcsStatus", fieldNames)) {
                recordToUpdate.hcpcsStatus = applyFormatting(recordToUpdate.hcpcsStatus);
            }
            if (needToCheckField("latexCode", fieldNames)) {
                recordToUpdate.latexCode = applyFormatting(recordToUpdate.latexCode);
            }
            if (needToCheckField("lengthWidthHeight", fieldNames)) {
                recordToUpdate.lengthWidthHeight = applyFormatting(recordToUpdate.lengthWidthHeight);
            }
            if (needToCheckField("lengthWidthHeight2", fieldNames)) {
                recordToUpdate.lengthWidthHeight2 = applyFormatting(recordToUpdate.lengthWidthHeight2);
            }
            if (needToCheckField("productNoun", fieldNames)) {
                recordToUpdate.productNoun = applyFormatting(recordToUpdate.productNoun);
            }
            if (needToCheckField("productType", fieldNames)) {
                recordToUpdate.productType = applyFormatting(recordToUpdate.productType);
            }
            if (needToCheckField("sizeShape", fieldNames)) {
                recordToUpdate.sizeShape = applyFormatting(recordToUpdate.sizeShape);
            }
            if (needToCheckField("sterileNonsterile", fieldNames)) {
                recordToUpdate.sterileNonsterile = applyFormatting(recordToUpdate.sterileNonsterile);
            }
            if (needToCheckField("storageType", fieldNames)) {
                recordToUpdate.storageType = applyFormatting(recordToUpdate.storageType);
            }
            if (needToCheckField("volume", fieldNames)) {
                recordToUpdate.volume = applyFormatting(recordToUpdate.volume);
            }
            if (needToCheckField("weight", fieldNames)) {
                recordToUpdate.weight = applyFormatting(recordToUpdate.weight);
            }
            if (needToCheckField("productComposition", fieldNames)) {
                if ((Objects.nonNull(recordToUpdate.productComposition)) &&
                        (!recordToUpdate.productComposition.isEmpty())) {
                    recordToUpdate.productComposition.replaceAll(this::applyFormatting);
                }
            }
            if (needToCheckField("trademarkBrandnames", fieldNames)) {
                if ((Objects.nonNull(recordToUpdate.trademarkBrandnames)) &&
                        (!recordToUpdate.trademarkBrandnames.isEmpty())) {
                    recordToUpdate.trademarkBrandnames.replaceAll(this::applyFormatting);
                }
            }
            if (needToCheckField("productProperties", fieldNames)) {
                if ((Objects.nonNull(recordToUpdate.productProperties)) &&
                        (!recordToUpdate.productProperties.isEmpty())) {
                    recordToUpdate.productProperties.replaceAll(this::applyFormatting);
                }
            }
            if (needToCheckField("locations", fieldNames)) {
                if ((Objects.nonNull(recordToUpdate.locations)) &&
                        (!recordToUpdate.locations.isEmpty())) {
                    recordToUpdate.locations.replaceAll(this::applyFormatting);
                }
            }
            if (needToCheckField("miscellaneous", fieldNames)) {
                if ((Objects.nonNull(recordToUpdate.miscellaneous)) &&
                        (!recordToUpdate.miscellaneous.isEmpty())) {
                    recordToUpdate.miscellaneous.replaceAll(this::applyFormatting);
                }
            }
        }

        return recordToUpdate;
    }

    public String applyFormatting(String text) {
        if (StringUtils.isBlank(text)) return text;

        // Capitalize text (desired) and Search List (so will match)
        String formattedText = WordUtils.capitalizeFully(text);
        String[] searchList = wordSubstitutionDao.getSearchWordList().stream().map(word -> StringUtils.capitalize(word.toLowerCase())).toArray(String[]::new);
        String[] replacementList = wordSubstitutionDao.getReplacementWordList().toArray(String[]::new);
        if (ArrayUtils.isEmpty(searchList) || ArrayUtils.isEmpty(replacementList)) return text;

        // Apply Word Substitution
        final int searchLength = searchList.length;
        for (int i = 0; i < searchLength; i++) {
            String regex = "(?<=\\s|^)" + searchList[i] + "+(?=\\s|$)"; // whole words only (space delimited)
            formattedText = formattedText.replaceAll(regex, replacementList[i]);
        }
        return formattedText;
    }

    public void populateUnspsc(AbiCatalogBase recordToUpdate) {
        if (recordToUpdate.unspscCommodity != null) {
            UnspscRecord unspscRecord = abiTaxonomyDao.getCommodityRecord(recordToUpdate.unspscCommodity);
            if (unspscRecord != null) {
                recordToUpdate.unspscCode = Integer.parseInt(unspscRecord.commodityId);
                recordToUpdate.unspscSegment = unspscRecord.segmentTitle;
                recordToUpdate.unspscFamily = unspscRecord.familyTitle;
                recordToUpdate.unspscClass = unspscRecord.classTitle;
                recordToUpdate.unspscCommodity = unspscRecord.commodityTitle;
            }
        }
    }

    public void populateCriticalItemCategory(AbiCatalogBase recordToUpdate) {
        if (recordToUpdate.unspscCode != null && (recordToUpdate.criticalItemCategoryRef == null || recordToUpdate.criticalItemCategoryRef.name == null) ) {
            UnspscCriticalItemCategoryMap unspscCriticalItemCategoryMap = unspscCriticalItemCategoryMapDao.findByUnspscCode(recordToUpdate.unspscCode);
            if (unspscCriticalItemCategoryMap != null && unspscCriticalItemCategoryMap.criticalItemCategoryRef != null) {
                recordToUpdate.criticalItemCategoryRef = unspscCriticalItemCategoryMap.criticalItemCategoryRef;
            }
        }
    }

    public void addPackagingDescriptions(Item recordToUpdate) {
        StringBuilder packagingDescription = new StringBuilder();
        if (recordToUpdate.packaging != null) {
            Collections.sort(recordToUpdate.packaging, (p1, p2) -> {
                return p2.packageQuantity - p1.packageQuantity;
            }); // sort descending to build packagingDescription
            for (PackagingDetail packLevel : recordToUpdate.packaging) {
                packLevel.packageUnitText = WordUtils.capitalizeFully(packLevel.packageUnitText);
                if (packLevel.packageQuantity == 1 && recordToUpdate.netContentText != null && recordToUpdate.netContentQuantity != null) {
                    packLevel.packageUnitDescription = packLevel.packageUnitText + " [" + StringUtils.removeEnd(recordToUpdate.netContentQuantity.toString(), ".0") + recordToUpdate.netContentText + "]";
                } else {
                    packLevel.packageUnitDescription = packLevel.packageUnitText + " of " + packLevel.packageQuantity;
                }
                if (packagingDescription.length() == 0) {
                    packagingDescription.append(packLevel.packageUnitDescription);
                } else {
                    packagingDescription.append(" / ").append(packLevel.packageUnitDescription);
                }
            }
            recordToUpdate.packagingDescription = packagingDescription.toString();
            Collections.sort(recordToUpdate.packaging, (p1, p2) -> {
                return p1.packageQuantity - p2.packageQuantity;
            }); // sort ascending for display
        }
    }

    public void validateEnterpriseProductIdentifier(Item recordToUpdate) {
        if (StringUtils.isEmpty(recordToUpdate.enterpriseProductIdentifier)) {
            throw new ValidationException("Enterprise Product Identifier is required");
        } else {
            Item existingItem = itemDao.findByEnterpriseProductIdentifier(recordToUpdate.enterpriseProductIdentifier);
            if (Objects.nonNull(existingItem)) {
                if (StringUtils.isEmpty(recordToUpdate.getId())) {
                    throw new ValidationException("Enterprise Product Identifier already exists");
                } else {
                    if (!StringUtils.equals(recordToUpdate.getId(), existingItem.getId())) {
                        throw new ValidationException("Enterprise Product Identifier already exists");
                    }
                }
            }
        }
    }

    private boolean needToCheckField(String fieldName, List<String> fieldNames) {
        return (fieldNames == null) || (fieldNames.contains(fieldName));
    }

}
