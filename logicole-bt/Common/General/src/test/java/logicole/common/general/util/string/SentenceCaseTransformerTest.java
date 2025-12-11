package logicole.common.general.util.string;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class SentenceCaseTransformerTest {

    private SentenceCaseTransformer sentenceCaseTransformer;

    @Before
    public void setup() {
        List<String> excludes = new ArrayList<>();
        Map<String, String> replacements = new HashMap<>();
        this.sentenceCaseTransformer = new SentenceCaseTransformer(
                excludes, replacements);
    }

    @After
    public void after() {
    }

    @Test
    public void transformTestNormalWord() {

        String testString1 = "WORD";
        String testString2 = " WORD ";
        String testString3 = "wOrD";
        String testString4 = " wOrD ";

        assertEquals("Word", sentenceCaseTransformer.transform(testString1, true));
        assertEquals("word", sentenceCaseTransformer.transform(testString1, false));

        assertEquals("Word", sentenceCaseTransformer.transform(testString2, true));
        assertEquals("word", sentenceCaseTransformer.transform(testString2, false));

        assertEquals("Word", sentenceCaseTransformer.transform(testString3, true));
        assertEquals("word", sentenceCaseTransformer.transform(testString3, false));

        assertEquals("Word", sentenceCaseTransformer.transform(testString4, true));
        assertEquals("word", sentenceCaseTransformer.transform(testString4, false));
    }

    @Test
    public void transformTestIandA() {

        String i = "I";
        String iWithSpace = " I ";
        String iLower = "i";
        String iLowerWithSpace = " i ";
        String iAtBeginningOfWord = "INDEPENDENT";

        String a = "A";
        String aWithSpace = " A ";
        String aLower = "a";
        String aLowerWithSpace = " a ";
        String aAtBeginningOfWord = "ALWAYS";

        // "I" as single word is always capitalized
        assertEquals("I", sentenceCaseTransformer.transform(i, true));
        assertEquals("I", sentenceCaseTransformer.transform(i, false));

        assertEquals("I", sentenceCaseTransformer.transform(iWithSpace, true));
        assertEquals("I", sentenceCaseTransformer.transform(iWithSpace, false));

        assertEquals("I", sentenceCaseTransformer.transform(iLower, true));
        assertEquals("I", sentenceCaseTransformer.transform(iLower, false));

        assertEquals("I", sentenceCaseTransformer.transform(iLowerWithSpace, true));
        assertEquals("I", sentenceCaseTransformer.transform(iLowerWithSpace, false));

        // "I" at beginning of word...just like any other word
        assertEquals("Independent", sentenceCaseTransformer.transform(iAtBeginningOfWord, true));
        assertEquals("independent", sentenceCaseTransformer.transform(iAtBeginningOfWord, false));

        // "A" as single word is capital at beginning of a sentence, otherwise it is lowercase
        assertEquals("A", sentenceCaseTransformer.transform(a, true));
        assertEquals("a", sentenceCaseTransformer.transform(a, false));

        assertEquals("A", sentenceCaseTransformer.transform(aWithSpace, true));
        assertEquals("a", sentenceCaseTransformer.transform(aWithSpace, false));

        assertEquals("A", sentenceCaseTransformer.transform(aLower, true));
        assertEquals("a", sentenceCaseTransformer.transform(aLower, false));

        assertEquals("A", sentenceCaseTransformer.transform(aLowerWithSpace, true));
        assertEquals("a", sentenceCaseTransformer.transform(aLowerWithSpace, false));

        // "A" at beginning of word...just like any other word
        assertEquals("Always", sentenceCaseTransformer.transform(aAtBeginningOfWord, true));
        assertEquals("always", sentenceCaseTransformer.transform(aAtBeginningOfWord, false));
    }

    @Test
    public void transformTestStrangeCases() {

        String testStringNull = null;
        String testStringBlank = "";
        String testStringBlank2 = " ";
        String testStringStrange1 = "*";
        String testStringStrange2 = "&$*#";
        String testStringStrange3 = "877";
        String testStringStrange4 = " &*% ";
        String testStringStrange5 = "\"";

        String expectedResultNull = null;
        String expectedResultBlank = "";
        String expectedResultBlank2 = "";
        String expectedResultStrange1 = "*";
        String expectedResultStrange2 = "&$*#";
        String expectedResultStrange3 = "877";
        String expectedResultStrange4 = "&*%";
        String expectedResultStrange5 = "\"";

        assertEquals(expectedResultNull, sentenceCaseTransformer.transform(testStringNull, true));
        assertEquals(expectedResultNull, sentenceCaseTransformer.transform(testStringNull, false));

        assertEquals(expectedResultBlank, sentenceCaseTransformer.transform(testStringBlank, true));
        assertEquals(expectedResultBlank, sentenceCaseTransformer.transform(testStringBlank, false));

        assertEquals(expectedResultBlank2, sentenceCaseTransformer.transform(testStringBlank2, true));
        assertEquals(expectedResultBlank2, sentenceCaseTransformer.transform(testStringBlank2, false));

        assertEquals(expectedResultStrange1, sentenceCaseTransformer.transform(testStringStrange1, true));
        assertEquals(expectedResultStrange1, sentenceCaseTransformer.transform(testStringStrange1, false));

        assertEquals(expectedResultStrange2, sentenceCaseTransformer.transform(testStringStrange2, true));
        assertEquals(expectedResultStrange2, sentenceCaseTransformer.transform(testStringStrange2, false));

        assertEquals(expectedResultStrange3, sentenceCaseTransformer.transform(testStringStrange3, true));
        assertEquals(expectedResultStrange3, sentenceCaseTransformer.transform(testStringStrange3, false));

        assertEquals(expectedResultStrange4, sentenceCaseTransformer.transform(testStringStrange4, true));
        assertEquals(expectedResultStrange4, sentenceCaseTransformer.transform(testStringStrange4, false));

        assertEquals(expectedResultStrange5, sentenceCaseTransformer.transform(testStringStrange5, true));
        assertEquals(expectedResultStrange5, sentenceCaseTransformer.transform(testStringStrange5, false));
    }

}
