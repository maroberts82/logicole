package logicole.common.datamodels.maintenance.plan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaintenanceInterval {
    public EMaintenanceIntervalType intervalType;
    public Integer inUseMonths;
    public Integer mobilityMonths;
    public Integer storedMonths;
}
