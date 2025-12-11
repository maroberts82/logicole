package logicole.servers.organization.business;

import logicole.servers.organization.dao.OrganizationDao;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

public class OrganizationTreeCacheTest {

    @Mock
    private OrganizationTreeCache organizationTreeCache;

    @Mock
    private OrganizationDao nodeDao;

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void getCachedNodeTreeMap() {
//        Map<String, NodeDO> map = organizationTreeCache.getCachedNodeTreeMap(true);
//        Assert.assertNotNull(map);
//        Assert.assertNotEquals(0, map.size());
    }

    @Test
    public void buildNodeTreeForPublic() {
    }

    @Test
    public void buildNodeTreeForScope() {
    }

    @Test
    public void findNodesInTree() {
    }

    @Test
    public void findNodesInScope() {
    }
}
