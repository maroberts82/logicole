package logicole.servers.abi.business.barcodes.gs1;

import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.datamodels.abi.EBarcodeType;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.barcodes.FixedLengthElementsLookup;
import logicole.servers.abi.business.barcodes.VariableLengthElementsLookup;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class Gs1BarcodeParser extends BaseManager {

    private static final FixedLengthElementsLookup fixedLengthLookup;
    private static final VariableLengthElementsLookup varLengthLookup;

    private static final Character GS_CHARACTER = 0x1D;

    public Gs1BarcodeParser() {

    }

    static {
        fixedLengthLookup = new FixedLengthElementsLookup();
        varLengthLookup = new VariableLengthElementsLookup();
    }

    public BarcodeInformation parse(String barcodeString) {
        Gs1BarcodeParser parser = new Gs1BarcodeParser();
        return parser.internalParse(barcodeString);
    }

    protected BarcodeInformation internalParse(String barcodeString) {

        BarcodeInformation bi = new BarcodeInformation();
        bi.originalString = barcodeString;

        if (StringUtil.isEmptyOrNull(barcodeString)) {
            bi.parsedSuccessfully = false;
            bi.barcodeType = EBarcodeType.Invalid;
            return bi;
        }
        bi.barcodeType = EBarcodeType.Gs1Barcode;

        barcodeString = barcodeString.trim();

        //•Update parser to handle Code 39 Barcodes.◦has leading and trailing asterisk ('*')
        //◦if barcode string is Code 39 type, remove leading and trailing asterisk and return inner string as a barcode, otherwise continue with existing parsing algorithm
        if (barcodeString.startsWith("*") && barcodeString.endsWith("*")) {
            barcodeString = barcodeString.substring(1, barcodeString.length() - 1);
            bi.barcodes.add(barcodeString);
            bi.hasBarcodes = true;
            bi.barcodeType = EBarcodeType.Gs1Code39Barcode;
            validateCheckDigit(bi, barcodeString);
            return bi;
        }

        String lowercaseBarcode = StringUtil.safeToLowercase(barcodeString);
        if ((lowercaseBarcode.startsWith("]c1"))
                || (lowercaseBarcode.startsWith("]e0"))
                || (lowercaseBarcode.startsWith("]d2"))
                || (lowercaseBarcode.startsWith("]q3"))) {
            barcodeString = barcodeString.substring(3);
        }

        validateCheckDigit(bi, barcodeString);
        int idx = 0;
        while (barcodeString.substring(idx).length() > 0) {
            if ((idx + 2) > barcodeString.length()) {
                break;
            }
            String applicationIdentifier = barcodeString.substring(idx, idx + 2);
            if (Gs1BarcodeParser.fixedLengthLookup.containsAppId(applicationIdentifier)) {
                int length = Gs1BarcodeParser.fixedLengthLookup.getLengthForAppId(applicationIdentifier);
                idx += 2;
                int endIndex = idx + length;
                if (endIndex > barcodeString.length()) {
                    bi.parseErrors.add(barcodeString.substring(idx)
                            + ": Could not parse value with application identifier '" + applicationIdentifier + "'");
                    bi.parsedSuccessfully = false;
                    bi.barcodeType = EBarcodeType.Invalid;
                    idx = barcodeString.length() + 1;
                } else {
                    String value = barcodeString.substring(idx, endIndex);
                    idx += value.length();
                    setValue(bi, applicationIdentifier, value);
                }
            } else if (this.varLengthLookup.containsAppId(applicationIdentifier)) {
                int minLength = Gs1BarcodeParser.varLengthLookup.getMinLengthForAppId(applicationIdentifier);
                int maxLength = Gs1BarcodeParser.varLengthLookup.getMaxLengthForAppId(applicationIdentifier);
                idx += 2;
                String value = this.readToGroupSeparator(barcodeString.substring(idx), minLength, maxLength);
                if (value == null) {
                    String message = barcodeString.substring(idx) + ": Value for application identifier '"
                            + applicationIdentifier + "' does not have a length between " + minLength + " and "
                            + maxLength + " characters, or a separator was not found.";
                    bi.parseErrors.add(message);
                    bi.parsedSuccessfully = false;
                    bi.barcodeType = EBarcodeType.Invalid;
                    break;
                }
                idx += value.length() + 1;
                setValue(bi, applicationIdentifier, value);
            } else {
                String value = this.readToGroupSeparator(barcodeString.substring(idx), 1, Integer.MAX_VALUE);
                idx += value.length() + 1;
                bi.parseErrors.add(value + ": Could not find Application Identifier '" + applicationIdentifier + "'.");
                bi.parsedSuccessfully = false;
                bi.barcodeType = EBarcodeType.Invalid;
            }
            if (idx > barcodeString.length()) {
                break;
            }
        }
        checkForGtin14(bi, barcodeString);
        List<String> barcodes = this.buildBarcodes(bi.gtin14);
        bi.barcodes.addAll(barcodes);
        if (!bi.barcodes.isEmpty()) {
            bi.hasBarcodes = true;
        }
        return bi;
    }

    protected String readToGroupSeparator(String string, int minLength, int maxLength) {
        String value = null;
        int idx = 0;
        while (idx < string.length()) {
            char ch = string.charAt(idx);
            if ((ch == Gs1BarcodeParser.GS_CHARACTER) || (Character.isWhitespace(ch))) {
                break;
            }
            idx++;
        }
        value = string.substring(0, idx);
        if ((value.length() < minLength) || (value.length() > maxLength)) {
            value = null;
        }
        return value;
    }

    protected List<String> buildBarcodes(String gtin14) {
        ArrayList<String> barcodes = new ArrayList<>();
        if (gtin14 != null) {
            barcodes.add(gtin14);
            if (gtin14.startsWith("00")) {
                String upc = gtin14.substring(2);
                barcodes.add(upc);
                String upcNoPrefixOrCheckDigit = upc.substring(1, upc.length() - 1);
                barcodes.add(upcNoPrefixOrCheckDigit);
            } else if (gtin14.startsWith("0")) {
                String ean = gtin14.substring(1);
                barcodes.add(ean);
            }
        }
        return barcodes;
    }

    protected void checkForGtin14(BarcodeInformation bi, String barcodeString) {
        if (barcodeString.length() == 12) {
            bi.gtin14 = "00" + barcodeString;
        } else if (barcodeString.length() == 13) {
            bi.gtin14 = "0" + barcodeString;
        } else if (barcodeString.length() == 14) {
            bi.gtin14 = barcodeString;
        }

        if (!StringUtil.isEmptyOrNull(bi.gtin14)) {
            bi.hasGtin14 = true;
        }
    }

    protected void validateCheckDigit(BarcodeInformation bi, String barcodeString) {

        // UPC (12 characters) Algorithm (from check digit article on WikiPedia)
        // 1. Add the  digits in the odd-numbered positions (first, third, fifth, etc.) together and multiply by 3.
        // 2. Add the digits (up to but not including the check digit) in the even-numbered positions (second, fourth, sixth, etc.) to the result.
        // 3. Take the remainder of the result divided by 10 (modulo operation) and if not 0, subtract this from 10 to derive the check digit.

        // EAN (13 characters) Algorithm (from check digit article on WikiPedia)
        // 1. sum each of the odd position numbers and multiply by 3
        // 2. sum the even position numbers and add to the result.
        // 3. subtract the final digit of the result from 10 to calculate the check digit (or left as-is if already 0).

        // simple algorithm from GS1 (gs1.org/how-calculate-check-digit-manually
        // - remove the check digit from the string
        // - multiply each odd position by 3 and even position by 1 and sum the results
        // - subtract the sum from nearest equal or higher multiple of 10 to get the check digit

        if (StringUtil.isBlankOrNull(barcodeString)) {
            return;
        }

        int barcodeLength = barcodeString.length();
        if ((barcodeLength < 12) || (barcodeLength > 13)) {
            return;
        }

        for (int i = 0; i < barcodeLength; i++) {
            if (!Character.isDigit(barcodeString.charAt(i))) {
                bi.parseErrors.add("Specified barcode must contain all digits.");
                bi.checksumVerified = false;
                bi.parsedSuccessfully = false;
                bi.barcodeType = EBarcodeType.Invalid;
                return;
            }
        }
        String checkDigitStr = barcodeString.substring(barcodeLength - 1, barcodeLength);
        String barcodeSubstring = barcodeString.substring(0, barcodeLength - 2);
        int checkDigit = Integer.parseInt(checkDigitStr);
        int sum = 0;

        for (int i = 0; i < barcodeSubstring.length(); i++) {
            int digit = Integer.parseInt(barcodeSubstring.substring(i, i + 1));
            if ((i % 2) == 0) {
                sum += (digit * 3);
            } else {
                sum += digit;
            }
        }
        int remainder = (sum % 10);
        int calculatedCheckDigit = 0;
        if (remainder != 0) {
            calculatedCheckDigit = 10 - remainder;
        }

        if (calculatedCheckDigit == checkDigit) {
            bi.checksumVerified = true;
            if (barcodeLength == 12) {
                bi.barcodeType = EBarcodeType.Gs1UpcBarcode;
            } else if (barcodeLength == 13) {
                bi.barcodeType = EBarcodeType.Gs1EanBarcode;
            }
        }
    }

    public void setValue(BarcodeInformation bi, String applicationIdentifier, String value) {
        switch (applicationIdentifier) {
            case "01":
                bi.gtin14 = value;
                break;
            case "10":
                bi.lotNumber = value;
                break;
            case "11":
                bi.productionDate = this.convertGS1Date(value);
                break;
            case "12":
                bi.barcodeAttributes.put(Gs1Attributes.DUE_DATE, this.convertGS1Date(value));
                break;
            case "13":
                bi.barcodeAttributes.put(Gs1Attributes.PACKAGING_DATE, this.convertGS1Date(value));
                break;
            case "15":
                bi.barcodeAttributes.put(Gs1Attributes.BEST_BEFORE_DATE, this.convertGS1Date(value));
                break;
            case "16":
                bi.barcodeAttributes.put(Gs1Attributes.SELL_BY_DATE, this.convertGS1Date(value));
                break;
            case "17":
                bi.expirationDate = this.convertGS1Date(value);
                break;
            case "20":
                bi.barcodeAttributes.put(Gs1Attributes.VERSION, value);
                break;
            case "30":
                bi.quantity = value;
                break;
            default:
                bi.unprocessed.put(applicationIdentifier, value);
                break;
        }
    }

    protected Date convertGS1Date(String value) {
        String yearStr = value.substring(0, 2);
        String monthStr = value.substring(2, 4);
        String dayStr = value.substring(4, 6);

        int year = Integer.parseInt(yearStr);
        int month = Integer.parseInt(monthStr) - 1;
        int day = Integer.parseInt(dayStr);
        int fullYear = getCentury(year) + year;

        if (day == 0) {
            day = DateUtil.getLastDayOfMonth(month, fullYear);
        }

        Calendar c = Calendar.getInstance();
        c.set(fullYear, month, day);
        return c.getTime();
    }


    public int getCentury(int year) {
        Calendar c = Calendar.getInstance();
        int currentFullYear = c.get(Calendar.YEAR);
        int currentYear = currentFullYear % 100;
        int century = currentFullYear - currentYear;

        int value = year - currentYear;
        if ((value >= 51) && (value <= 99)) {
            century -= 100;
        } else if ((value >= -50) && (value <= -99)) {
            century += 100;
        }
        return century;
    }
}
