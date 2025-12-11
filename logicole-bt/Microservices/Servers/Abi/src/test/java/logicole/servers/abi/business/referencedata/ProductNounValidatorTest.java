package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.ProductNoun;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.dao.ProductNounDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProductNounValidatorTest {
    @Mock
    private ProductNounDao productNounDao;
    @Mock
    private PostProcessManager postProcessManager;

    @InjectMocks
    private ProductNounValidator mgr;

    @Test
    public void testValidateBeforeUpsert1() {
        ProductNoun recordToUpsert = mock(ProductNoun.class);
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert2() {
        ProductNoun recordToUpsert = mock(ProductNoun.class);
        recordToUpsert.productNoun = "foo";
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert3() {
        ProductNoun recordToUpsert = null;
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert4() {
        ProductNoun recordToUpsert = mock(ProductNoun.class);
        recordToUpsert.productNoun = "Foo";
        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert5() {
        ProductNoun recordToUpsert = new ProductNoun();
        ObjectId objid = ObjectId.get();

        recordToUpsert.productNoun = "Foo";
        recordToUpsert._id = objid;
        String id = recordToUpsert.getId();

        ProductNoun existingRecord = new ProductNoun();
        existingRecord.productNoun = recordToUpsert.productNoun;
        existingRecord._id = recordToUpsert._id;

        when(productNounDao.findById(id)).thenReturn(existingRecord);

        ProductNoun recordWithProductNoun = new ProductNoun();
        recordWithProductNoun.productNoun = recordToUpsert.productNoun;
        recordWithProductNoun._id = ObjectId.get();
        when(productNounDao.findProductNoun(anyString())).thenReturn(recordWithProductNoun);

        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }

    @Test
    public void testValidateBeforeUpsert6() {
        ProductNoun recordToUpsert = new ProductNoun();
        ObjectId objid = ObjectId.get();

        recordToUpsert.productNoun = "Foo";
        recordToUpsert._id = objid;
        String id = recordToUpsert.getId();

        ProductNoun existingRecord = null;
        when(productNounDao.findById(id)).thenReturn(existingRecord);

        ProductNoun recordWithProductNoun = new ProductNoun();
        recordWithProductNoun.productNoun = recordToUpsert.productNoun;
        recordWithProductNoun._id = ObjectId.get();
        when(productNounDao.findProductNoun(anyString())).thenReturn(recordWithProductNoun);

        CollectionValidationResult result = mgr.validateBeforeUpsert(recordToUpsert);
        Assert.assertNotNull(result);
        Assert.assertFalse(result.isValid());
    }
}
