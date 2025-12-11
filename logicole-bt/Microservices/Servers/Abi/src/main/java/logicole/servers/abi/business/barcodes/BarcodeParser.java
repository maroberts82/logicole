package logicole.servers.abi.business.barcodes;

import logicole.common.datamodels.abi.AbiBarcodeInformation;
import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.barcodes.gs1.Gs1BarcodeParser;
import logicole.servers.abi.business.barcodes.hibcc.HibccBarcodeParser;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@ApplicationScoped
public class BarcodeParser extends BaseManager {

    @Inject
    private Gs1BarcodeParser gs1BarcodeParser;
    @Inject
    private HibccBarcodeParser hibccBarcodeParser;


    private static final FixedLengthElementsLookup fixedLengthLookup;
    private static final VariableLengthElementsLookup varLengthLookup;

    private static final Character GS_CHARACTER = 0x1D;

    public BarcodeParser() {
    }

    static {
        fixedLengthLookup = new FixedLengthElementsLookup();
        varLengthLookup = new VariableLengthElementsLookup();
    }

    public static AbiBarcodeInformation parse(String barcodeString) throws ApplicationException {
        BarcodeParser parser = new BarcodeParser();
        return parser.internalParse(barcodeString);
    }

    public BarcodeInformation parseBarcode(String barcodeString) {
        String workString = Objects.requireNonNull(barcodeString);

        if (workString.startsWith("*")) {
            workString = workString.substring(1, workString.length());
        }
        if (workString.endsWith("*")) {
            workString = workString.substring(0, workString.length() - 1);
        }
        char firstChar = workString.charAt(0);
        if ((Character.isAlphabetic(firstChar)) || (firstChar == '+')) {
            return hibccBarcodeParser.parse(barcodeString);
        } else {
            return gs1BarcodeParser.parse(barcodeString);
        }

    }

    private AbiBarcodeInformation internalParse(String barcodeString) throws ApplicationException {

        AbiBarcodeInformation bi = new AbiBarcodeInformation();
        bi.originalString = barcodeString;

        if (StringUtil.isEmptyOrNull(barcodeString)) {
            bi.couldNotParseOriginalString = true;
            return bi;
        }

        barcodeString = barcodeString.trim();

        if (barcodeString.startsWith("*") && barcodeString.endsWith("*")) {
            barcodeString = barcodeString.substring(1, barcodeString.length() - 1);
            bi.barcodes.add(barcodeString);
            bi.hasBarcodes = true;
            bi.isCode39Barcode = true;

            validateCheckDigit(bi, barcodeString);
            return bi;
        }

        if ((barcodeString.toUpperCase(Locale.ENGLISH).startsWith("]C1"))
                || (barcodeString.toLowerCase(Locale.ENGLISH).startsWith("]e0"))
                || (barcodeString.toLowerCase(Locale.ENGLISH).startsWith("]d2"))
                || (barcodeString.toUpperCase(Locale.ENGLISH).startsWith("]Q3"))) {
            barcodeString = barcodeString.substring(3);
        }

        validateCheckDigit(bi, barcodeString);
        int idx = 0;
        while (barcodeString.substring(idx).length() > 0) {
            if ((idx + 2) > barcodeString.length()) {
                break;
            }
            String applicationIdentifier = barcodeString.substring(idx, idx + 2);
            if (BarcodeParser.fixedLengthLookup.containsAppId(applicationIdentifier)) {
                int length = BarcodeParser.fixedLengthLookup.getLengthForAppId(applicationIdentifier);
                idx += 2;
                int endIndex = idx + length;
                if (endIndex > barcodeString.length()) {
                    bi.unhandled.add(barcodeString.substring(idx) + ": Could not parse value with application identifier '" +
                            applicationIdentifier + "'");
                    idx = barcodeString.length() + 1;
                } else {
                    String value = barcodeString.substring(idx, endIndex);
                    idx += value.length();
                    bi.setValue(applicationIdentifier, value);
                }
            } else if (varLengthLookup.containsAppId(applicationIdentifier)) {
                int minLength = BarcodeParser.varLengthLookup.getMinLengthForAppId(applicationIdentifier);
                int maxLength = BarcodeParser.varLengthLookup.getMaxLengthForAppId(applicationIdentifier);
                idx += 2;
                String value = this.readToGroupSeparator(barcodeString.substring(idx), minLength, maxLength);
                if (value == null) {
                    String message = barcodeString.substring(idx) + ": Value for application identifier '" + applicationIdentifier
                            + "' does not have a length between " + minLength + " and " + maxLength
                            + " characters, or a separator was not found.";
                    bi.unhandled.add(message);
                    break;
                }
                idx += value.length() + 1;
                bi.setValue(applicationIdentifier, value);
            } else {
                String value = this.readToGroupSeparator(barcodeString.substring(idx), 1, Integer.MAX_VALUE);
                if (value != null) {
                    idx += value.length() + 1;
                }
                bi.unhandled.add(value + ": Could not find Application Identifier '" + applicationIdentifier + "'.");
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

    private String readToGroupSeparator(String string, int minLength, int maxLength) {
        String value;
        int idx = 0;
        while (idx < string.length()) {
            char ch = string.charAt(idx);
            if ((ch == BarcodeParser.GS_CHARACTER) || (Character.isWhitespace(ch))) {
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

    private List<String> buildBarcodes(String gtin14) {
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

    private void checkForGtin14(AbiBarcodeInformation bi, String barcodeString) {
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

    private void validateCheckDigit(AbiBarcodeInformation bi, String barcodeString) throws BarcodeException {

        if (StringUtil.isBlankOrNull(barcodeString)) {
            return;
        }

        int barcodeLength = barcodeString.length();
        if ((barcodeLength < 12) || (barcodeLength > 13)) {
            return;
        }

        for (int i = 0; i < barcodeLength; i++) {
            if (!Character.isDigit(barcodeString.charAt(i))) {
                throw new BarcodeException("Specified barcodes must contain all digits.");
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
            bi.checkDigitVerified = true;
            if (barcodeLength == 12) {
                bi.isUpcBarcode = true;
            } else {
                bi.isEanBarcode = true;
            }
        }
    }
}
