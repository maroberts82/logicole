package logicole.servers.dmlss.business;

import logicole.common.general.exception.ApplicationException;
import logicole.servers.dmlss.dao.ISQLDataDmlssDao;
import org.apache.ibatis.session.SqlSession;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MybatisConnectionFactory {

    public ISQLDataDmlssDao getIDmlssDao(SqlSession session) throws ApplicationException {
        session.getConfiguration().addMapper(ISQLDataDmlssDao.class);

        return session.getMapper(ISQLDataDmlssDao.class);
    }
}
