package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.Device;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;

@Dependent
public class DeviceDao extends BaseAbiDao<Device> {
    public DeviceDao() {
        super(Device.class, "device");
    }

    public Device getByDeviceCode(String deviceCode) {
        Query<Device> query = this.getQuery();
        query.criteria("deviceCode").equal(deviceCode);
        return query.get();
    }
}
