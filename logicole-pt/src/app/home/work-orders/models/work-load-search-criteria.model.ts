export class WorkLoadSearchCriteria {
  public id: string;
  public fromDate: Date;
  public toDate: Date;
  public organization: string;
  public businessContactId: string;
  public frequencyId: string;
  public installationId: string;
  public siteId: string;
  public siteName: string;
  public facilityId: string;
  public scheduleIdentifier: string;
  public procedureIdentifier: string;
  public nextMonth: boolean;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.fromDate = obj && obj.fromDate;
    this.toDate = obj && obj.toDate;
    this.organization = obj && obj.organization;
    this.businessContactId = obj && obj.businessContactId;
    this.frequencyId = obj && obj.frequencyId;
    this.installationId = obj && obj.installationId;
    this.siteId = obj && obj.siteId;
    this.siteName = obj && obj.siteName;
    this.facilityId = obj && obj.facilityId;
    this.scheduleIdentifier = obj && obj.scheduleIdentifier;
    this.procedureIdentifier = obj && obj.procedureIdentifier;
    this.nextMonth = obj && obj.nextMonth;
  }
}
