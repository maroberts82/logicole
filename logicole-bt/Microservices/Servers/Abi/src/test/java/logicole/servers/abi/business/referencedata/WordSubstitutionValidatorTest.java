package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.WordSubstitution;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.servers.abi.dao.WordSubstitutionDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class WordSubstitutionValidatorTest {
    @Mock
    private WordSubstitutionDao wordSubstitutionDao;

    @InjectMocks
    private WordSubstitutionValidator mgr;

    @Test()
    public void testValidateBeforeUpsert1() {
        WordSubstitution recordToUpsert = mock(WordSubstitution.class);
        recordToUpsert.searchWord = "Foo";
        // test missing replacement word
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert2() {
        WordSubstitution recordToUpsert = mock(WordSubstitution.class);
        recordToUpsert.replacementWord = "Bar";
        // test missing search word
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert3() {
        WordSubstitution recordToUpsert = mock(WordSubstitution.class);
        recordToUpsert.searchWord = "Foo";
        recordToUpsert.replacementWord = "foOOBAr";
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert4() {
        WordSubstitution recordToUpsert = null;
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }
}
