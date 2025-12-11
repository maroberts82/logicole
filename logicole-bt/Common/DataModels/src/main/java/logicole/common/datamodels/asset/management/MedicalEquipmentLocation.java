package logicole.common.datamodels.asset.management;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class MedicalEquipmentLocation {
    //TODO: ok to have (RP Installation) Site, Facility, Floor, Room in LocationInformation?
    public String clinicalRoomCode;
    public String permanentLocation;
    public String temporaryLocation;
    public String locationId;
    public String SubLocationId;
    public String rtlsLocation;
    @LcJsonFormatDate
    public Date rtlsDate;
    public String atsRfidTagValue;
    public String atsScannedBy;

}
