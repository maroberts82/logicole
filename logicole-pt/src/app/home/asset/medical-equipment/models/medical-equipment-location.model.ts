export class MedicalEquipmentLocation {
  public clinicalRoomCode: string;
  public permanentLocation: string;
  public temporaryLocation: string;
  public locationId: string;
  public SubLocationId: string;
  public rtlsLocation: string;
  public rtlsDate: Date;
  public atsRfidTagValue: string;
  public atsScannedBy: string;

  constructor(obj?: MedicalEquipmentLocation) {
    this.clinicalRoomCode = obj && obj.clinicalRoomCode;
    this.permanentLocation = obj && obj.permanentLocation;
    this.temporaryLocation = obj && obj.temporaryLocation;
    this.locationId = obj && obj.locationId;
    this.SubLocationId = obj && obj.SubLocationId;
    this.rtlsLocation = obj && obj.rtlsLocation;
    this.rtlsDate = obj && obj.rtlsDate;
    this.atsRfidTagValue = obj && obj.atsRfidTagValue;
    this.atsScannedBy = obj && obj.atsScannedBy;
  }

}
