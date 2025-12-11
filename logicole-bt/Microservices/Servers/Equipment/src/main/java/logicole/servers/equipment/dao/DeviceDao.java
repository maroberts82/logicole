package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.Device;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class DeviceDao extends BaseEquipmentDao<Device> {

    private static final String COLLECTION_NAME = "Device";

    private static final String DEVICE_CODE_FIELD = "deviceCode";
    private static final String NOMENCLATURE_FIELD = "nomenclature";
    private static final String IS_RETIRED_FIELD = "isRetired";

    public DeviceDao() {
        super(Device.class, COLLECTION_NAME);
    }

    public List<Device> findCodeAndText() {
        Query<Device> query = getQuery();
        query.project(DEVICE_CODE_FIELD, true).project(NOMENCLATURE_FIELD, true)
                .field(IS_RETIRED_FIELD).equal(false);
        query.order(Sort.ascending(NOMENCLATURE_FIELD));
        return query.asList();
    }

    public List<Device> getAllDeviceCodes() {
        Query<Device> query = getQuery();
        query.project(DEVICE_CODE_FIELD, true)
                .field(IS_RETIRED_FIELD).equal(false);
        query.order(Sort.ascending(DEVICE_CODE_FIELD));
        return query.asList();
    }

    public List<Device> getDevicesByDeviceCodes(List<String> deviceCodes) {
        Query<Device> query = getQuery();
        query.field(DEVICE_CODE_FIELD).hasAnyOf(deviceCodes);
        query.order(Sort.ascending(DEVICE_CODE_FIELD));
        return query.asList();
    }
}
