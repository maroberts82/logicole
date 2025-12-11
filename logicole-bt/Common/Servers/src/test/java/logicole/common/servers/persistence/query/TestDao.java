package logicole.common.servers.persistence.query;

import logicole.common.servers.persistence.BaseMongoDao;

public class TestDao extends BaseMongoDao {
    public TestDao(BaseMongoDao dao) {
        super(dao);
    }

    public TestDao(Class classType, String databaseName, String collectionName) {
        super(classType, databaseName, collectionName);
    }

    public TestDao(Class classType, String collectionName, boolean allowDelete, String databaseName) {
        super(classType, databaseName, collectionName, allowDelete);
    }
}
