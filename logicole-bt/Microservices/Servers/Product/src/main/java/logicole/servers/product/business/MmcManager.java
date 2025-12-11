package logicole.servers.product.business;

import logicole.common.datamodels.product.MmcItem;
import logicole.common.datamodels.product.MmcSearchResult;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.CommunicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.product.dao.IMmcItemMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.sql.DataSource;
import javax.validation.constraints.NotNull;
import java.util.List;

@RequestScoped
public class MmcManager extends BaseManager {
    private static final String DB_DRIVER = "org.postgresql.Driver";

    @Inject
    ConfigurationManager configurationManager;

    protected SqlSession getSession() {
        String server = configurationManager.getPostgresqlServer();
        String username = configurationManager.getPostgresqlUserid();
        String password = configurationManager.getPostgresqlPassword();

        String url = "jdbc:postgresql://" + server + "/logicole";
        logger.info("###URL: " + url + ", username: " + username + ", password: " + password);
        DataSource dataSource = new PooledDataSource(DB_DRIVER, url, username, password);
        try {
            TransactionFactory transactionFactory = new JdbcTransactionFactory();
            Environment environment = new Environment("master", transactionFactory, dataSource);
            Configuration configuration = new Configuration(environment);
            configuration.addMapper(IMmcItemMapper.class);
            SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
            return sqlSessionFactory.openSession();
        } catch (Exception e) {
            logger.error(e.getMessage() + " username:" + username);
            throw new CommunicationException("Unable to establish a SQL Session");
        }
    }

    public MmcItem getMmcItem(@NotNull String customerId, @NotNull Integer productSeqId) {
        MmcItem item;

        try (SqlSession session = getSession()) {
            IMmcItemMapper mapper = session.getMapper(IMmcItemMapper.class);
            item = mapper.getMmcItem(customerId, productSeqId);
        }
        return item;
    }

    public MmcSearchResult getMmcItems(String customerId,
                                       String manufacturerName,
                                       String manufacturerCatalogNumber,
                                       String itemNumber,
                                       String ndc,
                                       String itemDescription,
                                       String pvon,
                                       Integer ecatItemId,
                                       String genericSequenceNum,
                                       String slProductCd) {

        if (manufacturerName != null) {
            manufacturerName = manufacturerName + '%';
        }
        if (manufacturerCatalogNumber != null) {
            manufacturerCatalogNumber = manufacturerCatalogNumber + '%';
        }
        if (itemNumber != null) {
            itemNumber = itemNumber + '%';
        }
        if (ndc != null) {
            ndc = ndc + '%';
        }
        if (itemDescription != null) {
            // change separator for use in to_tsquery() and add wildcard
            itemDescription = StringUtils.normalizeSpace(itemDescription);
            itemDescription = StringUtils.replace(itemDescription, " ", ":* & ");
            itemDescription = StringUtils.appendIfMissing(itemDescription, ":*");
            logger.info("###### itemDescription = " + itemDescription);
        }
        if (pvon != null) {
            pvon = pvon + '%';
        }
        if (genericSequenceNum != null) {
            genericSequenceNum = genericSequenceNum + '%';
        }
        if (slProductCd != null) {
            slProductCd = slProductCd + '%';
        }

        Integer count = 0;
        Integer size = 0;
        List<MmcItem> items;
        try (SqlSession session = getSession()) {
            IMmcItemMapper mapper = session.getMapper(IMmcItemMapper.class);
            items = mapper.getMmcItems(customerId, manufacturerName, manufacturerCatalogNumber, itemNumber, ndc, itemDescription, pvon, ecatItemId, genericSequenceNum, slProductCd);
            size = items.size();
            if (size == 100) {
                count = mapper.getCount(customerId, manufacturerName, manufacturerCatalogNumber, itemNumber, ndc, itemDescription, pvon, ecatItemId, genericSequenceNum, slProductCd);
            } else {
                count = size;
            }
        }
        MmcSearchResult mmcSearchResult = new MmcSearchResult();
        mmcSearchResult.foundCount = count;
        mmcSearchResult.returnedCount = size;
        mmcSearchResult.products = items;
        return mmcSearchResult;
    }

}
