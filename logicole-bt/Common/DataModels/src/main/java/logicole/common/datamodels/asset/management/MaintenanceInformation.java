package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.maintenance.MaintenanceEvents;

import java.util.ArrayList;
import java.util.List;

public class MaintenanceInformation {
    public boolean isMaintenanceScheduleRequired;
    public boolean isMaintenancePerformedOnParentAsset;
    public List<MaintenanceEvents> maintenanceEvents = new ArrayList<>();
}
