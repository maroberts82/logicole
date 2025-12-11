package logicole.common.datamodels.maintenance.activity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceActivityRef extends ReferenceObject {
    public String serviceName;
    public String serviceId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MaintenanceActivityRef that = (MaintenanceActivityRef) o;
        return Objects.equals(serviceName, that.serviceName) && Objects.equals(serviceId, that.serviceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), serviceName, serviceId);
    }
}
