package logicole.common.servers.business;

import logicole.common.datamodels.featureflag.FeatureFlag;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.util.DateUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FeatureFlagUtilTest {

    private FeatureFlag ff = null;
    private List<String> ancestryList = null;
    private DateUtil dateUtil = new DateUtil();
    private CurrentUserBtRef currentUserRef = null;

    @Mock
    private RequestData requestData;
    @InjectMocks
    @Spy
    private FeatureFlagUtil spy;

    @Before
    public void before() {
        ff = new FeatureFlag();
        ancestryList = new ArrayList<>();
        currentUserRef = new CurrentUserBtRef();
    }

    @Test
    public void isOrgIncludedEmptyTest() {
        boolean result = spy.isOrgIncluded(ff, ancestryList);
        assertTrue(result);
    }

    @Test
    public void isOrgIncludedNotMatchTest() {
        String id = "2";
        ancestryList.add("1");

        OrganizationRef orgref = getOrgRef(id);
        ff.includeOrganizations.add(orgref);

        boolean result = spy.isOrgIncluded(ff, ancestryList);
        assertFalse(result);
    }

    @Test
    public void isOrgIncludedMatchTest() {
        String id = "2";
        ancestryList.add(id);

        OrganizationRef orgref = getOrgRef(id);
        ff.includeOrganizations.add(orgref);

        boolean result = spy.isOrgIncluded(ff, ancestryList);
        assertTrue(result);
    }

    @Test
    public void isOrgExcludedNotMatchTest() {
        String id = "2";
        ancestryList.add("1");

        OrganizationRef orgref = getOrgRef(id);
        ff.excludeOrganizations.add(orgref);

        boolean result = spy.isOrgExcluded(ff, ancestryList);
        assertFalse(result);
    }

    @Test
    public void isOrgExcludedMatchTest() {
        String id = "2";
        ancestryList.add(id);

        OrganizationRef orgref = getOrgRef(id);
        ff.excludeOrganizations.add(orgref);

        boolean result = spy.isOrgExcluded(ff, ancestryList);
        assertTrue(result);
    }

    @Test
    public void isFeatureFlagActiveFalse() {
        ff.isEnabled = false;

        ff.isEnabled = true;
        Date now = new Date();
        ff.startDate = dateUtil.manipulateDate(new Date(),Calendar.MONTH,1);
        ff.endDate = dateUtil.manipulateDate(new Date(),Calendar.MONTH,2);

        assertFalse(spy.isFeatureFlagActive(ff, now));

        ff.startDate = dateUtil.manipulateDate(new Date(),Calendar.MONTH,-2);
        ff.endDate = dateUtil.manipulateDate(new Date(),Calendar.MONTH,-1);

        assertFalse(spy.isFeatureFlagActive(ff, now));

        ff.startDate = dateUtil.manipulateDate(new Date(),Calendar.MONTH,-1);
        ff.endDate = dateUtil.manipulateDate(new Date(),Calendar.MONTH,1);

        assertTrue(spy.isFeatureFlagActive(ff, now));

    }

    @Test
    public void isFeatureFlagApplicableFalseTest() {

        Date date = new Date();
        doReturn(false).when(spy).isFeatureFlagActive(ff, date);

        String ancestry = "a";

        assertFalse(spy.isFeatureFlagApplicable(ff, date, ancestry));

        verify(spy, times(1)).isFeatureFlagActive(ff, date);
        verify(requestData, times(0)).hasCurrentUserRef();
        verify(spy, times(0)).isOrgExcluded(eq(ff), any(List.class));
        verify(spy, times(0)).isOrgIncluded(eq(ff), any(List.class));
    }

    @Test
    public void isFeatureFlagApplicableFalse2Test() {

        Date date = new Date();

        String anc = "a";

        doReturn(true).when(spy).isFeatureFlagActive(ff, date);
        when(requestData.hasCurrentUserRef()).thenReturn(false);

        spy.isFeatureFlagApplicable(ff, date, anc);

        verify(spy, times(1)).isFeatureFlagActive(ff, date);
        verify(requestData).hasCurrentUserRef();
        verify(spy, times(0)).isOrgExcluded(eq(ff), any(List.class));
        verify(spy, times(0)).isOrgIncluded(eq(ff), any(List.class));
    }

    @Test
    public void isFeatureFlagApplicableFalse3Test() {

        Date date = new Date();

        doReturn(true).when(spy).isFeatureFlagActive(ff, date);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        doReturn(true).when(spy).isOrgExcluded(eq(ff), any(List.class));

        String ancestry = "a";

        assertFalse(spy.isFeatureFlagApplicable(ff, date, ancestry));

        verify(spy, times(1)).isFeatureFlagActive(ff, date);
        verify(requestData, times(1)).hasCurrentUserRef();
        verify(spy, times(1)).isOrgExcluded(eq(ff), any(List.class));
        verify(spy, times(0)).isOrgIncluded(eq(ff), any(List.class));
    }

    @Test
    public void isFeatureFlagApplicableFalse4Test() {

        Date date = new Date();

        doReturn(true).when(spy).isFeatureFlagActive(ff, date);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        doReturn(false).when(spy).isOrgExcluded(eq(ff), any(List.class));
        doReturn(false).when(spy).isOrgIncluded(eq(ff), any(List.class));

        String ancestry = "a";

        assertFalse(spy.isFeatureFlagApplicable(ff, date, ancestry));

        verify(spy, times(1)).isFeatureFlagActive(ff, date);
        verify(requestData, times(1)).hasCurrentUserRef();
        verify(spy, times(1)).isOrgExcluded(eq(ff), any(List.class));
        verify(spy, times(1)).isOrgIncluded(eq(ff), any(List.class));
    }


    @Test
    public void isFeatureFlagApplicableTrueTest() {

        Date date = new Date();

        doReturn(true).when(spy).isFeatureFlagActive(ff, date);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        doReturn(false).when(spy).isOrgExcluded(eq(ff), any(List.class));
        doReturn(true).when(spy).isOrgIncluded(eq(ff), any(List.class));

        String ancestry = "a";

        assertTrue(spy.isFeatureFlagApplicable(ff, date, ancestry));

        verify(spy, times(1)).isFeatureFlagActive(ff, date);
        verify(requestData, times(1)).hasCurrentUserRef();
        verify(spy, times(1)).isOrgExcluded(eq(ff), any(List.class));
        verify(spy, times(1)).isOrgIncluded(eq(ff), any(List.class));
    }

    private OrganizationRef getOrgRef(String id) {
        OrganizationRef orgref = new OrganizationRef();
        orgref.id = id;
        return orgref;
    }

}
