package logicole.common.general.util.string;

import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ListUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.WordUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EmptyStackException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@ApplicationScoped
public class StringUtil {
    private static String isAlphaNumericRegEx = "^[A-Za-z0-9]+$";
    private static String stripNonAlphaCharRegEx = "[^A-Za-z0-9]";
    private static String stripLeadingZerosRegEx = "^0+(?!$)";
    private static Pattern isAlphaNumericPattern = Pattern.compile(isAlphaNumericRegEx);

    @Inject
    private ILogger logger;

    public static List<String> convertCsvToList(String csvString, EIncludeEmpty includeEmpty) {
        if (csvString == null) {
            return new ArrayList<>();
        }

        String[] split = csvString.split(",");
        List<String> results = null;
        if (includeEmpty == EIncludeEmpty.No) {
            results = Arrays.stream(split).filter(entry -> StringUtil.isBlankOrNull(entry) == false).collect(Collectors.toList());
        } else {
            results = Arrays.asList(split);
        }
        return results;
    }

    public static String convertListToCsv(List<String> stringList) {
        return stringList == null ? null : String.join(",", stringList);
    }

    public static List<String> convertSpaceDelimitedToList(String spaceDelimitedString) {
        List<String> results = new ArrayList<>();
        if (!StringUtil.isBlankOrNull(spaceDelimitedString)) {
            String[] split = StringUtils.split(spaceDelimitedString);
            results = Arrays.asList(split);
        }
        return results;
    }

    public static List<String> convertLinefeedDelimitedToList(String origString) {
        List<String> results = new ArrayList<>();
        if (!StringUtil.isBlankOrNull(origString)) {
            String cleanedString = StringUtil.convertCrlfToLf(origString);
            String[] split = StringUtils.split(cleanedString, "\n");
            for (int i = 0; i < split.length; i++) {
                if (!StringUtil.isBlankOrNull(split[i])) {
                    results.add(split[i].trim());
                }
            }
        }
        return results;
    }

    public static String trimNNCharactersFromEndOfString(String origString, int numberOfCharsToTrim) {
        String retVal = origString;
        if (origString != null && origString.length() >= numberOfCharsToTrim && numberOfCharsToTrim > 0) {
            retVal = origString.substring(0, origString.length() - numberOfCharsToTrim);
        }
        return retVal;
    }

    public static List<String> splitIntoTwoAfterFirstSpace(String spacedString) {
        List<String> results = new ArrayList<>();
        if (!StringUtil.isBlankOrNull(spacedString)) {
            String spacedStringTrimmed = spacedString.trim();
            String beforeSpace = StringUtils.substringBefore(spacedStringTrimmed, " ").trim();
            String afterSpace = StringUtils.substringAfter(spacedStringTrimmed, " ").trim();
            results.add(beforeSpace);
            if (!StringUtil.isBlankOrNull(afterSpace)) {
                results.add(afterSpace);
            }
        }
        return results;
    }

    public static List<String> trimEachEntryOfList(List<String> originalList) {
        List<String> results = null;
        if (!ListUtil.isEmpty(originalList)) {
            results = new ArrayList<>();
            for (String entry : originalList) {
                if (!StringUtil.isBlankOrNull(entry)) {
                    results.add(entry.trim());
                }
            }
        }
        return results;
    }

    public static String safeTrim(String originalString) {
        String retVal = null;
        if (!StringUtil.isBlankOrNull(originalString)) {
            retVal = originalString.trim();
        }
        return retVal;
    }

    public static boolean isEmptyOrNull(String val) {
        boolean isEmpty = false;

        if (val == null || val.isEmpty()) {
            isEmpty = true;
        }

        return isEmpty;
    }

    public static boolean isBlankOrNull(String val) {
        boolean isBlank = false;

        if (val == null || val.trim().length() == 0) {
            isBlank = true;
        }

        return isBlank;
    }

    public static String getFullNameInEmailFormat(String first, String last) {
        return first + " " + last;
    }

    public static String parseNameFromPkiDn(String pkiDn) {
        String fullName = null;
        if (!isBlankOrNull(pkiDn) && pkiDn.contains(".")) {
            String[] pkiDnSplit = pkiDn.split("\\.");
            String lastName = pkiDnSplit[0].replace("CN=", "").trim().toLowerCase();
            String firstName = pkiDnSplit[1].trim().toLowerCase();
            fullName = capitalize(String.format("%s, %s", lastName, firstName));
        }
        return fullName;
    }

    public static String capitalize(String originalString) {
        String capitalizedName = null;
        if (!isEmptyOrNull(originalString)) {
            String originalStringAllLowerCase = originalString.toLowerCase();
            capitalizedName = WordUtils.capitalize(originalStringAllLowerCase);
        }
        return capitalizedName;
    }

    public static String safeToUppercase(String str) {
        return (str != null) ? (str.toUpperCase(Locale.ENGLISH)) : str;
    }

    public static String safeToLowercase(String str) {
        return (str != null) ? (str.toLowerCase(Locale.ENGLISH)) : str;
    }

    public static String escapeRegExSpecialCharacters(String str) {
        String[] tokensToEscape = {
                "\\",
                "^",
                "$",
                ".",
                "|",
                "?",
                "*",
                "+",
                "(",
                ")",
                "[",
                "]",
                "{",
                "}",
                "/"
        };
        for (String token : tokensToEscape) {
            str = str.replace(token, "\\" + token);
        }
        return str;
    }

    public static boolean isNumericString(String value, int length) {
        boolean isValid = false;
        if (!StringUtil.isBlankOrNull(value) && value.length() == length) {
            isValid = true;
            for (char ch : value.toCharArray()) {
                if (!Character.isDigit(ch)) {
                    isValid = false;
                    break;
                }
            }
        }
        return isValid;
    }

    public static boolean isAlphanumericString(String value) {

        return value != null && value.chars().allMatch(Character::isLetterOrDigit);
    }

    public static String doubleQuote(String str) {
        String result = "";
        if (str != null) {
            result = escapeDoubleQuotes(str);
            result = "\"" + result + "\"";
        }
        return result;
    }

    public static String escapeDoubleQuotes(String str) {
        String result = "";
        if (str != null) {
            result = str.replaceAll("\"", "\"\"");
        }
        return result;
    }

    public static boolean isYesValue(String value) {
        boolean isYesValue = false;
        if (value != null) {
            String lval = StringUtil.safeToLowercase(value);
            isYesValue = ((lval.equals("yes")) || (lval.equals("y")));
        }
        return isYesValue;
    }

    public static <T extends Number> String replaceNullWithEmptyString(T val) {
        String result = "";
        if (val != null) {
            result = val.toString();
        }
        return result;
    }

    public static String truncate(String value, int length) {
        if (value != null && value.length() > length) {
            value = value.substring(0, length);
        }
        return value;
    }

    public static String replaceTabWithSpaces(String str) {
        String result = "";
        if (str != null) {
            result = str.replaceAll("\t", "   ");
        }
        return result;
    }

    public static String convertCrlfToLf(String str) {
        String result = "";
        if (str != null) {
            result = str.replaceAll("\r\n", "\n");
        }
        return result;
    }

    public static String toDisplayCase(String s) {
        final String ACTIONABLE_DELIMITERS = " '-/"; // these cause the character following to be capitalized
        StringBuilder sb = new StringBuilder(100);
        boolean capNext = true;
        for (char c : s.toCharArray()) {
            c = (capNext)
                    ? Character.toUpperCase(c)
                    : Character.toLowerCase(c);
            sb.append(c);
            capNext = (ACTIONABLE_DELIMITERS.indexOf((int) c) >= 0); // explicit cast not needed
        }
        return sb.toString();
    }

    public static String trimLeadingNumericZeros(String originalString) {
        String newString = originalString.replaceFirst("^0+(?!$)", "");
        if (newString.startsWith(".")) {
            newString = "0" + newString;
        }
        return newString;
    }

    public static String getExceptionText(Exception exception) {
        return getExceptionText(exception, true);
    }

    public static String getExceptionText(Exception exception, boolean includeStackTrace) {
        String exceptionText = "";
        if (exception != null) {
            StringBuilder sb = new StringBuilder(100);
            sb.append(exception.toString());
            sb.append(System.lineSeparator());
            if (includeStackTrace) {
                for (StackTraceElement ste : exception.getStackTrace()) {
                    sb.append(System.lineSeparator());
                    sb.append("\tat ").append(ste);
                }
                sb.append(System.lineSeparator());
            }

            Throwable cause = exception.getCause();
            while (cause != null) {
                sb.append(System.lineSeparator());
                sb.append(cause.toString());
                sb.append(System.lineSeparator());
                if (includeStackTrace) {
                    for (StackTraceElement ste : cause.getStackTrace()) {
                        sb.append(System.lineSeparator());
                        sb.append("\tat ").append(ste);
                    }
                    sb.append(System.lineSeparator());
                }
                cause = cause.getCause();
            }
            exceptionText = sb.toString();
        }
        return exceptionText;
    }

    public static int safeStringCompare(String str1, String str2) {
        return StringUtils.compare(str1, str2);
    }

    public static boolean safeEquals(String str1, String str2) {
        return StringUtils.equals(str1, str2);
    }

    public static boolean safeEqualsIgnoreCase(String str1, String str2) {
        return StringUtils.equalsIgnoreCase(str1, str2);
    }

    public static boolean doesStringContain(String src, String findMe, boolean isIgnoreCase) {
        boolean isFound = false;

        if (null != src && null != findMe) {
            if (isIgnoreCase) {
                isFound = src.toLowerCase().contains(findMe.toLowerCase());
            } else {
                isFound = src.contains(findMe);
            }
        }

        return isFound;
    }

    public static boolean foundInList(List<String> list, String searchAgainst, boolean isIgnoreCase) {
        boolean isFound = false;
        for (String listItem : list) {
            isFound = doesStringContain(searchAgainst, listItem, isIgnoreCase);
            if (isFound) {
                break;
            }
        }
        return isFound;
    }

    public static boolean stringContainsNumericChars(final String val) {
        boolean isFound = false;
        if (!StringUtil.isBlankOrNull(val) && val.matches(".*[0-9].*")) {
            isFound = true;
        }
        return isFound;
    }

    public static boolean stringEndsInSentencePunctuation(final String val) {
        boolean retVal = false;
        if (!StringUtil.isBlankOrNull(val) &&
                (val.endsWith(".") || val.endsWith("!") || val.endsWith("?"))) {
            retVal = true;
        }
        return retVal;
    }

    public static String safeRightPad(String s, int size, String fillChar) {
        if (StringUtil.isBlankOrNull(s)) {
            s = "";
        }

        return StringUtils.rightPad(s, size, fillChar);
    }

    public static String safeLeftPad(String s, int size, String fillChar) {
        if (StringUtil.isBlankOrNull(s)) {
            s = "";
        }

        return StringUtils.leftPad(s, size, fillChar);
    }

    public static String convertToTitleCaseIteratingChars(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder converted = new StringBuilder();

        boolean convertNext = true;
        for (char ch : text.toCharArray()) {
            if (Character.isSpaceChar(ch) || ch == '-') {
                convertNext = true;
            } else if (convertNext) {
                ch = Character.toTitleCase(ch);
                convertNext = false;
            } else {
                ch = Character.toLowerCase(ch);
            }
            converted.append(ch);
        }

        return converted.toString();
    }

    public static String stripLeadingZeros(String str) {
        String result = str;
        if (Objects.nonNull(str)) {
            result = str.replaceAll(stripLeadingZerosRegEx, "");
        }
        return result;
    }

    public static boolean isAlphaNumeric(String str) {
        boolean isAlphaNumeric = false;
        if (Objects.nonNull(str)) {
            Matcher m = isAlphaNumericPattern.matcher(str);
            isAlphaNumeric = m.matches();
        }
        return isAlphaNumeric;
    }

    public static String stripNonAlphaNumericCharacters(String str) {
        String result = str;
        if (Objects.nonNull(str)) {
            result = str.replaceAll(stripNonAlphaCharRegEx, "");
        }
        return result;
    }

    public static String stripLeadingZerosAndNonAlphaNumerics(String str) {
        String result = str;
        if (Objects.nonNull(result)) {
            result = stripLeadingZeros(result);
            if (!isAlphaNumeric(result)) {
                result = stripNonAlphaNumericCharacters(result);
            }
        }
        return result;
    }

    public String truncateAfter(String originalString, String truncateAfter) {
        return StringUtils.substringAfter(originalString, truncateAfter);
    }

    public Double convertStringToDouble(String doubleS) {
        Double retDouble = null;
        try {
            retDouble = Double.parseDouble(doubleS);
        } catch (Exception ex) {
            logger.error("Error converting string to double: " + ex.getMessage());
            // TODO: Throw user friendly error
            throw new EmptyStackException();
        }

        return retDouble;
    }

    public Float convertStringToFloat(String floatS) {
        Float retFloat = null;
        try {
            retFloat = Float.parseFloat(floatS);
        } catch (Exception ex) {
            logger.error("Error converting string to float: " + ex.getMessage());
            // TODO: Throw user friendly error
            throw new EmptyStackException();
        }

        return retFloat;
    }

    public Integer convertStringToInteger(String intS) {
        Integer retInt = null;
        try {
            retInt = Integer.parseInt(intS);
        } catch (Exception ex) {
            logger.error("Error converting string to integer: " + ex.getMessage());
            // TODO: Throw user friendly error
            throw new EmptyStackException();
        }

        return retInt;
    }

    public Boolean convertStringToBoolean(String value) {
        Boolean retBoolean = null;
        try {
            retBoolean = Boolean.parseBoolean(value);
        } catch (Exception ex) {
            logger.error("Error converting string to boolean: " + ex.getMessage());
            // TODO: Throw user friendly error consistent with other convertStringToXXX methods
            throw new EmptyStackException();
        }
        return retBoolean;
    }

    public Boolean convertYesNoStringToBoolean(String value) {
        Boolean retBoolean = null;
        if (!StringUtil.isBlankOrNull(value)) {
            String valueUpperTrimmed = value.toUpperCase().trim();
            if (valueUpperTrimmed.equals("YES") || valueUpperTrimmed.equals("Y")) {
                retBoolean = true;
            } else if (valueUpperTrimmed.equals("NO") || valueUpperTrimmed.equals("N")) {
                retBoolean = false;
            }
        }
        if (retBoolean == null) {
            String errorMsg = String.format(
                    "Error converting yes/no String to boolean, could not parse value %s",
                    (value == null) ? "null" : value);
            logger.error(errorMsg);
            throw new EmptyStackException();
        }
        return retBoolean;
    }

    public boolean equalsNullSafe(String value1, String value2) {
        // Similar to String.equals() but handles case where both are null
        boolean areEqual = false;

        if (!isEmptyOrNull(value1) && !isEmptyOrNull(value2)) {
            areEqual = value1.equals(value2);
        } else if (isEmptyOrNull(value1) && isEmptyOrNull(value2)) {
            areEqual = true;
        }

        return areEqual;
    }

    public String getUUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }

    public long getNumberOfOccurrencesWithinString(char charOfInterest, String theString) {

        long retCount = 0;

        if (theString != null) {
            retCount = theString.chars().filter(ch -> ch == charOfInterest).count();
        }
        return retCount;
    }

    public String getUniqueIdentifier() {
        // get the current milliseconds since java Epoch, converted to base 36 (results in 8 characters)
        Random r = new Random();
        Long epochMilli = Instant.now().toEpochMilli();
        String epochNow = Long.toString(epochMilli, 36);

        // generate a random number in the range below, convert to base 36 (results in 6 characters)
        String rand = Long.toString(r.nextInt(2100000000 - 1), 36);

        // append the two, into a 14 character result, ensure that the length of the result is no longer than 14 chars
        String comb = rand + epochNow;
        if (comb.length() > 14) {
            comb = comb.substring(0, 14);
        }
        return safeToUppercase(comb);
    }

    public Integer convertStringToInteger(String inputStr, int defaultValue) {
        int result = defaultValue;
        if (inputStr != null) {
            try {
                result = Integer.parseInt(inputStr);
            } catch (NumberFormatException nfe) {
                return defaultValue;
            }
        }
        return result;
    }

    public Boolean convertStringToBoolean(String inputStr, boolean defaultValue) {
        boolean result = defaultValue;
        if (inputStr != null) {
            try {
                result = Boolean.parseBoolean(inputStr);
            } catch (NumberFormatException nfe) {
                return defaultValue;
            }
        }
        return result;
    }

    public String transformString(String orig, ITextTransformer transformer) {
        String retVal = null;
        List<String> newWords = new ArrayList<>();

        if (orig != null) {
            String[] words = orig.split(" ");
            boolean firstWordInSentence = true;

            for (String word : words) {
                String trimmedWord = word.trim();
                if (!StringUtil.isBlankOrNull(trimmedWord)) {
                    String newWord;
                    if (StringUtil.stringContainsNumericChars(trimmedWord)) {
                        newWord = trimmedWord;
                    } else {
                        String replacementWord = transformer.replaceWord(trimmedWord);
                        if (replacementWord != null) {
                            newWord = replacementWord;
                        } else {
                            if (transformer.excludes(trimmedWord)) {
                                newWord = trimmedWord;
                            } else {
                                newWord = transformer.transform(trimmedWord, firstWordInSentence);
                            }
                        }
                    }
                    newWords.add(newWord);
                    if (StringUtil.stringEndsInSentencePunctuation(newWord)) {
                        firstWordInSentence = true;
                    } else {
                        firstWordInSentence = false;
                    }
                }
            }
            retVal = String.join(" ", newWords).trim();
        }
        return retVal;
    }

    public boolean compareIntegerString(Integer integerVal, String stringVal, boolean errorValue) {
        boolean retVal;

        if (integerVal == null || stringVal == null) {
            retVal = errorValue;
        } else {
            String allocSer = Integer.toString(integerVal);
            retVal = allocSer.equals(stringVal);
        }
        return retVal;
    }

    public enum EIncludeEmpty {
        No,
        Yes
    }

}

