package logicole.servers.assemblage.business;

import logicole.common.datamodels.assemblage.postgres.NsnProductDetail;
import logicole.common.datamodels.assemblage.postgres.PostGresProduct;
import logicole.common.datamodels.assemblage.postgres.ProductSourcePrice;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.CommunicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.assemblage.dao.IMasterAssemblageMapper;
import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.sql.DataSource;
import java.util.List;

@ApplicationScoped
public class PostGresManager extends BaseManager {

    private static final String DB_DRIVER = "org.postgresql.Driver";

    @Inject
    ConfigurationManager configurationManager;

    public PostGresProduct getProductData(String itemIdentifier) {

        try (SqlSession sqlSession = getSession()) {
            NsnProductDetail nsnProductDetail = queryNsnProductDetail(sqlSession, itemIdentifier);
            ProductSourcePrice productSourcePrice = queryProductSourcePrice(sqlSession, nsnProductDetail.productSeqId);

            PostGresProduct postGresProduct = new PostGresProduct();
            postGresProduct.acqAdvCd = nsnProductDetail.acqAdvCd;
            postGresProduct.itemShortNomenclatureTx = nsnProductDetail.itemShortNomenclatureTx;

            if (productSourcePrice != null) {
                postGresProduct.packCd = productSourcePrice.packCd;
                postGresProduct.packPriceAmt = productSourcePrice.packPriceAmt;
            }

            return postGresProduct;
        }
    }

    public SearchResult<NsnProductDetail> getAssemblageProductData(String searchInput) {
        SearchResult<NsnProductDetail> searchResult = new SearchResult<>();
        List<NsnProductDetail> products;

        try (SqlSession session = getSession()) {
            IMasterAssemblageMapper mapper = session.getMapper(IMasterAssemblageMapper.class);
            products = mapper.findAuthoritativeAssemblageItem("%"+searchInput+"%");
            searchResult.results = products;
            if (!products.isEmpty()) {
                searchResult.total = Long.valueOf(products.size());
            }
        }
        return searchResult;
    }

    private NsnProductDetail queryNsnProductDetail(SqlSession sqlSession, String nsn) {

        NsnProductDetail nsnProductDetail = new NsnProductDetail();

        if (nsn != null && nsn.length() > 0) {
            IMasterAssemblageMapper assemblagePostGresMapper = sqlSession.getMapper(IMasterAssemblageMapper.class);
            nsnProductDetail = assemblagePostGresMapper.queryNsnProductDetail(nsn);
        }

        return nsnProductDetail;
    }

    private ProductSourcePrice queryProductSourcePrice(SqlSession sqlSession, int productSourceSeqId) {

        ProductSourcePrice productSourcePrice = new ProductSourcePrice();

        if (productSourceSeqId > 0) {
            IMasterAssemblageMapper assemblagePostGresMapper = sqlSession.getMapper(IMasterAssemblageMapper.class);
            productSourcePrice = assemblagePostGresMapper.queryProductSourcePrice(productSourceSeqId);
        }

        return productSourcePrice;
    }

    protected SqlSession getSession() {

        String server = configurationManager.getPostgresqlServer();
        String username = configurationManager.getPostgresqlUserid();
        String password = configurationManager.getPostgresqlPassword();
        String url = "jdbc:postgresql://" + server + "/logicole";

        DataSource dataSource = new PooledDataSource(DB_DRIVER, url, username, password);

        try {
            TransactionFactory transactionFactory = new JdbcTransactionFactory();
            Environment environment = new Environment("master", transactionFactory, dataSource);
            Configuration configuration = new Configuration(environment);
            configuration.addMapper(IMasterAssemblageMapper.class);
            SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
            return sqlSessionFactory.openSession();
        } catch (Exception e) {
            throw new CommunicationException("Unable to establish a SQL Session");
        }
    }
}
