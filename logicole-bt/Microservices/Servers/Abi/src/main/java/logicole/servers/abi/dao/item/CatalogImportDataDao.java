package logicole.servers.abi.dao.item;

import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class CatalogImportDataDao extends BaseAbiDao<CatalogImportData> {
    private static final String COLLECTION_NAME = "CatalogImportData";

    private static final String REQUEST_NAME = "requestName";
    private static final String REQUEST_DATE = "requestDate";
    private static final String REQUEST_ID = "requestId";

    public CatalogImportDataDao() {
        super(CatalogImportData.class, COLLECTION_NAME);
    }

    public List<CatalogImportData> findByRequestDate(Date requestDate) {
        Query<CatalogImportData> query = this.getQuery();
        query.criteria(REQUEST_DATE).equal(requestDate);
        return query.asList();
    }

    public List<CatalogImportData> getCatalogImportDataByRequestName(String requestName) {
        Query<CatalogImportData> query = this.getQuery();
        query.criteria(REQUEST_NAME).equal(requestName);
        return query.asList();
    }

    public List<CatalogImportData> getCatalogImportDataByRequestId(String requestId) {
        Query<CatalogImportData> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(requestId);
        return query.asList();
    }
}
