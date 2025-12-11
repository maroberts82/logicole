package logicole.servers.dmlss.business;

import static org.mockito.Mockito.*;

import logicole.common.general.exception.ApplicationException;
import logicole.servers.dmlss.dao.ISQLDataDmlssDao;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class MybatisConnectionFactoryTest {

    @Mock
    private SqlSession sqlSession = spy(SqlSession.class);

    @Mock
    private ISQLDataDmlssDao isqlDataDmlssDao;

    @Mock
    private Configuration configuration = spy(Configuration.class);

    @Spy
    @InjectMocks
    private MybatisConnectionFactory connectionFactory;

    @Before
    public void setup() {
    }

    @Test
    public void getIDmlssDao() throws ApplicationException {
        doReturn(configuration).when(sqlSession).getConfiguration();
        doNothing().when(configuration).addMapper(ISQLDataDmlssDao.class);
        Mockito.doReturn(isqlDataDmlssDao).when(sqlSession).getMapper(ISQLDataDmlssDao.class);

        connectionFactory.getIDmlssDao(sqlSession);
    }
}
