package logicole.servers.abi.business.barcodes.hibcc;

import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.datamodels.abi.EBarcodeType;
import logicole.common.servers.business.BaseManager;
import logicole.common.general.util.EDateFormat;

import javax.enterprise.context.ApplicationScoped;
import java.text.ParseException;
import java.util.Date;

@ApplicationScoped
public class HibccBarcodeParser extends BaseManager {
    private static final String DATA_DELIMITER_REGEX = "/";

    private static final String LOT_FLAG = "$";
    private static final String DATE_LOT_FLAG = "$$";
    private static final String SERIAL_FLAG = "$+";
    private static final String DATE_SERIAL_FLAG = "$$+";

    private final EDateFormat MMYY_FORMAT = EDateFormat.MMYY_FORMAT;
    private final EDateFormat MMDDYY_FORMAT = EDateFormat.MMDDYY_FORMAT;
    private final EDateFormat YYMMDD_FORMAT = EDateFormat.X12_6DIGIT;
    private final EDateFormat YYMMDDHH_FORMAT = EDateFormat.YYMMDDHH_FORMAT;
    private final EDateFormat YYDDD_FORMAT = EDateFormat.YYDDD_FORMAT;
    private final EDateFormat YYDDDHH_FORMAT = EDateFormat.YYDDDHH_FORMAT;
    private final EDateFormat YYYYMMDD_FORMAT = EDateFormat.X12_8DIGIT;

    private static final String CHECK_CHARACTER_MAP = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-. $/+%";


    public BarcodeInformation parse(String barcodeString) {
        BarcodeInformation bi = new BarcodeInformation();
        bi.originalString = barcodeString;
        parse(bi);

        if (!bi.parseErrors.isEmpty()) {
            bi.barcodeType = EBarcodeType.Invalid;
        }

        Character checkCharacter = getCheckCharacter(bi);
        if ((bi.barcodeType != EBarcodeType.Invalid) &&
                (bi.originalString.startsWith("+")) &&
                (checkCharacter != null)) {
            validateCheckDigit(bi);
        }
        if ((bi.barcodes != null) && (!bi.barcodes.isEmpty())) {
            bi.hasBarcodes = true;
        }
        bi.parsedSuccessfully = (bi.barcodeType != EBarcodeType.Invalid);
        return bi;
    }

    private void parse(BarcodeInformation bi) {
        String workingBarcode = null;
        bi.barcodeType = EBarcodeType.HibccPrimary;
        if (bi.originalString == null) {
            bi.barcodeType = EBarcodeType.Invalid;
            bi.parseErrors.add("HIBCC Barcode String cannot be null.");
        }

        if (bi.barcodeType != EBarcodeType.Invalid) {
            workingBarcode = bi.originalString.trim();
            char supplierLabelingFlag = workingBarcode.charAt(0);
            if (supplierLabelingFlag == '+') {
                workingBarcode = workingBarcode.substring(1);
            }
        }

        if (bi.barcodeType != EBarcodeType.Invalid) {
            if (isCombinedBarcode(workingBarcode)) {
                bi.barcodeType = EBarcodeType.HibccCombined;
                parseCombined(workingBarcode, bi);
            } else if (isPrimaryBarcode(workingBarcode)) {
                bi.barcodeType = EBarcodeType.HibccPrimary;
                parsePrimary(workingBarcode, bi);
            } else if (isSecondaryBarcode(workingBarcode)) {
                bi.barcodeType = EBarcodeType.HibccSecondary;
                parseSecondary(workingBarcode, bi);
            } else {
                bi.barcodeType = EBarcodeType.Invalid;
                bi.parseErrors.add("Could not identify barcode '" + workingBarcode + "' as a Primary, Secondary, or Combined Barcode.");
            }
        }
    }

    private boolean isCombinedBarcode(String barcodeString) {
        boolean isCombined = false;
        // knock off last two characters, which could be a link char and check char for 
        // a secondary barcode - either of which could be a '/' character, which
        // also identifies a combined barcode.
        if (barcodeString != null) {
            String tempString = barcodeString.substring(0, barcodeString.length() - 2);
            String[] parts = tempString.split(DATA_DELIMITER_REGEX);
            if (parts.length > 1) {
                isCombined = true;
            }
        }
        return isCombined;
    }

    private boolean isPrimaryBarcode(String barcodeString) {
        boolean isPrimary = false;
        if (barcodeString != null) {
            isPrimary = Character.isAlphabetic(barcodeString.charAt(0));
        }
        return isPrimary;
    }

    private boolean isSecondaryBarcode(String barcodeString) {
        boolean isSecondary = false;
        if (barcodeString != null) {
            isSecondary = !Character.isAlphabetic(barcodeString.charAt(0));
        }
        return isSecondary;
    }

    private void parseCombined(String barcodeString, BarcodeInformation bi) {
        if (barcodeString != null) {
            String tempString = barcodeString.substring(0, barcodeString.length() - 2);
            String[] parts = tempString.split(DATA_DELIMITER_REGEX);
            if (parts.length > 1) {
                addBarcodeAttribute(bi, HibccAttributes.CHECK_CHARACTER, barcodeString.charAt(barcodeString.length() - 1));
                parts[parts.length - 1] = parts[parts.length - 1] + barcodeString.charAt(barcodeString.length() - 2);
                if (isPrimaryBarcode(parts[0])) {
                    parseCombinedPrimary(parts[0], bi);
                } else {
                    parseCombinedSecondary(parts[0], bi);
                }
                for (int i = 1; i < parts.length; i++) {
                    parseCombinedSecondary(parts[i], bi);
                }
            }
        }
    }

    private void parsePrimary(String barcodeString, BarcodeInformation bi) {
        parsePrimary(barcodeString, bi, false);
    }

    private void parseCombinedPrimary(String barcodeString, BarcodeInformation bi) {
        parsePrimary(barcodeString, bi, true);
    }

    private void parsePrimary(String barcodeString, BarcodeInformation bi, boolean partOfCombined) {
        if (barcodeString != null) {
            addBarcodeAttribute(bi, HibccAttributes.LABELER_IDENTIFICATION_CODE, barcodeString.substring(0, 4));
            if (partOfCombined) {
                addBarcodeAttribute(bi, HibccAttributes.UNIT_OF_MEASURE_ID, barcodeString.charAt(barcodeString.length() - 1));
                addBarcodeAttribute(bi, HibccAttributes.PRODUCT_CATALOG_NUMBER, barcodeString.substring(4, barcodeString.length() - 1));
            } else {
                addBarcodeAttribute(bi, HibccAttributes.UNIT_OF_MEASURE_ID, barcodeString.charAt(barcodeString.length() - 2));
                addBarcodeAttribute(bi, HibccAttributes.CHECK_CHARACTER, barcodeString.charAt(barcodeString.length() - 1));
                addBarcodeAttribute(bi, HibccAttributes.PRODUCT_CATALOG_NUMBER, barcodeString.substring(4, barcodeString.length() - 2));
            }
            String universalProductNumber =
                    getBarcodeAttribute(bi, HibccAttributes.LABELER_IDENTIFICATION_CODE).toString() +
                            getBarcodeAttribute(bi, HibccAttributes.PRODUCT_CATALOG_NUMBER).toString() +
                            getBarcodeAttribute(bi, HibccAttributes.UNIT_OF_MEASURE_ID).toString();
            addBarcodeAttribute(bi, HibccAttributes.UNIVERSAL_PRODUCT_NUMBER, universalProductNumber);
            bi.barcodes.add(universalProductNumber);
        }
    }

    private void parseSecondary(String barcodeString, BarcodeInformation bi) {
        parseSecondary(barcodeString, bi, false);
    }

    private void parseCombinedSecondary(String barcodeString, BarcodeInformation bi) {
        parseSecondary(barcodeString, bi, true);
    }

    private void parseSecondary(String barcodeString, BarcodeInformation bi, boolean partOfCombined) {
        if (barcodeString != null) {
            String workString = barcodeString;
            if (!partOfCombined) {
                addBarcodeAttribute(bi, HibccAttributes.LINK_CHARACTER, workString.charAt(workString.length() - 2));
                addBarcodeAttribute(bi, HibccAttributes.CHECK_CHARACTER, workString.charAt(workString.length() - 1));
                workString = workString.substring(0, workString.length() - 2);
            }
            char dateFormat = ' ';
            try {
                if (workString.startsWith(DATE_SERIAL_FLAG)) {
                    dateFormat = workString.charAt(DATE_SERIAL_FLAG.length());
                    parseDateSerialField(dateFormat, workString.substring(3), bi);
                } else if (workString.startsWith(SERIAL_FLAG)) {
                    parseDateSerialField('*', workString.substring(2), bi);
                } else if (workString.startsWith(DATE_LOT_FLAG)) {
                    dateFormat = workString.charAt(DATE_LOT_FLAG.length());
                    parseDateLotField(dateFormat, workString.substring(2), bi);
                } else if (workString.startsWith(LOT_FLAG)) {
                    parseDateLotField('*', workString.substring(1), bi);
                } else {
                    parseSupplementalData(workString, bi);
                }
            } catch (StringIndexOutOfBoundsException sioobe) {
                bi.barcodeType = EBarcodeType.Invalid;
                bi.parseErrors.add("Error trying to parse HIBCC Secondary Barcode '" + workString + "'.");
            }
        }
    }

    private void parseDateSerialField(char dateFormatCode, String workString, BarcodeInformation bi) {
        String serialNumberString = null;
        EDateFormat dateFormat = null;
        boolean trimCodeCharacter = false;
        switch (dateFormatCode) {
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
                if ((dateFormatCode != '0') && (dateFormatCode != '1')) {
                    trimCodeCharacter = true;
                }
                dateFormat = getDateFormat(dateFormatCode);
                break;
            case '7':
            case '*':
                dateFormat = null;
                if (dateFormatCode == '7') {
                    serialNumberString = workString.substring(1);
                } else {
                    serialNumberString = workString;
                }
                break;
            default:
                bi.parseErrors.add("Invalid Date Format Code: " + dateFormatCode);
                bi.barcodeType = EBarcodeType.Invalid;
                break;
        }
        if (dateFormat != null) {
            if (trimCodeCharacter) {
                workString = workString.substring(1);
            }
            serialNumberString = parseExpiryDateReturnRemaining(workString, dateFormat, bi);
        }
        addBarcodeAttribute(bi, HibccAttributes.SERIAL_NUMBER, serialNumberString);
    }

    private void parseDateLotField(char dateFormatCode, String workString, BarcodeInformation bi) {
        String lotNumberString = null;
        EDateFormat dateFormat = null;
        boolean trimCodeCharacter = false;
        switch (dateFormatCode) {
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
                if ((dateFormatCode != '0') && (dateFormatCode != '1')) {
                    trimCodeCharacter = true;
                }
                dateFormat = getDateFormat(dateFormatCode);
                break;
            case '7':
            case '*':
                dateFormat = null;
                if (dateFormatCode == '7') {
                    lotNumberString = workString.substring(1);
                } else {
                    lotNumberString = workString;
                }
                break;
            default:
                bi.parseErrors.add("Invalid Date Format Code: " + dateFormatCode);
                bi.barcodeType = EBarcodeType.Invalid;
                break;
        }
        if (dateFormat != null) {
            if (trimCodeCharacter) {
                workString = workString.substring(1);
            }
            lotNumberString = parseExpiryDateReturnRemaining(workString, dateFormat, bi);
        }
        bi.lotNumber = lotNumberString;
    }

    private EDateFormat getDateFormat(char dateFormatCode) {
        EDateFormat dateFormat = null;
        switch (dateFormatCode) {
            case '0':
            case '1':
                dateFormat = MMYY_FORMAT;
                break;
            case '2':
                dateFormat = MMDDYY_FORMAT;
                break;
            case '3':
                dateFormat = YYMMDD_FORMAT;
                break;
            case '4':
                dateFormat = YYMMDDHH_FORMAT;
                break;
            case '5':
                dateFormat = YYDDD_FORMAT;
                break;
            case '6':
                dateFormat = YYDDDHH_FORMAT;
                break;
            default:
                dateFormat = null;
                break;
        }
        return dateFormat;
    }

    private String parseExpiryDateReturnRemaining(String workString, EDateFormat dateFormat, BarcodeInformation bi) {
        String remainingValue = null;
       // int patternLength = dateFormat.toPattern().length();
        int patternLength = dateFormat.formatString.length();
        String expiryDateField = workString.substring(0, patternLength);
        addBarcodeAttribute(bi, HibccAttributes.EXPIRY_DATE_FIELD, expiryDateField);
        try {
            bi.expirationDate = dateFormat.parse(expiryDateField);
        } catch (ParseException e) {
            bi.parseErrors.add("Value '" + expiryDateField + "' not specified in date format '" + dateFormat.formatString + "'");
            bi.barcodeType = EBarcodeType.Invalid;
        }
        remainingValue = workString.substring(patternLength);
        return remainingValue;
    }

    private void parseSupplementalData(String workString, BarcodeInformation bi) {
        if (workString != null) {
            String fieldCode1 = Character.toString(workString.charAt(0));
            String fieldCode3 = workString.substring(0, 3);
            boolean processedField = false;

            switch (fieldCode1) {
                case "S":
                    parseSerialNumberWhenLotNumberUsed(workString.substring(1), bi);
                    processedField = true;
                    break;
                case "Q":
                    parseQuantity(workString.substring(1), bi);
                    processedField = true;
                    break;
                default:
                    break;
            }

            if (!processedField) {
                switch (fieldCode3) {
                    case "14D":
                        parseExpiryDateYYYMMDD(workString.substring(3), bi);
                        processedField = true;
                        break;
                    case "16D":
                        parseDateOfManufacture(workString.substring(3), bi);
                        processedField = true;
                        break;
                }
            }

            if (!processedField) {
                // this should be an expiry date in YYJJJ format
                EDateFormat dateFormat = YYDDD_FORMAT;
                parseExpiryDateReturnRemaining(workString, dateFormat, bi);
            }
        }
    }

    private void parseSerialNumberWhenLotNumberUsed(String workString, BarcodeInformation bi) {
        bi.barcodeAttributes.put(HibccAttributes.SERIAL_NUMBER, workString);
    }

    private void parseQuantity(String workString, BarcodeInformation bi) {
        bi.quantity = workString;
    }

    private void parseExpiryDateYYYMMDD(String workString, BarcodeInformation bi) {
        parseExpiryDateReturnRemaining(workString, YYYYMMDD_FORMAT, bi);
    }

    private synchronized Date parseDate(String dateString) throws ParseException {
        return YYYYMMDD_FORMAT.parse(dateString);
    }

    private void parseDateOfManufacture(String workString, BarcodeInformation bi) {
        String productionDateField = workString;
        bi.barcodeAttributes.put(HibccAttributes.DATE_OF_MANUFACTURER_FIELD, productionDateField);
        try {
            bi.productionDate = parseDate(productionDateField);
        } catch (ParseException e) {
            bi.parseErrors.add("Value '" + productionDateField + "' not specified in date format '" + YYYYMMDD_FORMAT.formatString + "'");
            bi.barcodeType = EBarcodeType.Invalid;
        }

    }

    private void validateCheckDigit(BarcodeInformation bi) {
        if (bi == null) {
            return;
        }
        String barcodeString = bi.originalString;
        if ((barcodeString == null) || (!barcodeString.startsWith("+"))) {
            return;
        }

        Character checkCharacter = getCheckCharacter(bi);
        if (checkCharacter == null) {
            return;
        }
        if (barcodeString.endsWith(Character.toString(checkCharacter))) {
            barcodeString = barcodeString.substring(0, barcodeString.length() - 1);
        }

        Character linkCharacter = (Character) bi.barcodeAttributes.get(HibccAttributes.LINK_CHARACTER);
        if (linkCharacter != null) {
            if (barcodeString.endsWith(Character.toString(linkCharacter))) {
                barcodeString = barcodeString.substring(0, barcodeString.length() - 1);
            }
        }

        int sum = 0;
        for (Character c : barcodeString.toCharArray()) {
            int pos = CHECK_CHARACTER_MAP.indexOf(c);
            if (pos >= 0) {
                sum += pos;
            } else {
                bi.parseErrors.add("Invalid character '" +
                        c + "' in Barcode String '" +
                        barcodeString + "' during checksum validation.");
                bi.barcodeType = EBarcodeType.Invalid;
                break;
            }
        }
        if (bi.barcodeType != EBarcodeType.Invalid) {
            int checkVal = sum % 43;
            char checkChar = CHECK_CHARACTER_MAP.charAt(checkVal);
            bi.checksumVerified = (checkChar == checkCharacter);
        }
    }

    private Character getCheckCharacter(BarcodeInformation bi) {
        return (Character) getBarcodeAttribute(bi, HibccAttributes.CHECK_CHARACTER);
    }

    private Object addBarcodeAttribute(BarcodeInformation bi, String name, Object value) {
        Object returnVal = null;
        if (bi != null) {
            bi.barcodeAttributes.put(name, value);
            returnVal = value;
        }
        return returnVal;
    }

    private Object getBarcodeAttribute(BarcodeInformation bi, String name) {
        Object value = null;
        if (bi != null) {
            value = bi.barcodeAttributes.get(name);
        }
        return value;
    }
}
