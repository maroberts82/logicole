package logicole.common.general.util.string;

import logicole.common.general.logging.ILogger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;

@RunWith(MockitoJUnitRunner.class)
public class StringUtilTest {

    @Mock
    private ILogger logger;

    @Spy
    @InjectMocks
    private StringUtil spy = new StringUtil();

    private class ObjectWithFields {
        String field1;
        List<String> fieldsList;
    }

    @Before
    public void setup() {
    }

    @After
    public void after() {
    }

    @Test
    public void equalsNullSafeTest1() {
        // Test with 2 undefined nulls
        assertTrue(spy.equalsNullSafe(null, null));
    }

    @Test
    public void equalsNullSafeTest2() {
        // Test with different variations of null or empty String
        String value1 = null;
        String value2 = null;
        String value3 = new String();
        String value4 = "";

        assertTrue(spy.equalsNullSafe(value1, value2));
        assertTrue(spy.equalsNullSafe(value2, value3));
        assertTrue(spy.equalsNullSafe(value3, value4));
        assertTrue(spy.equalsNullSafe(value4, null));
    }

    @Test
    public void equalsNullSafeTest3() {
        // Test that it works comparing with itself (different variations)
        String value1 = null;
        String value2 = new String();
        String value3 = "";
        String value4 = "  ";
        String value5 = "oatmeal";

        assertTrue(spy.equalsNullSafe(value1, value1));
        assertTrue(spy.equalsNullSafe(value2, value2));
        assertTrue(spy.equalsNullSafe(value3, value3));
        assertTrue(spy.equalsNullSafe(value4, value4));
        assertTrue(spy.equalsNullSafe(value5, value5));
        assertTrue(spy.equalsNullSafe("eat your damn oatmeal", "eat your damn oatmeal"));
    }

    @Test
    public void equalsNullSafeTest4() {
        // Compare not null and null values
        String blankValue = null;
        String populatedValue = "Oatmeal";

        assertFalse(spy.equalsNullSafe(blankValue, populatedValue));
    }

    @Test
    public void equalsNullSafeTest5() {
        // Compare populated values that are different
        String value1 = "Oatmeal";
        String value2 = "oatmeal";

        assertFalse(spy.equalsNullSafe(value1, value2));
    }

    @Test
    public void equalsNullSafeTest6() {
        // Compare populated values that are different due to leading or trailing spaces
        String value = "oatmeal";
        String valueWithLeadingSpace = " oatmeal";
        String valueWithTrailingSpace = "oatmeal ";

        assertFalse(spy.equalsNullSafe(value, valueWithLeadingSpace));
        assertFalse(spy.equalsNullSafe(value, valueWithTrailingSpace));
        assertFalse(spy.equalsNullSafe(valueWithLeadingSpace, valueWithTrailingSpace));
    }

    @Test
    public void equalsNullSafeTest7() {
        // Compare different types of 'blank space' values, ensure they ARE seen as different
        String value1 = "";
        String value2 = " ";
        String value3 = "   ";

        assertFalse(spy.equalsNullSafe(value1, value2));
        assertFalse(spy.equalsNullSafe(value1, value3));
        assertFalse(spy.equalsNullSafe(value2, value3));
    }

    @Test
    public void getNumberOfOccurrencesTest1() {
        // Check for null String
        String theString = null;
        char charOfInterest = '.';

        long occurrences = spy.getNumberOfOccurrencesWithinString(charOfInterest, theString);
        assertEquals(0, occurrences);
    }

    @Test
    public void getNumberOfOccurrencesTest2() {
        // Check for value not in String
        String theString = "oatmeal";
        char charOfInterest = '.';

        long occurrences = spy.getNumberOfOccurrencesWithinString(charOfInterest, theString);
        assertEquals(0, occurrences);
    }

    @Test
    public void getNumberOfOccurrencesTest3() {
        // Check for legit, typical cases
        String theString = "Eat.Your.Oatmeal.Man. You!*are a pudknocker!!! . ";
        char charOfInterest1 = '.';
        char charOfInterest2 = '!';
        char charOfInterest3 = '*';
        char charOfInterest4 = ' ';
        char charOfInterest5 = '&';

        long occurrencesOfChar1 = spy.getNumberOfOccurrencesWithinString(charOfInterest1, theString);
        long occurrencesOfChar2 = spy.getNumberOfOccurrencesWithinString(charOfInterest2, theString);
        long occurrencesOfChar3 = spy.getNumberOfOccurrencesWithinString(charOfInterest3, theString);
        long occurrencesOfChar4 = spy.getNumberOfOccurrencesWithinString(charOfInterest4, theString);
        long occurrencesOfChar5 = spy.getNumberOfOccurrencesWithinString(charOfInterest5, theString);


        assertEquals(5, occurrencesOfChar1);
        assertEquals(4, occurrencesOfChar2);
        assertEquals(1, occurrencesOfChar3);
        assertEquals(5, occurrencesOfChar4);
        assertEquals(0, occurrencesOfChar5);
    }

    @Test
    public void getNumberOfOccurrencesTest4() {
        // Check for String that is just whitespace
        String theString = "   ";
        char charOfInterest1 = '.';
        char charOfInterest2 = ' ';

        long occurrencesOfChar1 = spy.getNumberOfOccurrencesWithinString(charOfInterest1, theString);
        long occurrencesOfChar2 = spy.getNumberOfOccurrencesWithinString(charOfInterest2, theString);

        assertEquals(0, occurrencesOfChar1);
        assertEquals(3, occurrencesOfChar2);
    }

    @Test
    public void safeCompare1() {
        assertEquals(0, spy.safeStringCompare("", ""));
        assertEquals(0, spy.safeStringCompare(null, null));
        assertEquals(1, spy.safeStringCompare("a", ""));
        assertEquals(-1, spy.safeStringCompare("a", "b"));
        assertEquals(-1, spy.safeStringCompare("", "b"));
        assertEquals(1, spy.safeStringCompare("", null));

    }

    @Test
    public void parseNameFromPkiDnTest() {
        String pkiDnNull = null;
        String pkiDnBlank = "";
        String pkiDnEmptySpace = " ";
        String pkiDnMalformed = "CN=PETERPETTIGREW";
        String pkiDnTypical = "CN=PETTIGREW.PETER.A.9999999999,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";
        String pkiDnWithNoMiddleName = "CN=PETTIGREW.PETER.NMN.9999999999,OU=CONTRACTOR,OU=PKI,OU=DoD,O=U.S. Government,C=US";

        assertNull(StringUtil.parseNameFromPkiDn(pkiDnNull));
        assertNull(StringUtil.parseNameFromPkiDn(pkiDnBlank));
        assertNull(StringUtil.parseNameFromPkiDn(pkiDnEmptySpace));
        assertNull(StringUtil.parseNameFromPkiDn(pkiDnMalformed));
        assertEquals("Pettigrew, Peter", StringUtil.parseNameFromPkiDn(pkiDnTypical));
        assertEquals("Pettigrew, Peter", StringUtil.parseNameFromPkiDn(pkiDnWithNoMiddleName));
    }

    @Test
    public void initCapTest() {
        String nullString = null;
        String emptyString = "";
        String blankString = " ";
        String allCapsString = "OATMEAL YUMMY";
        String allLowerString = "oatmeal yummy";
        String mixedString1 = "Oatmeal Yummy";
        String mixedString2 = "oATM3Al Y*mmY";
        String stringWithLeadingTrailingSpaces = " oATM3Al Y*mmY ";
        String funkyString = ",( cool Dude ";

        assertNull(StringUtil.capitalize(nullString));
        assertNull(StringUtil.capitalize(emptyString));
        assertEquals(" ", StringUtil.capitalize(blankString));
        assertEquals("Oatmeal Yummy", StringUtil.capitalize(allCapsString));
        assertEquals("Oatmeal Yummy", StringUtil.capitalize(allLowerString));
        assertEquals("Oatmeal Yummy", StringUtil.capitalize(mixedString1));
        assertEquals("Oatm3al Y*mmy", StringUtil.capitalize(mixedString2));
        assertEquals(" Oatm3al Y*mmy ", StringUtil.capitalize(stringWithLeadingTrailingSpaces));
        assertEquals(",( Cool Dude ", StringUtil.capitalize(funkyString));
    }

    @Test
    public void convertYesNoStringToBooleanTest() {

        doNothing().when(logger).error(anyString());

        assertTrue(spy.convertYesNoStringToBoolean("y"));
        assertTrue(spy.convertYesNoStringToBoolean("yes"));
        assertTrue(spy.convertYesNoStringToBoolean("Y"));
        assertTrue(spy.convertYesNoStringToBoolean("YES"));
        assertTrue(spy.convertYesNoStringToBoolean("yEs"));

        assertFalse(spy.convertYesNoStringToBoolean("n"));
        assertFalse(spy.convertYesNoStringToBoolean("no"));
        assertFalse(spy.convertYesNoStringToBoolean("N"));
        assertFalse(spy.convertYesNoStringToBoolean("NO"));
        assertFalse(spy.convertYesNoStringToBoolean("nO"));

        boolean exceptionThrownWhenPassingNull = false;
        boolean exceptionThrownWhenPassingEmptyString = false;
        boolean exceptionThrownWhenPassingBadString = false;

        try {
            spy.convertYesNoStringToBoolean(null);
        } catch (EmptyStackException e) {
            exceptionThrownWhenPassingNull = true;
        }
        try {
            spy.convertYesNoStringToBoolean("");
        } catch (EmptyStackException e) {
            exceptionThrownWhenPassingEmptyString = true;
        }
        try {
            spy.convertYesNoStringToBoolean("oatmeal");
        } catch (EmptyStackException e) {
            exceptionThrownWhenPassingBadString = true;
        }

        assertTrue(exceptionThrownWhenPassingNull);
        assertTrue(exceptionThrownWhenPassingEmptyString);
        assertTrue(exceptionThrownWhenPassingBadString);
    }

    @Test
    public void transformToTitleCaseTest() {
        Map<String, String> replacements = new HashMap<>();
        replacements.put("STD", "Standard");
        replacements.put("N/A", "Not Applicable");
        replacements.put("NA", "Not Applicable");
        List<String> excludes = new ArrayList<String>();

        TitleCaseTransformer titleCaseTransformer = new TitleCaseTransformer(excludes, replacements);
        assertEquals("Not Applicable", spy.transformString("NOT APPLICABLE", titleCaseTransformer));
    }

    @Test
    public void stringContainsNumericCharsTest() {
        String testString1 = "0";
        String testString2 = "99841";
        String testString3 = "HELL0";
        String testString4 = "h3rWGoAgain!!>>";

        String testString5 = "Wow";
        String testString6 = " ";
        String testString7 = "";
        String testString8 = null;
        String testString9 = ".";

        assertTrue(spy.stringContainsNumericChars(testString1));
        assertTrue(spy.stringContainsNumericChars(testString2));
        assertTrue(spy.stringContainsNumericChars(testString3));
        assertTrue(spy.stringContainsNumericChars(testString4));

        assertFalse(spy.stringContainsNumericChars(testString5));
        assertFalse(spy.stringContainsNumericChars(testString6));
        assertFalse(spy.stringContainsNumericChars(testString7));
        assertFalse(spy.stringContainsNumericChars(testString8));
        assertFalse(spy.stringContainsNumericChars(testString9));
    }

    @Test
    public void wordEndsInSentencePunctuationTest() {
        String testString1 = "SENTENCE.";
        String testString2 = "SENTENCE!";
        String testString3 = "SENTENCE?";

        String testString4 = "NO_PUNCTUATION";
        String testString5 = "wrong_punctuation$";
        String testString6 = " ";
        String testString7 = "";
        String testString8 = null;

        String testString9 = ".";
        String testString10 = "!";
        String testString11 = "?";
        String testString12 = "...";
        String testString13 = "!!!";
        String testString14 = "???";
        String testString15 = " .";
        String testString16 = " !";
        String testString17 = " ?";

        String testString18 = ". ";
        String testString19 = "! ";
        String testString20 = "? ";

        assertTrue(spy.stringEndsInSentencePunctuation(testString1));
        assertTrue(spy.stringEndsInSentencePunctuation(testString2));
        assertTrue(spy.stringEndsInSentencePunctuation(testString3));

        assertFalse(spy.stringEndsInSentencePunctuation(testString4));
        assertFalse(spy.stringEndsInSentencePunctuation(testString5));
        assertFalse(spy.stringEndsInSentencePunctuation(testString6));
        assertFalse(spy.stringEndsInSentencePunctuation(testString7));
        assertFalse(spy.stringEndsInSentencePunctuation(testString8));

        assertTrue(spy.stringEndsInSentencePunctuation(testString9));
        assertTrue(spy.stringEndsInSentencePunctuation(testString10));
        assertTrue(spy.stringEndsInSentencePunctuation(testString11));
        assertTrue(spy.stringEndsInSentencePunctuation(testString12));
        assertTrue(spy.stringEndsInSentencePunctuation(testString13));
        assertTrue(spy.stringEndsInSentencePunctuation(testString14));
        assertTrue(spy.stringEndsInSentencePunctuation(testString15));
        assertTrue(spy.stringEndsInSentencePunctuation(testString16));
        assertTrue(spy.stringEndsInSentencePunctuation(testString17));

        assertFalse(spy.stringEndsInSentencePunctuation(testString18));
        assertFalse(spy.stringEndsInSentencePunctuation(testString19));
        assertFalse(spy.stringEndsInSentencePunctuation(testString20));
    }

    @Test
    public void transToSentenceCaseBasicTest() {

        List<String> excludes = new ArrayList<>();
        Map<String, String> replacements = new HashMap<>();
        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(
                excludes, replacements);

        String testString1 = "THIS TESTS THE BASIC FUNCTIONALITY WITH NO PERIOD";
        String testString2 = "THIS TESTS THE BASIC FUNCTIONALITY WITH A PERIOD.";
        String testString3 = " THIS TESTS SENTENCE WITH LEADING AND TRAILING SPACE. ";
        String testString4 = "   This  has  all kinds    of space  .";
        String testString5 = "WORD";
        String testString6 = " WORD_WITH_NUMBER_DOES_NOT_9_CHANGE_BUT_D0ES_TRIM ";
        String testString7 = "90210";
        String testString8 = "I AM SURE THAT THIS TEST OF I FUNCTIONALITY WILL WORK";
        String testString9 = "A DOLLAR SAYS THAT A TEST OF THE A FUNCTIONALITY WILL WORK";
        String testString10 = "mIxed CAsE is No PROBLeM MaN, and neITher Is A ExclamatioN at end!";
        String testString11 = "SHOULD WE TEST A SENTENCE ENDING WITH A QUESTION MARK?";
        String testString12 = "!?! TEST OF MIXED UP PERIODS AND !.? EXCLAMATIONS AND QUESTION MARKS !!..!??!..";
        String testString13 = "TEST IF 'SINGLE QUOTES' GET HANDLED CORRECTLY.";
        String testString14 = "ANOTHER TEST OF 'SINGLE QUOTES' BUT MORE ' ' FUNKY'";
        String testString15 = "";
        String testString16 = null;
        String testString17 = "...TEST STRING WITH MESSED UP PERIODS AT BEGINNING AND END......";
        String testString18 = "-TEST STRING- WITH --- FUNNY DASHES--";
        String testString19 = "     ";
        String testString20 = "TEST STRING WITH \"DOUBLE QUOTES\" TO SEE IF IT WORKS OK";
        String testString21 = "TEST STRING WITH \"'DOUBLE AND SINGLE QUOTES'\", MIGHT AS WELL!";
        String testString22 = "{ \"name:\" : \"test\", \"value\": \"test a Json String\" }";

        String expectedTestResult1 = "This tests the basic functionality with no period";
        String expectedTestResult2 = "This tests the basic functionality with a period.";
        String expectedTestResult3 = "This tests sentence with leading and trailing space.";
        String expectedTestResult4 = "This has all kinds of space .";
        String expectedTestResult5 = "Word";
        String expectedTestResult6 = "WORD_WITH_NUMBER_DOES_NOT_9_CHANGE_BUT_D0ES_TRIM";
        String expectedTestResult7 = "90210";
        String expectedTestResult8 = "I am sure that this test of I functionality will work";
        String expectedTestResult9 = "A dollar says that a test of the a functionality will work";
        String expectedTestResult10 = "Mixed case is no problem man, and neither is a exclamation at end!";
        String expectedTestResult11 = "Should we test a sentence ending with a question mark?";
        String expectedTestResult12 = "!?! Test of mixed up periods and !.? Exclamations and question marks !!..!??!..";
        String expectedTestResult13 = "Test if 'single quotes' get handled correctly.";
        String expectedTestResult14 = "Another test of 'single quotes' but more ' ' funky'";
        String expectedTestResult15 = "";
        String expectedTestResult16 = null;
        String expectedTestResult17 = "...test string with messed up periods at beginning and end......";
        String expectedTestResult18 = "-test string- with --- funny dashes--";
        String expectedTestResult19 = "";
        String expectedTestResult20 = "Test string with \"double quotes\" to see if it works ok";
        String expectedTestResult21 = "Test string with \"'double and single quotes'\", might as well!";
        String expectedTestResult22 = "{ \"name:\" : \"test\", \"value\": \"test a json string\" }";

        assertEquals(expectedTestResult1, spy.transformString(testString1, sentenceCaseTransformer));
        assertEquals(expectedTestResult2, spy.transformString(testString2, sentenceCaseTransformer));
        assertEquals(expectedTestResult3, spy.transformString(testString3, sentenceCaseTransformer));
        assertEquals(expectedTestResult4, spy.transformString(testString4, sentenceCaseTransformer));
        assertEquals(expectedTestResult5, spy.transformString(testString5, sentenceCaseTransformer));
        assertEquals(expectedTestResult6, spy.transformString(testString6, sentenceCaseTransformer));
        assertEquals(expectedTestResult7, spy.transformString(testString7, sentenceCaseTransformer));
        assertEquals(expectedTestResult8, spy.transformString(testString8, sentenceCaseTransformer));
        assertEquals(expectedTestResult9, spy.transformString(testString9, sentenceCaseTransformer));
        assertEquals(expectedTestResult10, spy.transformString(testString10, sentenceCaseTransformer));
        assertEquals(expectedTestResult11, spy.transformString(testString11, sentenceCaseTransformer));
        assertEquals(expectedTestResult12, spy.transformString(testString12, sentenceCaseTransformer));
        assertEquals(expectedTestResult13, spy.transformString(testString13, sentenceCaseTransformer));
        assertEquals(expectedTestResult14, spy.transformString(testString14, sentenceCaseTransformer));
        assertEquals(expectedTestResult15, spy.transformString(testString15, sentenceCaseTransformer));
        assertEquals(expectedTestResult16, spy.transformString(testString16, sentenceCaseTransformer));
        assertEquals(expectedTestResult17, spy.transformString(testString17, sentenceCaseTransformer));
        assertEquals(expectedTestResult18, spy.transformString(testString18, sentenceCaseTransformer));
        assertEquals(expectedTestResult19, spy.transformString(testString19, sentenceCaseTransformer));
        assertEquals(expectedTestResult20, spy.transformString(testString20, sentenceCaseTransformer));
        assertEquals(expectedTestResult21, spy.transformString(testString21, sentenceCaseTransformer));
        assertEquals(expectedTestResult22, spy.transformString(testString22, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseWithReplacementsTest1() {

        List<String> excludes = new ArrayList<>();

        Map<String, String> replacements = new HashMap<>();
        replacements.put("N/A", "Not Applicable");
        replacements.put("&", "and");
        replacements.put("+", "plus");
        replacements.put("WACKY", "weird");

        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(excludes, replacements);

        String testString = "THIS IS A TEST OF THE BASIC REPLACEMENT N/A FUNCTIONALITY & " +
                "I HOPE IT WORKS + WORKS WELL. WACKY . STRANGE???";
        String expectedResultString = "This is a test of the basic replacement Not Applicable functionality and " +
                "I hope it works plus works well. weird . Strange???";

        assertEquals(expectedResultString, spy.transformString(testString, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseWithReplacementsTest2() {

        List<String> excludes = new ArrayList<>();

        Map<String, String> replacements = new HashMap<>();
        replacements.put(" ", "X");

        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(excludes, replacements);

        String testString = "THE SPACE REPLACEMENT SHOULD NOT HAVE AN EFFECT SINCE THE PROCESS DELIMITES BASED ON SPACES.";
        String expectedResultString = "The space replacement should not have an effect since the process delimites based on spaces.";

        assertEquals(expectedResultString, spy.transformString(testString, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseWithReplacementsTest3() {

        List<String> excludes = new ArrayList<>();

        Map<String, String> replacements = new HashMap<>();
        replacements.put("...", ".");
        replacements.put("!!!", "!");
        replacements.put("???", "?");

        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(excludes, replacements);

        String testString1 = "WOW ... THIS IS A !!! STRANGE TEST ??? THIS ONE SHOULD SHOW REPLACEMENTS.";
        String testString2 = "WOW...THIS IS A !!!STRANGE TEST??? THIS ONE SHOULD NOT SHOW REPLACEMENTS BECAUSE THE FUNKY " +
                "PUNCTUATIONS ARE NOT SEPARATED FROM THE WORDS BY A SPACE, AND ARE THEREFORE CONSIDERED PART OF THE " +
                "RESPECTIVE WORDS.";

        String expectedResultString1 = "Wow . This is a ! Strange test ? This one should show replacements.";
        String expectedResultString2 = "Wow...this is a !!!strange test??? This one should not show replacements because the funky " +
                "punctuations are not separated from the words by a space, and are therefore considered part of the " +
                "respective words.";

        assertEquals(expectedResultString1, spy.transformString(testString1, sentenceCaseTransformer));
        assertEquals(expectedResultString2, spy.transformString(testString2, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseWithReplacementsTest4() {

        List<String> excludes = new ArrayList<>();

        Map<String, String> replacements = new HashMap<>();
        replacements.put("ZIP_CODE_21902", "local_zip");

        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(excludes, replacements);

        String testString = "TEST TO DEMONSTRATE THAT 'CONTAINS NUMERIC CHARS' LOGIC SUPERSEDES REPLACEMENT LOGIC, SO THE WORD " +
                "ZIP_CODE_21902 SHOULD NOT GET REPLACED OR MODIFIED AT ALL.";
        String expectedResultString = "Test to demonstrate that 'contains numeric chars' logic supersedes replacement logic, so the word " +
                "ZIP_CODE_21902 should not get replaced or modified at all.";

        assertEquals(expectedResultString, spy.transformString(testString, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseWithExcludesTest() {

        List<String> excludes = new ArrayList<>();
        excludes.add("ANALYSIS");
        excludes.add("GRAMMAR");
        excludes.add("CORRECT");
        excludes.add("PUNCTUATION");
        excludes.add(" IMPORTANT");
        excludes.add("DEVELOPERS ");
        excludes.add(" UNDERSTAND ");

        Map<String, String> replacements = new HashMap<>();
        replacements.put("CORRECT", "cOrR3ct");

        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(excludes, replacements);

        String testString = "TEST THE ANALYSIS OF THE CORRECT GRAMMAR AND SEE THAT THE REPLACEMENTS TAKE PRECEDENCE " +
                "OVER THE EXCLUDES. YES THIS IS CORRECT MY FRIEND! " +
                "ALSO, EXCLUDES THAT HAVE LEADING OR TRAILING SPACES WILL NOT WORK, WILL BE IGNORED. " +
                "THIS IS IMPORTANT FOR DEVELOPERS TO UNDERSTAND. " +
                "ALSO, AN EXCLUDE WON'T GET APPLIED IF THE EXCLUDED WORD IS FOLLOWED DIRECTLY BY PUNCTUATION, " +
                "SUCH AS A COMMA OR PERIOD OR OTHER PUNCTUATION* MAN. FOR EXAMPLE, AT THE END OF A SENTENCE. " +
                "IN ADDITION, PEOPLE'S NAMES WILL FOLLOW THE SAME RULES AS OTHER WORDS. " +
                "BUMMER, BUT I THINK TOM AND MATT WILL UNDERSTAND.";

        String expectedResultString = "Test the ANALYSIS of the cOrR3ct GRAMMAR and see that the replacements take precedence " +
                "over the excludes. Yes this is cOrR3ct my friend! " +
                "Also, excludes that have leading or trailing spaces will not work, will be ignored. " +
                "This is important for developers to understand. " +
                "Also, an exclude won't get applied if the excluded word is followed directly by punctuation, " +
                "such as a comma or period or other punctuation* man. For example, at the end of a sentence. " +
                "In addition, people's names will follow the same rules as other words. " +
                "Bummer, but I think tom and matt will understand.";

        assertEquals(expectedResultString, spy.transformString(testString, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseParagraphTest1() {

        List<String> excludes = new ArrayList<>();
        Map<String, String> replacements = new HashMap<>();
        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(
                excludes, replacements);

        String testParagraph1 = "HEY NOW. THIS TESTS A BASIC IDEA. SIMPLE PARAGRAPH SHOULD BE HANDLED OK.";
        String testParagraph2 = " THIS TESTS MULTIPLE SENTENCES .  WITH EXTRA SPACES AND ONE PERIOD OUT OF PLACE.    WOW.";
        String testParagraph3 = "THIS TESTS MULTIPLE SENTENCES, WHICH HAPPEN TO HAVE COMMAS TOO. WOW THAT IS COOL.";
        String testParagraph4 = "TeST A PaRaGraPh WITH SenTENCES ENDING WITH EXCLAMATIONS! THrOw IN MIXED CASE! cooL!";
        String testParagraph5 = "TEST A PARAGRAPH WITH SENTENCES ENDING IN QUESTION MARKS? ARE YOU SURE? DOES THIS WORK?";
        String testParagraph6 = "TEST A PARAGRAPH WITH a MIX OF QUESTION MARKS AND PERIODS AND EXCLAMATIONS? " +
                "ARE YOU SURE? WOW! WHAT A GREAT IDEA. I WONDER IF IT WORKS.";
        String testParagraph7 = "oh, my, 3 periods after a sentence... REALLY, now, get with the ProGram...";
        String testParagraph8 = "TEST THAT THE 'A' AND 'I' WORD FUNCTIONALITY ARE GOOD. I HOPE IT WORKS. " +
                "NOTE THAT 'I' INSIDE SINGLE QUOTES SHOULD CONVERT TO LOWER, WHILE I BY ITSELF IS ALWAYS UPPER. " +
                "A AT BEGINNING OF SENTENCE IS UPPER, BUT IN MIDDLE OF SENTENCE OR INSIDE SINGLE QUOTES " +
                "A IS LOWER, YES 'A' IS LOWER IN THOSE CASES. DON'T BELIEVE ME? 'A'";
        String testParagraph9 = "TEST CASE WITH TOO MANY PERIODS... AND TOO MANY EXCLAMATIONS!!! AND TOO MANY QUESTIONS??? WOW";
        String testParagraph10 = "TEST CASE WITH WACKED PUNCTUATION AT END OF SENTENCES AND OTHER STUFF..??!!?? WoW!?. " +
                "WHO WROTE THIS??!!  ??!! : : : DANG!";

        String expectedResultParagraph1 = "Hey now. This tests a basic idea. Simple paragraph should be handled ok.";
        String expectedResultParagraph2 = "This tests multiple sentences . With extra spaces and one period out of place. Wow.";
        String expectedResultParagraph3 = "This tests multiple sentences, which happen to have commas too. Wow that is cool.";
        String expectedResultParagraph4 = "Test a paragraph with sentences ending with exclamations! Throw in mixed case! Cool!";
        String expectedResultParagraph5 = "Test a paragraph with sentences ending in question marks? Are you sure? Does this work?";
        String expectedResultParagraph6 = "Test a paragraph with a mix of question marks and periods and exclamations? " +
                "Are you sure? Wow! What a great idea. I wonder if it works.";
        String expectedResultParagraph7 = "Oh, my, 3 periods after a sentence... Really, now, get with the program...";
        String expectedResultParagraph8 = "Test that the 'a' and 'i' word functionality are good. I hope it works. " +
                "Note that 'i' inside single quotes should convert to lower, while I by itself is always upper. " +
                "A at beginning of sentence is upper, but in middle of sentence or inside single quotes " +
                "a is lower, yes 'a' is lower in those cases. Don't believe me? 'a'";
        String expectedResultParagraph9 = "Test case with too many periods... And too many exclamations!!! And too many questions??? Wow";
        String expectedResultParagraph10 = "Test case with wacked punctuation at end of sentences and other stuff..??!!?? Wow!?. " +
                "Who wrote this??!! ??!! : : : dang!";

        assertEquals(expectedResultParagraph1, spy.transformString(testParagraph1, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph2, spy.transformString(testParagraph2, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph3, spy.transformString(testParagraph3, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph4, spy.transformString(testParagraph4, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph5, spy.transformString(testParagraph5, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph6, spy.transformString(testParagraph6, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph7, spy.transformString(testParagraph7, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph8, spy.transformString(testParagraph8, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph9, spy.transformString(testParagraph9, sentenceCaseTransformer));
        assertEquals(expectedResultParagraph10, spy.transformString(testParagraph10, sentenceCaseTransformer));
    }

    @Test
    public void transToSentenceCaseParagraphTest2() {

        List<String> excludes = new ArrayList<>();
        excludes.add("OATMEAL");
        excludes.add("EGGS");

        Map<String, String> replacements = new HashMap<>();
        replacements.put("N/A", "Not Applicable");
        replacements.put("&", "and");
        replacements.put("+", "plus");

        SentenceCaseTransformer sentenceCaseTransformer = new SentenceCaseTransformer(
                excludes, replacements);

        String testString = "FOR THIS TEST, OATMEAL & EGGS + BACON ARE USED. IT IS N/A TO USE MORE. THAT'S A BIG BREAKFAST!";
        String expectedResultString =
                "For this test, OATMEAL and EGGS plus bacon are used. It is Not Applicable to use more. That's a big breakfast!";

        assertEquals(expectedResultString, spy.transformString(testString, sentenceCaseTransformer));
    }

    @Test
    public void safeEqualsIgnoreCaseTest() {

        String allLower = "eat your 0atm3al!";
        String allUpper = "EAT YOUR 0ATM3AL!";
        String mixedCase = "eAt yoUr 0Atm3al!";
        String slightlyDifferent = " Eat your 0atm3al! ";
        String nullString1 = null;
        String nullString2 = null;
        String emptyQuotes1 = "";
        String emptyQuotes2 = "";

        assertTrue(StringUtil.safeEqualsIgnoreCase(allLower, allUpper));
        assertTrue(StringUtil.safeEqualsIgnoreCase(allUpper, mixedCase));
        assertFalse(StringUtil.safeEqualsIgnoreCase(allLower, slightlyDifferent));
        assertFalse(StringUtil.safeEqualsIgnoreCase(allLower, nullString1));
        assertTrue(StringUtil.safeEqualsIgnoreCase(nullString1, nullString2));
        assertFalse(StringUtil.safeEqualsIgnoreCase(nullString2, emptyQuotes1));
        assertTrue(StringUtil.safeEqualsIgnoreCase(emptyQuotes1, emptyQuotes2));
    }

    @Test
    public void testConvertSpaceDelimitedToList() {
        String string1 = "a b c d";
        List<String> expectedResult1 = new ArrayList() {{
            add("a");
            add("b");
            add("c");
            add("d");
        }};
        assertEquals(expectedResult1, StringUtil.convertSpaceDelimitedToList(string1));

        String string2 = "apple bravo charlie delta";
        String string3 = "  apple bravo   charlie   delta    ";
        List<String> expectedResult2and3 = new ArrayList() {{
            add("apple");
            add("bravo");
            add("charlie");
            add("delta");
        }};
        assertEquals(expectedResult2and3, StringUtil.convertSpaceDelimitedToList(string2));
        assertEquals(expectedResult2and3, StringUtil.convertSpaceDelimitedToList(string3));

        String string4 = "apple,BRAVO,charlie, delta,, ,, ";
        List<String> expectedResult4 = new ArrayList() {{
            add("apple,BRAVO,charlie,");
            add("delta,,");
            add(",,");
        }};

        String string5 = "  , ,  , Eat your D Oatmeal  pudknocker,   &^$@   *  )  ";
        List<String> expectedResult5 = new ArrayList() {{
            add(",");
            add(",");
            add(",");
            add("Eat");
            add("your");
            add("D");
            add("Oatmeal");
            add("pudknocker,");
            add("&^$@");
            add("*");
            add(")");
        }};
        assertEquals(expectedResult5, StringUtil.convertSpaceDelimitedToList(string5));

        String string6 = "a";
        String string7 = "   a   ";
        List<String> expectedResult6and7 = new ArrayList() {{
            add("a");
        }};
        assertEquals(expectedResult6and7, StringUtil.convertSpaceDelimitedToList(string6));
        assertEquals(expectedResult6and7, StringUtil.convertSpaceDelimitedToList(string7));

        String string8 = "     ";
        assertNotNull(StringUtil.convertSpaceDelimitedToList(string8));
        assertEquals(0, StringUtil.convertSpaceDelimitedToList(string8).size());

        String string9 = " ";
        assertNotNull(StringUtil.convertSpaceDelimitedToList(string9));
        assertEquals(0, StringUtil.convertSpaceDelimitedToList(string9).size());

        String string10 = "";
        assertNotNull(StringUtil.convertSpaceDelimitedToList(string10));
        assertEquals(0, StringUtil.convertSpaceDelimitedToList(string10).size());

        String string11 = null;
        assertNotNull(StringUtil.convertSpaceDelimitedToList(string11));
        assertEquals(0, StringUtil.convertSpaceDelimitedToList(string11).size());

        ObjectWithFields objectWithFieldsPopulated = new ObjectWithFields();
        objectWithFieldsPopulated.field1 = "Hello There";
        List<String> expectedResultFromObjectField = new ArrayList() {{
            add("Hello");
            add("There");
        }};
        assertEquals(expectedResultFromObjectField, StringUtil.convertSpaceDelimitedToList(objectWithFieldsPopulated.field1));

        ObjectWithFields objectWithFieldsBlank = new ObjectWithFields();
        assertNotNull(StringUtil.convertSpaceDelimitedToList(objectWithFieldsBlank.field1));
        assertEquals(0, StringUtil.convertSpaceDelimitedToList(objectWithFieldsBlank.field1).size());
    }

    @Test
    public void splitIntoTwoAfterFirstSpaceTest() {
        String string1 = "D3020 Heat Generating Systems";
        String string2 = "D3020   Heat Generating Systems";
        String string3 = "  D3020  Heat Generating Systems  ";
        List<String> expectedResult123 = new ArrayList() {{
            add("D3020");
            add("Heat Generating Systems");
        }};
        assertEquals(expectedResult123, StringUtil.splitIntoTwoAfterFirstSpace(string1));
        assertEquals(expectedResult123, StringUtil.splitIntoTwoAfterFirstSpace(string2));
        assertEquals(expectedResult123, StringUtil.splitIntoTwoAfterFirstSpace(string3));

        String string4 = "D3020";
        String string5 = "      D3020     ";
        List<String> expectedResult45 = new ArrayList() {{
            add("D3020");
        }};
        assertEquals(expectedResult45, StringUtil.splitIntoTwoAfterFirstSpace(string4));
        assertEquals(expectedResult45, StringUtil.splitIntoTwoAfterFirstSpace(string5));

        String string6 = " ";
        String string7 = "    ";
        String string8 = "";
        String string9 = null;
        assertNotNull(StringUtil.splitIntoTwoAfterFirstSpace(string6));
        assertEquals(0, StringUtil.splitIntoTwoAfterFirstSpace(string6).size());
        assertNotNull(StringUtil.splitIntoTwoAfterFirstSpace(string7));
        assertEquals(0, StringUtil.splitIntoTwoAfterFirstSpace(string7).size());
        assertNotNull(StringUtil.splitIntoTwoAfterFirstSpace(string8));
        assertEquals(0, StringUtil.splitIntoTwoAfterFirstSpace(string8).size());
        assertNotNull(StringUtil.splitIntoTwoAfterFirstSpace(string9));
        assertEquals(0, StringUtil.splitIntoTwoAfterFirstSpace(string9).size());

        String string10 = "NASA National Aeronautics and Space Administration";
        String string11 = "NASA     National Aeronautics and Space Administration";
        List<String> expectedResult1011 = new ArrayList() {{
            add("NASA");
            add("National Aeronautics and Space Administration");
        }};
        assertEquals(expectedResult1011, StringUtil.splitIntoTwoAfterFirstSpace(string10));
        assertEquals(expectedResult1011, StringUtil.splitIntoTwoAfterFirstSpace(string11));

        String string12 = "  NASA   National  Aeronautics  and  Space  Administration   ";
        List<String> expectedResult12 = new ArrayList() {{
            add("NASA");
            add("National  Aeronautics  and  Space  Administration");
        }};
        assertEquals(expectedResult12, StringUtil.splitIntoTwoAfterFirstSpace(string12));

        ObjectWithFields objectWithFieldsPopulated = new ObjectWithFields();
        objectWithFieldsPopulated.field1 = "Hello There Pal";
        List<String> expectedResultFromObjectField = new ArrayList() {{
            add("Hello");
            add("There Pal");
        }};
        assertEquals(expectedResultFromObjectField, StringUtil.splitIntoTwoAfterFirstSpace(objectWithFieldsPopulated.field1));

        ObjectWithFields objectWithFieldsBlank = new ObjectWithFields();
        assertNotNull(StringUtil.splitIntoTwoAfterFirstSpace(objectWithFieldsBlank.field1));
        assertEquals(0, StringUtil.splitIntoTwoAfterFirstSpace(objectWithFieldsBlank.field1).size());
    }

    @Test
    public void trimEachEntryOfListTest() {
        List<String> list1 = new ArrayList() {{
            add("aaa");
            add(" bbb ");
            add("   ccc   ");
        }};
        List<String> expectedResult1 = new ArrayList() {{
            add("aaa");
            add("bbb");
            add("ccc");
        }};
        assertEquals(expectedResult1, StringUtil.trimEachEntryOfList(list1));

        List<String> list2 = new ArrayList() {{
            add("aaa");
            add(" ");
            add("    ,     ");
            add("   ");
            add("bbb");
        }};
        List<String> expectedResult2 = new ArrayList() {{
            add("aaa");
            add(",");
            add("bbb");
        }};
        assertEquals(expectedResult2, StringUtil.trimEachEntryOfList(list2));

        List<String> list3 = new ArrayList();
        assertNull(StringUtil.trimEachEntryOfList(list3));

        List<String> listNull = null;
        assertNull(StringUtil.trimEachEntryOfList(listNull));

        ObjectWithFields objectWithFieldsPopulated = new ObjectWithFields();
        objectWithFieldsPopulated.fieldsList = new ArrayList() {{
            add("  Hello  ");
            add("  There Pal  ");
        }};

        List<String> expectedResultFromObject = new ArrayList() {{
            add("Hello");
            add("There Pal");
        }};
        assertEquals(expectedResultFromObject, StringUtil.trimEachEntryOfList(objectWithFieldsPopulated.fieldsList));

        ObjectWithFields objectWithFieldsBlank = new ObjectWithFields();
        objectWithFieldsBlank.fieldsList = new ArrayList<>();
        assertNull(StringUtil.trimEachEntryOfList(objectWithFieldsBlank.fieldsList));

        ObjectWithFields objectWithFieldsNull = new ObjectWithFields();
        objectWithFieldsNull.fieldsList = null;
        assertNull(StringUtil.trimEachEntryOfList(objectWithFieldsNull.fieldsList));
    }

    @Test
    public void convertLinefeedDelimitedToList() {
        String test1 =
                "Oil sample:\r\nA. Dielectric.  \r\n  B. Neutralization.\r\n  C. Color*#! \r\n D.Oatmeal";

        List<String> expectedResult1 = new ArrayList() {{
            add("Oil sample:");
            add("A. Dielectric.");
            add("B. Neutralization.");
            add("C. Color*#!");
            add("D.Oatmeal");
        }};
        assertEquals(expectedResult1, StringUtil.convertLinefeedDelimitedToList(test1));

        String test2 =
                "Eat \r\nYour\r\n\r\n\r\n\r\n  Oatmeal Dude! ^%$! \r\n\r\n";
        List<String> expectedResult2 = new ArrayList() {{
            add("Eat");
            add("Your");
            add("Oatmeal Dude! ^%$!");
        }};
        assertEquals(expectedResult2, StringUtil.convertLinefeedDelimitedToList(test2));

        String test3 = "Fiber\n is \n  very  \n\nImportant \r\n\n to your diet! \n";
        List<String> expectedResult3 = new ArrayList() {{
            add("Fiber");
            add("is");
            add("very");
            add("Important");
            add("to your diet!");
        }};
        assertEquals(expectedResult3, StringUtil.convertLinefeedDelimitedToList(test3));

        String test4 = "  ";
        assertNotNull(StringUtil.convertLinefeedDelimitedToList(test4));
        assertEquals(0, StringUtil.convertLinefeedDelimitedToList(test4).size());

        String test5 = "  \n\n\n\n  \r\n\r\n";
        assertNotNull(StringUtil.convertLinefeedDelimitedToList(test5));
        assertEquals(0, StringUtil.convertLinefeedDelimitedToList(test5).size());

        String test6 = "";
        assertNotNull(StringUtil.convertLinefeedDelimitedToList(test6));
        assertEquals(0, StringUtil.convertLinefeedDelimitedToList(test6).size());

        String test7 = new String();
        assertNotNull(StringUtil.convertLinefeedDelimitedToList(test7));
        assertEquals(0, StringUtil.convertLinefeedDelimitedToList(test7).size());

        String test8 = null;
        assertNotNull(StringUtil.convertLinefeedDelimitedToList(test8));
        assertEquals(0, StringUtil.convertLinefeedDelimitedToList(test8).size());

        String test9 = " Cool ";
        List<String> expectedResult9 = new ArrayList() {{
            add("Cool");
        }};
        assertEquals(expectedResult9, StringUtil.convertLinefeedDelimitedToList(test9));
    }

    @Test
    public void safeTrimTest() {
        String test1 = "  1234  ";
        String test2 = " 1234";
        String test3 = " \n\nZZZ \n ";
        String test4 = "   ";
        String test5 = " ";
        String test6 = "";
        String test7 = null;

        ObjectWithFields objectWithFields = new ObjectWithFields();
        objectWithFields.field1 = "ZZZ";

        ObjectWithFields objectWithNullFields = new ObjectWithFields();
        objectWithNullFields.field1 = null;

        assertEquals("1234", StringUtil.safeTrim(test1));
        assertEquals("1234", StringUtil.safeTrim(test2));
        assertEquals("ZZZ", StringUtil.safeTrim(test3));
        assertNull(StringUtil.safeTrim(test4));
        assertNull(StringUtil.safeTrim(test5));
        assertNull(StringUtil.safeTrim(test6));
        assertNull(StringUtil.safeTrim(test7));
        assertEquals("ZZZ", StringUtil.safeTrim(objectWithFields.field1));
        assertNull(StringUtil.safeTrim(objectWithNullFields.field1));
    }

    @Test
    public void trimNNCharactersFromEndOfStringTest1() {
        String origString = "eat your oatmeal, ";

        String expectedResultWithTrim0 = origString;
        String expectedResultWithTrim1 = "eat your oatmeal,";
        String expectedResultWithTrim2 = "eat your oatmeal";
        String expectedResultWithTrim3 = "eat your oatmea";
        String expectedResultWithTrim9 = "eat your ";
        String expectedResultWithTrim15 = "eat";
        String expectedResultWithTrim18 = "";
        String expectedResultWithTrim19 = origString;
        String expectedResultWithTrim30 = origString;

        assertEquals(expectedResultWithTrim0, StringUtil.trimNNCharactersFromEndOfString(origString, 0));
        assertEquals(expectedResultWithTrim1, StringUtil.trimNNCharactersFromEndOfString(origString, 1));
        assertEquals(expectedResultWithTrim2, StringUtil.trimNNCharactersFromEndOfString(origString, 2));
        assertEquals(expectedResultWithTrim3, StringUtil.trimNNCharactersFromEndOfString(origString, 3));
        assertEquals(expectedResultWithTrim9, StringUtil.trimNNCharactersFromEndOfString(origString, 9));
        assertEquals(expectedResultWithTrim15, StringUtil.trimNNCharactersFromEndOfString(origString, 15));
        assertEquals(expectedResultWithTrim18, StringUtil.trimNNCharactersFromEndOfString(origString, 18));
        assertEquals(expectedResultWithTrim19, StringUtil.trimNNCharactersFromEndOfString(origString, 19));
        assertEquals(expectedResultWithTrim30, StringUtil.trimNNCharactersFromEndOfString(origString, 30));
    }

    @Test
    public void trimNNCharactersFromEndOfStringTest2() {
        // Test String that just has blank spaces
        String threeSpaceString = "   ";

        String expectedResultThreeSpaceStringTrim0 = threeSpaceString;
        String expectedResultThreeSpaceStringTrim1 = "  ";
        String expectedResultThreeSpaceStringTrim3 = "";
        String expectedResultThreeSpaceStringTrim4 = threeSpaceString;

        assertEquals(expectedResultThreeSpaceStringTrim0,
                StringUtil.trimNNCharactersFromEndOfString(threeSpaceString, 0));
        assertEquals(expectedResultThreeSpaceStringTrim1,
                StringUtil.trimNNCharactersFromEndOfString(threeSpaceString, 1));
        assertEquals(expectedResultThreeSpaceStringTrim3,
                StringUtil.trimNNCharactersFromEndOfString(threeSpaceString, 3));
        assertEquals(expectedResultThreeSpaceStringTrim4,
                StringUtil.trimNNCharactersFromEndOfString(threeSpaceString, 4));

        // Test empty String
        String emptyString = "";
        assertEquals("", StringUtil.trimNNCharactersFromEndOfString(emptyString, 0));
        assertEquals("", StringUtil.trimNNCharactersFromEndOfString(emptyString, 10));

        // Test null String
        String nullString = null;
        assertNull(StringUtil.trimNNCharactersFromEndOfString(nullString, 0));
        assertNull(StringUtil.trimNNCharactersFromEndOfString(nullString, 10));
    }

    @Test
    public void trimNNCharactersFromEndOfStringTest3() {
        String emptyString = "";
        String emptryStringFromBuilder = new StringBuilder().toString();
        String nullString = null;

        assertEquals("", StringUtil.trimNNCharactersFromEndOfString(emptyString, 10));
        assertEquals("", StringUtil.trimNNCharactersFromEndOfString(emptryStringFromBuilder, 10));
        assertNull(StringUtil.trimNNCharactersFromEndOfString(nullString, 10));
    }

    @Test
    public void convertListToCsvTest() {
        List<String> listMulti = List.of("Alpha", "Bravo", "Charlie");
        List<String> listMultiComplex = List.of("Alpha", "Bravo", "Charlie", "", " ", "Delta");
        List<String> listMultiComplexWithParan = List.of("Alpha(alpha)", "Bravo(bravo)");
        List<String> listMultiComplexWithCommas = List.of("aaa,", "bbb,,", "ccc,,,,");
        List<String> listOne = List.of("Echo");
        List<String> listOneBlankSpace = List.of(" ");
        List<String> listOneEmptyString = List.of("");
        List<String> listEmpty = new ArrayList<>();
        List<String> listNull = null;

        String expectedResultMulti = "Alpha,Bravo,Charlie";
        String expectedResultMultiComplex = "Alpha,Bravo,Charlie,, ,Delta";
        String expectedResultMultiComplexWithParan = "Alpha(alpha),Bravo(bravo)";
        String expectedResultMultiComplexWithCommas = "aaa,,bbb,,,ccc,,,,";
        String expectedResultOne = "Echo";
        String expectedResultBlankSpace = " ";
        String expectedResultEmptyString = "";
        String expectedResultEmptyList = "";

        assertEquals(expectedResultMulti, StringUtil.convertListToCsv(listMulti));
        assertEquals(expectedResultMultiComplex, StringUtil.convertListToCsv(listMultiComplex));
        assertEquals(expectedResultMultiComplexWithParan, StringUtil.convertListToCsv(listMultiComplexWithParan));
        assertEquals(expectedResultMultiComplexWithCommas, StringUtil.convertListToCsv(listMultiComplexWithCommas));
        assertEquals(expectedResultOne, StringUtil.convertListToCsv(listOne));
        assertEquals(expectedResultBlankSpace, StringUtil.convertListToCsv(listOneBlankSpace));
        assertEquals(expectedResultEmptyString, StringUtil.convertListToCsv(listOneEmptyString));
        assertEquals(expectedResultEmptyList, StringUtil.convertListToCsv(listEmpty));
        assertNull(StringUtil.convertListToCsv(listNull));
    }

}
