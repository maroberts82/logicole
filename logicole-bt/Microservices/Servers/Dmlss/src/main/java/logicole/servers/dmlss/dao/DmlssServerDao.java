package logicole.servers.dmlss.dao;

import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class DmlssServerDao extends BaseDmlssDao<DmlssServer> {
    public DmlssServerDao() {
        super(DmlssServer.class, "DmlssServer", true);
    }

    public void updateDmlssServerFunctions(DmlssServer dmlssServer) {
        beginUpdate(dmlssServer.getId())
                .set(EFields.dmlssServerFunctions.fieldName, dmlssServer.dmlssServerFunctions)
                .commit();
    }

    public enum EFields {
        id("_id"),
        dodaac("dodaac"),
        hostname("hostname"),
        ip("ip"),
        lastCriticalItemInventoryPull("lastCriticalItemInventoryPull"),
        lastConnectivityResult("lastConnectivityResult"),
        allowCriticalItemInventory("criticalItemInventoryPullConfiguration.isAllowed"),
        dmlssServerFunctions("dmlssServerFunctions"),
        ;

        public final String fieldName;

        EFields(String fieldName) {
            this.fieldName = fieldName;
        }
    }

    public List<DmlssServer> getDmlssServerForCriticalItemInventory() {
        Query<DmlssServer> query = getQuery();
        query
                .and(
                        query.criteria(EFields.ip.fieldName).exists()
                        , query.criteria(EFields.ip.fieldName).notEqual(null)
                        , query.criteria(EFields.allowCriticalItemInventory.fieldName).equal(Boolean.TRUE));
        return query.asList();
    }

    public DmlssServer setAllowCriticalItemInventory(String id, Boolean allowCriticalItemInventory) {
        Query<DmlssServer> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<DmlssServer> ops = this.getDatabaseOperation();
        ops.set(EFields.allowCriticalItemInventory.fieldName, allowCriticalItemInventory);
        update(query, ops);
        return findById(id);
    }

    public List<DmlssServer> setAllowCriticalItemInventoryAll(Boolean allowCriticalItemInventory) {
        Query<DmlssServer> query = getQuery();

        UpdateOperations<DmlssServer> ops = this.getDatabaseOperation();
        ops.set(EFields.allowCriticalItemInventory.fieldName, allowCriticalItemInventory);
        update(query, ops);
        return findAll();
    }

    public void updateServerConnectityResults(DmlssServer dmlssServer) {
        UpdateOperations databaseOperation = getDatabaseOperation();
        databaseOperation.set(EFields.lastConnectivityResult.fieldName, dmlssServer.lastConnectivityResult);
        update(dmlssServer.getId(), databaseOperation);
    }

    public DmlssServer findByDodaac(String dodaac) {
        Query<DmlssServer> query = getQuery();
        query.field(EFields.dodaac.fieldName).equalIgnoreCase(dodaac);
        return query.get();
    }
}
