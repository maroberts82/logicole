package logicole.servers.communications.business;

import logicole.servers.communications.dao.ISQLDataDmlssDao;
import logicole.common.general.exception.ApplicationException;
import org.apache.ibatis.session.SqlSession;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MybatisConnectionFactory {

    public ISQLDataDmlssDao getIDmlssDao(SqlSession session) throws ApplicationException {
        session.getConfiguration().addMapper(ISQLDataDmlssDao.class);

        return session.getMapper(ISQLDataDmlssDao.class);
    }
}
