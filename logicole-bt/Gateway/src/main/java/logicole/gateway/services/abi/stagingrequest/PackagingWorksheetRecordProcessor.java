package logicole.gateway.services.abi.stagingrequest;

import logicole.apis.abi.IAbiStagingMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.abi.types.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;

@RequestScoped
public class PackagingWorksheetRecordProcessor extends BaseGatewayService<IAbiStagingMicroserviceApi> {

    private boolean lookupTablesAreLoaded = false;
    private List<String> gudidIdentifierTypeList;
    private List<String> packageUnitList;
    private List<String> netContentTextList;

    @Inject
    private FieldArrayUtility fieldArrayUtility;

    private static final String MUST_BE_UNIQUE = "' must be unique.";

    public PackagingWorksheetRecordProcessor() {
        super("PackagingWorksheetRecordProcessor");
    }

    public PackagingWorksheetRecordParseResult parseInputRecord(int recordNumber, String inputLine)
            throws ApplicationException {
        PackagingWorksheetRecordParseResult result = new PackagingWorksheetRecordParseResult();
        String[] fields = inputLine.split("\t");
        int fieldIndex = 0;

        try {
            result.inputRecord.recordNumber = recordNumber;
            if (fields.length > 0) {
                result.inputRecord.id = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 1) {
                result.inputRecord.epi = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 2) {
                result.inputRecord.matchStyle = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            } else {
                result.validationErrors.add("The matchStyle field must be specified.");
            }

            if (fields.length > 3) {
                result.inputRecord.siteCount = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 4) {
                result.inputRecord.mmcProductIdentifier = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 5) {
                result.inputRecord.shortItemDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 6) {
                result.inputRecord.longItemDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 7) {
                result.inputRecord.manufacturer = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 8) {
                result.inputRecord.ndc = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 9) {
                result.inputRecord.manufacturerCatalogNumber = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 10) {
                result.inputRecord.gtin1 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 11) {
                result.inputRecord.hibcc1 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 12) {
                result.inputRecord.gudidIdentifierType1 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 13) {
                result.inputRecord.packageUnit1 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 14) {
                result.inputRecord.packageQuantity1 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 15) {
                result.inputRecord.gtin2 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 16) {
                result.inputRecord.hibcc2 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 17) {
                result.inputRecord.gudidIdentifierType2 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 18) {
                result.inputRecord.packageUnit2 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 19) {
                result.inputRecord.packageQuantity2 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 20) {
                result.inputRecord.gtin3 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 21) {
                result.inputRecord.hibcc3 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 22) {
                result.inputRecord.gudidIdentifierType3 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 23) {
                result.inputRecord.packageUnit3 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 24) {
                result.inputRecord.packageQuantity3 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            if (fields.length > 25) {
                result.inputRecord.secondaryProductIdentifier = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 26) {
                result.inputRecord.netContentText = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 27) {
                result.inputRecord.netContentQuantity = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }

            //Validations
            if (!PackagingWorksheetMatchStyleType.ID.equalsIgnoreCase(result.inputRecord.matchStyle) && !PackagingWorksheetMatchStyleType.EPI.equalsIgnoreCase(result.inputRecord.matchStyle)) {
                result.validationErrors.add("The matchStyle field must have a value of ID or EPI.");
            }
            if (PackagingWorksheetMatchStyleType.ID.equalsIgnoreCase(result.inputRecord.matchStyle) && StringUtil.isEmptyOrNull(result.inputRecord.id)) {
                result.validationErrors.add("The ID field must be specified when the value of matchSyle is ID.");
            }
            if (PackagingWorksheetMatchStyleType.EPI.equalsIgnoreCase(result.inputRecord.matchStyle) && StringUtil.isEmptyOrNull(result.inputRecord.epi)) {
                result.validationErrors.add("The EPI field must be specified when the value of matchSyle is EPI.");
            }

            if ((fields.length <= 10) || (fieldArrayUtility.allFieldsAreEmptyOrNull(fields))) {
                result.validationErrors.add("Empty record encountered. Skipping record.");
            }

        } catch (Exception ex) {
            throw new ApplicationException("Error parsing field " + fieldIndex + ". ", ex);
        }
        return result;
    }

    public PackagingWorksheetRecordValidationResult validateInputRecord(PackagingWorksheetRecordType inputRecord) {
        PackagingWorksheetRecordValidationResult result = new PackagingWorksheetRecordValidationResult();
        loadLookupTables();
        result.inputRecord = inputRecord;

        PackagingInputGroup gpig1 = PackagingInputGroup.getGroup(inputRecord, 1);
        PackagingInputGroup gpig2 = PackagingInputGroup.getGroup(inputRecord, 2);
        PackagingInputGroup gpig3 = PackagingInputGroup.getGroup(inputRecord, 3);

        result.validationErrors.addAll(lookForDuplicateFields(gpig1, gpig2, gpig3));

        validateGroupData(gpig1, 1, result);
        validateGroupData(gpig2, 2, result);
        validateGroupData(gpig3, 3, result);

        if ((!StringUtil.isEmptyOrNull(inputRecord.netContentText)) &&
                (!netContentTextList.contains(inputRecord.netContentText))) {
            result.validationErrors.add(String.format("Invalid netContentText value (%s)", inputRecord.netContentText));
        }

        boolean group1IsEmpty = allPackagingFieldsAreEmpty(gpig1);
        boolean group2IsEmpty = allPackagingFieldsAreEmpty(gpig2);
        boolean group3IsEmpty = allPackagingFieldsAreEmpty(gpig3);
        if (group1IsEmpty && group2IsEmpty && group3IsEmpty) {
            result.validationErrors.add("Empty record encountered. Skipping record.");
        }

        if (!group1IsEmpty && group2IsEmpty && !group3IsEmpty) {
            result.validationErrors.add("Packaging data was specified for group 1 and group 3, but not for group 2.");
        }

        validatePackageQuantities(gpig1, gpig2, gpig3, result.validationErrors);

        return result;
    }

    private void validatePackageQuantities(PackagingInputGroup gpig1, PackagingInputGroup gpig2, PackagingInputGroup gpig3, List<String> validationErrors) {
        Long pkgQuantity1;
        Long pkgQuantity2;
        Long pkgQuantity3;

        pkgQuantity1 = getLongValue(gpig1.packageQuantity);
        pkgQuantity2 = getLongValue(gpig2.packageQuantity);
        pkgQuantity3 = getLongValue(gpig3.packageQuantity);

        if ((pkgQuantity1 != null) && (pkgQuantity1 <= 0)) {
            validationErrors.add(String.format("pkgQuantity1 (%d) must be greater than 0.", pkgQuantity1));
        }
        if ((pkgQuantity2 != null) && (pkgQuantity2 <= 0)) {
            validationErrors.add(String.format("pkgQuantity2 (%d) must be greater than 0.", pkgQuantity2));
        }
        if ((pkgQuantity3 != null) && (pkgQuantity3 <= 0)) {
            validationErrors.add(String.format("pkgQuantity3 (%d) must be greater than 0.", pkgQuantity3));
        }

        if ((pkgQuantity1 != null) && (pkgQuantity2 != null)) {
            if (pkgQuantity2 <= pkgQuantity1) {
                validationErrors.add(String.format("pkgQuantity2 (%d) must be greater than pkgQuantity1 (%d).",
                        pkgQuantity2, pkgQuantity1));
            }
            if (!evenlyDivisible(pkgQuantity2, pkgQuantity1)) {
                validationErrors.add(String.format("pkgQuantity2 (%d) must be evenly divisible by pkgQuantity1 (%d).",
                        pkgQuantity2, pkgQuantity1));
            }
        }
        if ((pkgQuantity2 != null) && (pkgQuantity3 != null)) {
            if (pkgQuantity3 <= pkgQuantity2) {
                validationErrors.add(String.format("pkgQuantity3 (%d) must be greater than pkgQuantity2 (%d).",
                        pkgQuantity3, pkgQuantity2));
            }
            if (!evenlyDivisible(pkgQuantity3, pkgQuantity2)) {
                validationErrors.add(String.format("pkgQuantity3 (%d) must be evenly divisible by pkgQuantity2 (%d).",
                        pkgQuantity3, pkgQuantity2));
            }
        }
        if ((pkgQuantity1 != null) && (pkgQuantity3 != null)) {
            if (pkgQuantity3 <= pkgQuantity1) {
                validationErrors.add(String.format("pkgQuantity3 (%d) must be greater than pkgQuantity1 (%d).",
                        pkgQuantity3, pkgQuantity1));
            }
            if (!evenlyDivisible(pkgQuantity3, pkgQuantity1)) {
                validationErrors.add(String.format("pkgQuantity3 (%d) must be evenly divisible by pkgQuantity1 (%d).",
                        pkgQuantity3, pkgQuantity1));
            }
        }
    }

    private List<String> lookForDuplicateFields(PackagingInputGroup gpig1, PackagingInputGroup gpig2, PackagingInputGroup gpig3) {
        List<String> validationErrors = new ArrayList<>();
        validationErrors.addAll(lookForDuplicateGtins(gpig1, gpig2, gpig3));
        validationErrors.addAll(lookForDuplicatePackageUnits(gpig1, gpig2, gpig3));
        validationErrors.addAll(lookForDuplicateHibccs(gpig1, gpig2, gpig3));
        validationErrors.addAll(lookForDuplicatePackageQuantities(gpig1, gpig2, gpig3));

        return validationErrors;
    }

    private List<String> lookForDuplicateGtins(PackagingInputGroup gpig1, PackagingInputGroup gpig2, PackagingInputGroup gpig3) {
        List<String> validationErrors = new ArrayList<>();
        DistinctListUtil dlu = new DistinctListUtil();
        dlu.addIfNotInList(gpig1.gtin);
        if (!dlu.addIfNotInList(gpig2.gtin)) {
            validationErrors.add("gtin2 value '" + gpig2.gtin + MUST_BE_UNIQUE);
        }
        if (!dlu.addIfNotInList(gpig3.gtin)) {
            validationErrors.add("gtin3 value '" + gpig3.gtin + MUST_BE_UNIQUE);
        }
        return validationErrors;
    }

    private List<String> lookForDuplicatePackageUnits(PackagingInputGroup gpig1, PackagingInputGroup gpig2, PackagingInputGroup gpig3) {
        List<String> validationErrors = new ArrayList<>();
        DistinctListUtil dlu = new DistinctListUtil();
        dlu.addIfNotInList(gpig1.packageUnit);
        if (!dlu.addIfNotInList(gpig2.packageUnit)) {
            validationErrors.add("packageUnit2 value '" + gpig2.packageUnit + MUST_BE_UNIQUE);
        }
        if (!dlu.addIfNotInList(gpig3.packageUnit)) {
            validationErrors.add("packageUnit3 value '" + gpig3.packageUnit + MUST_BE_UNIQUE);
        }
        return validationErrors;
    }

    private List<String> lookForDuplicateHibccs(PackagingInputGroup gpig1, PackagingInputGroup gpig2, PackagingInputGroup gpig3) {
        List<String> validationErrors = new ArrayList<>();
        DistinctListUtil dlu = new DistinctListUtil();
        dlu.addIfNotInList(gpig1.hibcc);
        if (!dlu.addIfNotInList(gpig2.hibcc)) {
            validationErrors.add("hibcc2 value '" + gpig2.hibcc + MUST_BE_UNIQUE);
        }
        if (!dlu.addIfNotInList(gpig3.hibcc)) {
            validationErrors.add("hibcc3 value '" + gpig3.hibcc + MUST_BE_UNIQUE);
        }
        return validationErrors;
    }

    private List<String> lookForDuplicatePackageQuantities(PackagingInputGroup gpig1, PackagingInputGroup gpig2, PackagingInputGroup gpig3) {
        List<String> validationErrors = new ArrayList<>();
        DistinctListUtil dlu = new DistinctListUtil();
        dlu.addIfNotInList(gpig1.packageQuantity);
        if (!dlu.addIfNotInList(gpig2.packageQuantity)) {
            validationErrors.add("packageQuantity2 value '" + gpig2.packageQuantity + MUST_BE_UNIQUE);
        }
        if (!dlu.addIfNotInList(gpig3.packageQuantity)) {
            validationErrors.add("packageQuantity3 value '" + gpig3.packageQuantity + MUST_BE_UNIQUE);
        }
        return validationErrors;
    }

    private boolean gtinIsValidFormat(String gtin) {
        boolean isValidFormat = true;
        if (!StringUtil.isBlankOrNull(gtin) && !StringUtil.isNumericString(gtin, 14)) {
            isValidFormat = false;
        }
        return isValidFormat;
    }

    private boolean hibccIsValidFormat(String hibcc) {
        boolean isValidFormat = true;
        if (!StringUtil.isBlankOrNull(hibcc)) {
            Character firstChar = hibcc.charAt(0);
            if ((!Character.isAlphabetic(firstChar)) || (!Character.isUpperCase(firstChar))) {
                isValidFormat = false;
            }
        }
        return isValidFormat;
    }

    private void validateGroupData(PackagingInputGroup gpig, int group, PackagingWorksheetRecordValidationResult result) {
        if (!allPackagingFieldsAreEmpty(gpig)) {

            if (hasGtin(gpig) && (!StringUtil.isEmptyOrNull(gpig.gtin)) && (!gtinIsValidFormat(gpig.gtin))) {
                result.validationErrors.add(String.format("gtin%d (%14.14s) must be a 14 digit numeric string.", group, gpig.gtin));
            }
            if (hasHibcc(gpig) && (!StringUtil.isEmptyOrNull(gpig.hibcc)) && (!hibccIsValidFormat(gpig.hibcc))) {
                result.validationErrors.add(String.format("hibcc%d (%14.14s) must start with an uppercase letter.", group, gpig.hibcc));
            }
            if (!gudidIdentifierTypeIsValid(gpig)) {
                result.validationErrors.add(String.format("Invalid gudidIdentiferType%d value (%s).", group, gpig.gudidIdentifierType));
            }

            if (!packageUnitIsValid(gpig)) {
                if (!StringUtil.isEmptyOrNull(gpig.packageUnit)) {
                    result.validationErrors.add(String.format("Invalid packageUnit%d value (%s).", group, gpig.packageUnit));
                } else {
                    result.validationErrors.add(String.format("packageUnit%d must be specified.", group));
                }
            }

            if (!packageQuantityIsValid(gpig)) {
                if (!StringUtil.isEmptyOrNull(gpig.packageQuantity)) {
                    result.validationErrors.add(String.format("Invalid packageQuantity%d value (%s).", group, gpig.packageQuantity));
                } else {
                    result.validationErrors.add(String.format("packageQuantity%d must be specified.", group));
                }
            }
        }
    }

    private boolean allPackagingFieldsAreEmpty(PackagingInputGroup gpig) {
        return ((gpig != null) && (StringUtil.isEmptyOrNull(gpig.gtin)) &&
                (StringUtil.isEmptyOrNull(gpig.hibcc)) &&
                (StringUtil.isEmptyOrNull(gpig.gudidIdentifierType)) &&
                (StringUtil.isEmptyOrNull(gpig.packageUnit)) &&
                (StringUtil.isEmptyOrNull(gpig.packageQuantity)));
    }

    private boolean hasGtin(PackagingInputGroup gpig) {
        return ((gpig != null) && (gpig.gtin != null));
    }
    private boolean hasHibcc(PackagingInputGroup gpig) {
        return ((gpig != null) && (gpig.hibcc != null));
    }

    private boolean gudidIdentifierTypeIsValid(PackagingInputGroup gpig) {
        if ((gpig != null) && (!StringUtil.isEmptyOrNull(gpig.gudidIdentifierType)) && (gudidIdentifierTypeList.contains(gpig.gudidIdentifierType))) {
            return true;
        } else {
            return ((gpig != null) && (StringUtil.isEmptyOrNull(gpig.gudidIdentifierType)));
        }
    }

    private boolean packageUnitIsValid(PackagingInputGroup gpig) {
        return ((gpig != null) && (!StringUtil.isEmptyOrNull(gpig.packageUnit)) && (packageUnitList.contains(gpig.packageUnit)));
    }

    private boolean packageQuantityIsValid(PackagingInputGroup gpig) {
        return ((gpig != null) && (!StringUtil.isEmptyOrNull(gpig.packageQuantity)) && isLongValue(gpig.packageQuantity));
    }

    private boolean isLongValue(String val) {
        try {
            Long.parseLong(val);
            return true;
        } catch (NumberFormatException nfe) {
            return false;
        }
    }

    private Long getLongValue(String val) {
        try {
            return Long.parseLong(val);
        } catch (NumberFormatException nfe) {
            return null;
        }
    }

    private void loadLookupTables() {
        if (!lookupTablesAreLoaded) {
            gudidIdentifierTypeList = microservice.getGudidIdentifierTypeList();
            netContentTextList = microservice.getNetContentTextList();

            List<PackageUnit> pkgUnitList = microservice.getPackageUnitList();
            packageUnitList = new ArrayList<>();
            pkgUnitList.forEach(pu -> {
                packageUnitList.add(pu.ansiPackUnit);
            });
            lookupTablesAreLoaded = true;
        }
    }

    private boolean evenlyDivisible(Long left, Long right) {
        return ((right != 0) && ((left % right) == 0));
    }
}
