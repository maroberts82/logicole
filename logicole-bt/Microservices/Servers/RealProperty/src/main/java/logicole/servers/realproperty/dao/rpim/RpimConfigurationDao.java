package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimConfiguration;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RpimConfigurationDao extends BaseLookUpDataDao<RpimConfiguration> {

    private static final String COLLECTION_NAME = "RpimConfiguration";
    private static final boolean ALLOW_DELETE = true;

    public RpimConfigurationDao() {
        super(RpimConfiguration.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<RpimConfiguration> findByRpuid(String rpuId) {

        Query<RpimConfiguration> query = getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuId);
        List<RpimConfiguration> rpimConfiguration = query.asList();

        return rpimConfiguration;
    }

}
