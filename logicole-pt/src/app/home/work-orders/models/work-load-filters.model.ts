export class WorkLoadFilters {
  public dateRange?: boolean;
  public installation?: boolean;
  public site?: boolean;
  public facility?: boolean;
  public businessContact?: boolean;
  public frequency?: boolean;

  constructor(obj?: WorkLoadFilters) {
    this.dateRange = obj && obj.dateRange;
    this.installation = obj && obj.installation;
    this.site = obj && obj.site;
    this.facility = obj && obj.facility;
    this.businessContact = obj && obj.businessContact;
    this.frequency = obj && obj.frequency;
  }
}
