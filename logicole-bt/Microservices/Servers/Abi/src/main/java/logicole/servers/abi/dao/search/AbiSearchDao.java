package logicole.servers.abi.dao.search;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AbiSearchDao extends BaseAbiDao<AbiCatalogBase> {

    public AbiSearchDao() {
        super(AbiCatalogBase.class, "abiCatalog");
    }

    public List<String> getCommodityTypes() {
        return distinctWhereExists(String.class, "commodityType");
    }

    public List<String> getUnspscSegments() {
        return distinctWhereExists(String.class, "unspscSegment");
    }
}
