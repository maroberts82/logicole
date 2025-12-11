package logicole.servers.abi.business;

import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.taxonomy.UnspscLevelDetails;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.barcodes.BarcodeParser;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import logicole.servers.abi.dao.staging.GenericIdUnspscMapDao;
import logicole.servers.abi.dao.staging.MmcNsnMapDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import org.apache.commons.text.WordUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ScriptProDataManager extends BaseManager {
    @Inject
    private GenericIdUnspscMapDao genericIdUnspscMapDao;
    @Inject
    private ABiTaxonomyDao abiTaxonomyDao;
    @Inject
    private PackageUnitDao packageUnitDao;
    @Inject
    private MmcNsnMapDao mmcNsnMapDao;
    @Inject
    private BarcodeParser barcodeParser;

    private static final String FORMAT = "#.######";
    private static final String COMMODITY = "commodity";

    public AbiCatalogBase addDataToScriptPro(AbiCatalogBase recordToUpdate) throws ApplicationException {

        buildNetContentText(recordToUpdate);
        buildClinicalDescription(recordToUpdate);
        buildShortItemDescription(recordToUpdate);
        buildLongItemDescription(recordToUpdate);
        buildCommodityType(recordToUpdate);
        buildProductStatus(recordToUpdate);

        buildSecondaryProductIdentifiers(recordToUpdate);
        buildUnspsc(recordToUpdate);

        this.buildScriptProPackaging(recordToUpdate);
        buildPackagingDescriptions(recordToUpdate);
        buildSizeShape(recordToUpdate);
        recordToUpdate.recordStatus = "Unverified";

        return recordToUpdate;
    }

    private void buildUnspsc(AbiCatalogBase recordToUpdate) {
        Integer genericId = recordToUpdate.genericId;
        if (genericId != null) {
            GenericIdUnspscMap genericIdUnspscMap = genericIdUnspscMapDao.getUnspsc(genericId);
            if (genericIdUnspscMap != null && genericIdUnspscMap.unspscRef != null) {
                UnspscLevelDetails unspscLevelDetails = abiTaxonomyDao.getTaxonomyLevelDetails(COMMODITY, genericIdUnspscMap.unspscRef.commodityId);
                if (unspscLevelDetails != null) {
                    recordToUpdate.unspscCode = Integer.parseInt(genericIdUnspscMap.unspscRef.commodityId);
                    recordToUpdate.unspscSegment = unspscLevelDetails.segmentTitle;
                    recordToUpdate.unspscFamily = unspscLevelDetails.familyTitle;
                    recordToUpdate.unspscClass = unspscLevelDetails.classTitle;
                    recordToUpdate.unspscCommodity = unspscLevelDetails.commodityTitle;
                }
            }
        }
    }

    private void buildSecondaryProductIdentifiers(AbiCatalogBase recordToUpdate) {
        String ndc = recordToUpdate.ndc;
        if (ndc != null) {

            // Add NDC9 to secondaryProductIdentifiers
            List<ProductIdentifier> secondaryProductIdentifiers = recordToUpdate.secondaryProductIdentifiers;
            if (secondaryProductIdentifiers == null) {
                secondaryProductIdentifiers = new ArrayList<>();
            } else {
                secondaryProductIdentifiers.clear();
            }
            ProductIdentifier newProductIdentifier = new ProductIdentifier();
            int prefixLength = ndc.length();
            if (ndc.length() > 9) {
                prefixLength = 9;
            }
            newProductIdentifier.identifier = ndc.substring(0, prefixLength);
            newProductIdentifier.identifierType = "NDC9";
            secondaryProductIdentifiers.add(newProductIdentifier);
            recordToUpdate.secondaryProductIdentifiers = secondaryProductIdentifiers;
        }
    }

    private void buildProductStatus(AbiCatalogBase recordToUpdate) {
        String productStatus = recordToUpdate.productStatus;
        if ((productStatus != null) && (productStatus.equalsIgnoreCase("A"))) {
            recordToUpdate.productStatus = "Active";
        }
    }

    private void buildSizeShape(AbiCatalogBase recordToUpdate) {
        Double innerQuantity = recordToUpdate.innerQuantity;
        Double netContentQuantity = recordToUpdate.netContentQuantity;
        String size ="";
        if (netContentQuantity != null) {
            size = NumberUtil.getFormattedDecimal(netContentQuantity, FORMAT);
        } else if(innerQuantity != null){
            size = NumberUtil.getFormattedDecimal(innerQuantity, FORMAT);
        }
        String shape = recordToUpdate.netContentText;
        if (shape == null) {
            shape = "s";
        }

        recordToUpdate.sizeShape = size + shape;
    }

    private void buildCommodityType(AbiCatalogBase recordToUpdate) {
        String enterpriseProductIdentifierType = recordToUpdate.enterpriseProductIdentifierType;
        recordToUpdate.commodityType = "Pharmaceutical";
        if ((enterpriseProductIdentifierType != null)
                && (!enterpriseProductIdentifierType.equalsIgnoreCase(EnterpriseProductIdentifierTypeConstants.NDC))) {
            recordToUpdate.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.UPCNDC; // Some
            // say
            // "Supply",
            // all s/b
            // "UPC"
        }
    }

    private void buildLongItemDescription(AbiCatalogBase recordToUpdate) {
        String longItemDescription = Objects.toString(recordToUpdate.labelName, "");
        String manufacturerName = recordToUpdate.scriptproManufacturer;
        longItemDescription = longItemDescription.replace(" " + manufacturerName, " ").trim();

        String packageType = recordToUpdate.packageType;
        if (packageType != null) {
            longItemDescription += " " + packageType;
        }
        Double innerQuantity = recordToUpdate.innerQuantity;
        if (innerQuantity != null) {
            // Trim any unnecessary zeroes
            longItemDescription += " " + NumberUtil.getFormattedDecimal(innerQuantity, FORMAT);
        }
        String metricUnit = recordToUpdate.metricUnit;
        if (metricUnit != null) {
            if (metricUnit.equalsIgnoreCase("ml")) {
                longItemDescription += " mL"; // Add " mL" if = "ml"
            } else if (metricUnit.equalsIgnoreCase("gm")) {
                longItemDescription += "g"; // Add "g" if = "gm"
            }
        }
        String drugCategory = recordToUpdate.drugCategory;
        if ((drugCategory != null) && (drugCategory.equalsIgnoreCase("Vet"))) {
            longItemDescription += " Veterinary";
        }
        String deaCode = recordToUpdate.deaCode;
        if (deaCode != null) {
            longItemDescription += " " + deaCode;
        }

        recordToUpdate.longItemDescription = longItemDescription;
    }

    private void buildShortItemDescription(AbiCatalogBase recordToUpdate) {
        String brandName = recordToUpdate.brandName;
        if (brandName == null) {
            brandName = recordToUpdate.genericName;
        }
        if (brandName != null) {
            recordToUpdate.shortItemDescription = this.addDescriptionSuffix(brandName, recordToUpdate);
        }
    }

    private void buildClinicalDescription(AbiCatalogBase recordToUpdate) {
        String clinicalDescription = Objects.toString(recordToUpdate.genericName, "");
        clinicalDescription = this.addDescriptionSuffix(clinicalDescription, recordToUpdate);
        recordToUpdate.clinicalDescription = clinicalDescription;
    }

    private String addDescriptionSuffix(String description, AbiCatalogBase recordToUpdate) {

        if (recordToUpdate.drugStrength != null) {
            description += " " + recordToUpdate.drugStrength;
        }
        if (recordToUpdate.drugUnit != null) {
            description += " " + recordToUpdate.drugUnit;
        }
        if (recordToUpdate.dosageForm != null) {
            description += " " + recordToUpdate.dosageForm;
        }
        Double innerQuantity = recordToUpdate.innerQuantity;
        if (innerQuantity != null) {
            // Trim any unnecessary zeroes
            description += " " + NumberUtil.getFormattedDecimal(innerQuantity, FORMAT);
        }
        if (recordToUpdate.netContentText != null) {
            String metricUnit = recordToUpdate.metricUnit;
            if ((metricUnit != null) && (metricUnit.equalsIgnoreCase("each"))) {
                description += " ";
            }
            description += recordToUpdate.netContentText;
        }
        String drugCategory = recordToUpdate.drugCategory;
        if ((drugCategory != null) && (drugCategory.equalsIgnoreCase("Vet"))) {
            description += " Vet";
        }
        String deaCode = recordToUpdate.deaCode;
        if (deaCode != null) {
            description += " " + deaCode;
        }
        return description;
    }

    private void buildScriptProPackaging(AbiCatalogBase recordToUpdate) throws ApplicationException {

        String metricUnit = recordToUpdate.metricUnit;
        Double metricQuantity = recordToUpdate.metricQuantity;
        Double innerQuantity = recordToUpdate.innerQuantity;
        String packageType = recordToUpdate.packageType;
        List<PackagingDetail> packaging = recordToUpdate.packaging;

        // Reset to original state
        resetPackaging(packaging);
        buildBarcodes(recordToUpdate);

        // netContentQuantity (only set if gm or ml)
        if (innerQuantity != null && metricUnit != null
                && (metricUnit.equalsIgnoreCase("gm") || metricUnit.equalsIgnoreCase("ml"))) {
            recordToUpdate.netContentQuantity = innerQuantity;
        } else {
            recordToUpdate.netContentQuantity = null;
        }

        // If ScriptPro provided "packageType"
        if (packageType != null) {
            // Copy to packageUnitText
            packaging.get(0).packageUnitText = WordUtils.capitalizeFully(packageType);

            // Add ansiPackUnit
            setPackageUnitInformationByPackageUnitText(packageType, packaging.get(0));
        }

        // Make sure we have the values we need to continue building packaging
        if (packageType == null && innerQuantity == null && metricQuantity == null) {
            return;
        }
        if (packageType == null && (metricUnit == null || !metricUnit.equalsIgnoreCase("each"))) {
            return;
        }

        if (metricUnit != null) {
            // packageQuantity
            if (metricUnit.equalsIgnoreCase("each")) {
                if (innerQuantity != null) {
                    packaging.get(0).packageQuantity = innerQuantity.intValue();
                }
            } else {
                packaging.get(0).packageQuantity = 1; // g or ml
            }
            buildPackageUnitDescription(recordToUpdate);
        }

        // If both inner and metric data provided
        if (innerQuantity != null && metricQuantity != null && metricUnit != null) {
            if (innerQuantity.compareTo(metricQuantity) < 0) {
                // Build second packaging level if not equal
                PackagingDetail newPackage = new PackagingDetail();

                if (metricUnit.equalsIgnoreCase("each")) {
                    createPackagingForMetricUnitEach(packaging, metricQuantity, metricUnit, innerQuantity, packageType,
                            newPackage);
                } else { // g or mL
                    createPackagingForOtherMetricUnits(packaging, metricQuantity, metricUnit, innerQuantity,
                            packageType, newPackage);
                }
                // Add new level
                recordToUpdate.packaging = packaging;
            }
        }

        if ((Objects.nonNull(recordToUpdate.mmcProductIdentifiers))
                && (!recordToUpdate.mmcProductIdentifiers.isEmpty())) {
            addNsnsToPackagingLevel1(packaging, recordToUpdate.mmcProductIdentifiers);
            addNsnsToPackagingLevel2(packaging, recordToUpdate.mmcProductIdentifiers);
        }

        if (packaging.size() == 2) {
            PackagingDetail pack2 = packaging.get(1);
            if ((pack2.packageUnit == null) && (pack2.packageUnitText == null)) {
                packaging.get(1).packageUnit = "CT";
                packaging.get(1).packageUnitText = "Carton";
                String formattedInnerPackMultiple = NumberUtil.getFormattedDecimal(pack2.innerPackMultiple, FORMAT);
                String prevPackageUnitDescription = packaging.get(0).packageUnitDescription;
                packaging.get(1).packageUnitDescription = "Carton of " + formattedInnerPackMultiple + " "
                        + prevPackageUnitDescription;
            }
        }

        // Product level packaging description comes from largest unit
        String packagingDescription = packaging.get(packaging.size() - 1).packageUnitDescription;
        if (packagingDescription != null) {
            recordToUpdate.packagingDescription = packagingDescription;
        }
        // NDC is set as the enterprisePackageIdentifier of the largest unit
        packaging.get(packaging.size() - 1).enterprisePackageIdentifier = recordToUpdate.ndc;

    }

    private void createPackagingForMetricUnitEach(List<PackagingDetail> packaging, Double metricQuantity,
                                                  String metricUnit, Double innerQuantity, String packageType, PackagingDetail newPackage) {
        // Modify existing larger unit
        packaging.get(0).packageUnit = "CT";
        packaging.get(0).packageUnitText = "Carton";
        String formattedMetricQuantity = NumberUtil.getFormattedDecimal(metricQuantity, FORMAT);
        packaging.get(0).packageUnitDescription = "Carton of " + formattedMetricQuantity + " " + metricUnit;
        packaging.get(0).packageQuantity = metricQuantity.intValue();
        double innerPackMultiple = metricQuantity / innerQuantity;
        if (innerPackMultiple > 0) {
            packaging.get(0).innerPackMultiple = (int) innerPackMultiple;
        }

        // Create smaller unit
        if (packageType != null) {
            newPackage.packageUnitText = packageType;
        }
        double smallerPackageQuantity = metricQuantity / innerPackMultiple;
        newPackage.packageQuantity = (int) smallerPackageQuantity;

        // Add new smaller unit at beginning
        packaging.add(0, newPackage);
    }

    private void createPackagingForOtherMetricUnits(List<PackagingDetail> packaging, Double metricQuantity,
                                                    String metricUnit, Double innerQuantity, String packageType, PackagingDetail newPackage) {
        // Convert existing packaging to smaller unit
        String formattedInnerQty = NumberUtil.getFormattedDecimal(innerQuantity, FORMAT);
        packaging.get(0).packageUnitDescription = packageType + " [" + formattedInnerQty + convertMetricUnit(metricUnit)
                + "]";
        packaging.get(0).packageQuantity = 1;

        // Create larger unit
        double innerPackMultiple = metricQuantity / innerQuantity;
        if (innerPackMultiple > 0) {
            newPackage.innerPackMultiple = (int) innerPackMultiple;
        }
        newPackage.packageQuantity = (int) innerPackMultiple;

        // Add new smaller unit at end
        packaging.add(newPackage);
    }

    private void addNsnsToPackagingLevel1(List<PackagingDetail> packaging, List<Integer> mmcProductIdentifiers) {
        // Add NSN(s)to packaging level 1 (get from mmcNsnToPackaging)
        Integer packageQuantity = packaging.get(0).packageQuantity;
        if ((Objects.nonNull(mmcProductIdentifiers)) && (!mmcProductIdentifiers.isEmpty()) && packageQuantity != null) {
            List<MmcNsnMap> mmcNsnMapList = mmcNsnMapDao.getNsnList(packageQuantity, mmcProductIdentifiers);
            if (!mmcNsnMapList.isEmpty()) {
                List<String> nsnList = new ArrayList<>();
                mmcNsnMapList.forEach(mmcNsnMap -> nsnList.add(mmcNsnMap.nsn));
                if (Objects.isNull(packaging.get(0).nsn)) {
                    packaging.get(0).nsn = new ArrayList<>();
                }
                packaging.get(0).nsn.addAll(nsnList);
            }
        }
    }

    private void addNsnsToPackagingLevel2(List<PackagingDetail> packaging, List<Integer> mmcProductIdentifiers) {
        // Add NSN(s)to packaging level 1 (get from mmcNsnToPackaging)
        if (packaging.size() > 1) {
            Integer packageQuantity = packaging.get(1).packageQuantity;
            if ((Objects.nonNull(mmcProductIdentifiers)) && (!mmcProductIdentifiers.isEmpty()) && packageQuantity != null) {
                List<MmcNsnMap> mmcNsnMapList = mmcNsnMapDao.getNsnList(packageQuantity, mmcProductIdentifiers);
                if (!mmcNsnMapList.isEmpty()) {
                    List<String> nsnList = new ArrayList<>();
                    mmcNsnMapList.forEach(mmcNsnMap -> nsnList.add(mmcNsnMap.nsn));
                    if (Objects.isNull(packaging.get(1).nsn)) {
                        packaging.get(1).nsn = new ArrayList<>();
                    }
                    packaging.get(1).nsn.addAll(nsnList);
                }
            }
        }
    }

    private void buildPackageUnitDescription(AbiCatalogBase recordToUpdate) {
        String metricUnit = recordToUpdate.metricUnit;
        Double innerQuantity = recordToUpdate.innerQuantity;
        String packageType = recordToUpdate.packageType;
        List<PackagingDetail> packaging = recordToUpdate.packaging;

        if (packageType != null && innerQuantity != null) {
            String packageUnitDescription = WordUtils.capitalizeFully(packageType);

            String formattedInnerQty = NumberUtil.getFormattedDecimal(innerQuantity, FORMAT);
            if (metricUnit.equalsIgnoreCase("each")) {
                packageUnitDescription += " of " + formattedInnerQty;
            } else if (metricUnit.equalsIgnoreCase("ml")) {
                packageUnitDescription += " [" + formattedInnerQty + "mL]";
            } else if (metricUnit.equalsIgnoreCase("gm")) {
                packageUnitDescription += " [" + formattedInnerQty + "g]";
            }
            packaging.get(0).packageUnitDescription = packageUnitDescription;
        }
    }

    private void buildNetContentText(AbiCatalogBase recordToUpdate) {
        String metricUnit = recordToUpdate.metricUnit;
        recordToUpdate.netContentText = convertMetricUnit(metricUnit);
    }

    private String convertMetricUnit(String metricUnit) {
        String convertedMetricUnit = metricUnit;
        if (metricUnit != null) {
            if (metricUnit.equalsIgnoreCase("ml")) {
                convertedMetricUnit = "mL";
            } else if (metricUnit.equalsIgnoreCase("gm")) {
                convertedMetricUnit = "g";
            } else {
                convertedMetricUnit = null;
            }
        }
        return convertedMetricUnit;
    }

    private void buildBarcodes(AbiCatalogBase recordToUpdate) throws ApplicationException {
        List<PackagingDetail> packaging = recordToUpdate.packaging;
        if (!packaging.isEmpty()) {
            List<String> barcodes = packaging.get(0).barcodes;
            barcodes.removeAll(Arrays.asList("", null)); // Clean up any empty strings
            List<String> newBarcodes = new ArrayList<>();
            parseScriptProBarcodes(barcodes, newBarcodes);
            String gtin = packaging.get(0).gtin;
            if (gtin != null) {
                parseBarcode(gtin, newBarcodes);
            }
            packaging.get(0).barcodes = newBarcodes;
        }
    }

    private void parseScriptProBarcodes(List<String> barcodes, List<String> newBarcodes) throws ApplicationException {
        // Loop through barcodes ScriptPro gave us
        for (String barcode : barcodes) {
            if (barcode != null) {
                parseBarcode(barcode, newBarcodes);
            }
        }
    }

    private void parseBarcode(String barcodeString, List<String> newBarcodes) throws ApplicationException {
        BarcodeInformation bi = BarcodeParser.parse(barcodeString);
        if (bi.hasBarcodes) {
            for (String barcode : bi.barcodes) {
                if (!newBarcodes.contains(barcode)) {
                    newBarcodes.add(barcode);
                }
            }
        }
    }

    private void resetPackaging(List<PackagingDetail> packaging) {
        String gtin = null;
        List<String> barcodes = null;
        PackagingDetail newPackage = new PackagingDetail();
        // Clear out everything except GTIN and barcodes (if exists)
        if (!packaging.isEmpty()) {
            gtin = packaging.get(0).gtin;
            if (gtin == null && packaging.size() >= 2) {
                gtin = packaging.get(1).gtin;
            }
            barcodes = packaging.get(0).barcodes;
        }
        packaging.clear();
        if (gtin != null) {
            newPackage.gtin = gtin;
        }
        if (barcodes != null) {
            newPackage.barcodes = barcodes;
        }
        packaging.add(newPackage);
    }

    private void buildPackagingDescriptions(AbiCatalogBase recordToUpdate) {
        if ((recordToUpdate.packaging != null) && (!recordToUpdate.packaging.isEmpty())) {
            for (int i = 0; i < recordToUpdate.packaging.size(); i++) {
                String packageUnit = recordToUpdate.packaging.get(i).packageUnit;
                String packageUnitText = recordToUpdate.packaging.get(i).packageUnitText;
                if ((StringUtil.isBlankOrNull(packageUnit)) && (!StringUtil.isBlankOrNull(packageUnitText))) {
                    setPackageUnitInformationByPackageUnitText(packageUnitText, recordToUpdate.packaging.get(i));
                }

                String packageUnitDescription = recordToUpdate.packaging.get(i).packageUnitText;

                if (i == 0) {
                    Double netContentQuantity = recordToUpdate.netContentQuantity;
                    String netContentText = recordToUpdate.netContentText;

                    Integer quantity = recordToUpdate.packaging.get(i).packageQuantity;
                    if ((quantity != null) && (quantity > 1)) {
                        packageUnitDescription += " of ";
                        packageUnitDescription += quantity;
                    }
                    if (!StringUtil.isBlankOrNull(netContentText)) {
                        String formattedNetContentQuantity = NumberUtil.getFormattedDecimal(netContentQuantity, FORMAT);
                        packageUnitDescription += " [" + formattedNetContentQuantity + netContentText + "]";
                    }
                } else {
                    Integer quantity = recordToUpdate.packaging.get(i).innerPackMultiple;
                    if ((quantity != null) && (quantity > 1)) {
                        packageUnitDescription += " of ";
                        packageUnitDescription += quantity;
                    }
                    packageUnitDescription += " ";
                    packageUnitDescription += recordToUpdate.packaging.get(i - 1).packageUnitDescription;
                }
                recordToUpdate.packaging.get(i).packageUnitDescription = packageUnitDescription;
            }
            int size = recordToUpdate.packaging.size();
            recordToUpdate.packagingDescription = recordToUpdate.packaging.get(size - 1).packageUnitDescription;
        }
    }

    private void setPackageUnitInformationByPackageUnitText(String packageUnitText, PackagingDetail packagingDetail) {
        PackageUnit packageUnit = packageUnitDao.getPackageUnitByName(WordUtils.capitalizeFully(packageUnitText));
        if (packageUnit != null) {
            packagingDetail.packageUnit = packageUnit.ansiPackUnit;
            packagingDetail.packageUnitText = packageUnit.packText; // Override
        } else {
            packagingDetail.packageUnit = lookupScriptProPackCode(packageUnitText);
            packagingDetail.packageUnitText = packageUnitText;
        }
    }

    private String lookupScriptProPackCode(String packageType) {
        String ansiPackCode = "";
        if (packageType != null) {
            switch (StringUtil.safeToUppercase(packageType)) {
                case "AMPULE":
                    ansiPackCode = "AM";
                    break;
                case "DROPPER BOTTLE":
                case "GLASS BOTTLE":
                case "SPRAY BOTTLE":
                    ansiPackCode = "BO";
                    break;
                case "AEROSOL CANISTER":
                case "CANNISTER":
                case "TIN":
                    ansiPackCode = "CN";
                    break;
                case "UNIT DOSE":
                case "UNIT DOSE LIQUID":
                    ansiPackCode = "CT";
                    break;
                case "DOSE PACK":
                    ansiPackCode = "DI";
                    break;
                case "BLISTER PACK":
                case "REFILL PACK":
                case "SAMPLE PACK":
                case "STARTER PACK":
                    ansiPackCode = "PK";
                    break;
                case "CARPUJECT":
                case "LIFESHIELD SYRINGE":
                case "TUBEX SYRINGE":
                    ansiPackCode = "SZ";
                    break;
                case "ADD-VANTAGE VIAL":
                case "MULTIDOSE VIAL":
                case "SINGLEDOSE VIAL":
                    ansiPackCode = "VI";
                    break;
                default:
                    break;
            }
        }
        return ansiPackCode;
    }
}
