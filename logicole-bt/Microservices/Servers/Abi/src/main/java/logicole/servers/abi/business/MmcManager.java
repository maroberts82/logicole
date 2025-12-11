package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.FieldValue;
import logicole.common.datamodels.abi.UdrTransaction;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.CommunicationException;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.item.ItemManager;
import logicole.servers.abi.business.referencedata.BusinessManager;
import logicole.servers.abi.dao.IMmcMapper;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

@RequestScoped
public class MmcManager extends BaseManager {
    private static final String DB_DRIVER = "org.postgresql.Driver";

    @Inject
    ConfigurationManager configurationManager;
    @Inject
    PostProcessManager postProcessManager;
    @Inject
    BusinessManager businessManager;
    @Inject
    ItemManager itemManager;
    @Inject
    private ABiConfigurationManager abiConfigurationManager;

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
            configuration.addMapper(IMmcMapper.class);
            SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
            logger.info("Connected to " + url);
            return sqlSessionFactory.openSession();
        } catch (Exception e) {
            logger.error(e.getMessage() + " username:" + username);
            throw new CommunicationException("Unable to establish a SQL Session");
        }
    }

    public List<Item> findMmcItems(String manufacturerName, String manufacturerCatalogNumber, String ndc) {

        String searchProdCatalogNum = null;

        if (!StringUtil.isEmptyOrNull(manufacturerCatalogNumber)) {
            manufacturerCatalogNumber = manufacturerCatalogNumber.toUpperCase() + '%';
            searchProdCatalogNum = manufacturerCatalogNumber.replaceAll("[^a-zA-Z0-9]", "") + '%';
            if (!StringUtil.isEmptyOrNull(manufacturerName)) {
                manufacturerName = '%' + manufacturerName.toUpperCase() + '%';
            } else {
                manufacturerName = null;
            }
        } else {
            manufacturerCatalogNumber = null;
            manufacturerName = null;
        }
        if (!StringUtil.isEmptyOrNull(ndc)) {
            ndc = ndc + '%';
        } else {
            ndc = null;
        }

        List<Item> items;
        try (SqlSession session = getSession()) {
            IMmcMapper mapper = session.getMapper(IMmcMapper.class);
            items = mapper.findMmcItems(manufacturerName, manufacturerCatalogNumber, ndc, searchProdCatalogNum);
        }

        List<AbiCatalogBase> formattedItems = new ArrayList<>();
        for (Item item : items) {
            formattedItems.add(postProcessManager.postProcessItem(item));
        }
        items = formattedItems.stream()
                .filter(Item.class::isInstance)
                .map(Item.class::cast)
                .collect(toList());
        return items;
    }

    public Item getMmcItem(@NotNull Integer mmcProductIdentifier) {
        return getMmcItem(mmcProductIdentifier, null);
    }

    public Item getMmcItem(@NotNull String ndc) {
        return getMmcItem(null, ndc);
    }

    public Item getMmcItem(Integer mmcProductIdentifier, String ndc) {
        Item item;
        try (SqlSession session = getSession()) {
            IMmcMapper mapper = session.getMapper(IMmcMapper.class);
            item = mapper.getMmcItem(mmcProductIdentifier, ndc);
        }
        if (Objects.nonNull(item)) {
            postProcessManager.postProcessItem(item);
        }
        return item;
    }

    public void processUdrTransactions() {
        Business business;
        Item item;
        Integer mmcProductIdentifier = 0;
        Integer busPartnerSeqId = 0;
        UdrTransaction udrTransaction;
        String businessName;
        Integer lastUdrTransaction = NumberUtil.tryParseInteger(abiConfigurationManager.getConfigurationByName("lastUdrTransaction").value, 0);
        logger.info("#### lastUdrTransaction = " + lastUdrTransaction);
        try (SqlSession session = getSession()) {
            IMmcMapper mapper = session.getMapper(IMmcMapper.class);
            List<String> transactions = mapper.getUdrTransactions(lastUdrTransaction);
            logger.info("#### transactions.size() = " + transactions.size());
            for (String transaction : transactions) {
                logger.info("#### transaction = " + transaction);
                udrTransaction = jsonUtil.tryDeserialize(transaction, UdrTransaction.class);
                // Process changes to PRODUCT.BUS_PARTNER_SEQ_ID
                logger.info("######## udrTransaction.tableName = " + udrTransaction.tableName);
                if (udrTransaction.tableName.equals("PRODUCT_SOURCE_PRICE")) {
                    logger.info("######## udrTransaction.keyFields = " + udrTransaction.keyFields.size());
                    if (!udrTransaction.dataFields.isEmpty()) {
                        for (FieldValue fieldValue : udrTransaction.dataFields) {
                            logger.info("############ fieldValue.name = " + fieldValue.name);
                            if (fieldValue.name.equals("BUS_PARTNER_SEQ_ID")) {
                                busPartnerSeqId = NumberUtil.tryParseInteger(fieldValue.value, 0);
                                // Key for MASTER.PRODUCT table is PRODUCT_SEQ_ID which maps to mmcProductIdentifier
                                mmcProductIdentifier = NumberUtil.tryParseInteger(udrTransaction.keyFields.get(0).value, 0);
                            }
                        }
                    }
                    logger.info("#### mmcProductIdentifier = " + mmcProductIdentifier);
                    logger.info("#### busPartnerSeqId = " + busPartnerSeqId);
                    if (mmcProductIdentifier > 0 && busPartnerSeqId > 0) {
                        // Get BUSINESS_PARTNER.BUS_PARTNER_NM for PRODUCT.BUS_PARTNER_SEQ_ID
                        businessName = mapper.getBusPartnerNm(busPartnerSeqId);
                        // Case-insensitive search for BUS_PARTNER_NM in Business collection (check for businessName match first, then associatedBusinessNames)
                        business = businessManager.getBusinessByName(businessName);
                        if (Objects.isNull(business)) {
                            business = new Business(businessName);
                            business = businessManager.insertBusiness(business);
                        }
                        item = itemManager.findByMmcProductIdentifier(mmcProductIdentifier);
                        if (!Objects.isNull(item) && !item.businessRef.id.equals(business.getId())) {
                            logger.info("#### Updating " + item.enterpriseProductIdentifier);
                            item.businessRef = business.getRef();
                            itemManager.updateItem(item);
                        }
                    }
                }
            }
        }
    }
}
