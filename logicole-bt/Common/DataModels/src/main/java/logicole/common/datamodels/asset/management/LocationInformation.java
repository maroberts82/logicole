package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.FloorRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;

import java.util.Date;

public class LocationInformation {
    public String location;
    public String locationId;
    public String otherLocation;
    public String rfidTag;
    public String rtlsLocation;
    public String scannedBy;
    public String subLocation;
    public String temporaryLocation;

    public Date rtlsDate;

    public FacilityRef facilityRef;
    public FloorRef floorRef;
    public InstallationRef installationRef;
    public SiteRef installationSiteRef;
    public SpaceRef spaceRef = new SpaceRef();
    public ZoneRef zoneRef;
}
