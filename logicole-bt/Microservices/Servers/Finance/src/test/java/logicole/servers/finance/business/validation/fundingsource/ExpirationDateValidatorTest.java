package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class ExpirationDateValidatorTest {

    private ExpirationDateValidator val = new ExpirationDateValidator();

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void expirationValidatorNullTest() {

        fundingSource.expiredDate = null;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void expirationValidatorBeforeTest() {

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -1);
        Date expirationDate = cal.getTime();
        fundingSource.expiredDate = expirationDate;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void expirationValidatorOkTest() {

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, 1);
        Date expirationDate = cal.getTime();
        fundingSource.expiredDate = expirationDate;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

}
