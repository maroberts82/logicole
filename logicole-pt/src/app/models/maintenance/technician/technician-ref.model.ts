export class TechnicianRef {
  public id: string;
  public pkiDn: string;
  public fullName: string;

  constructor(obj?: TechnicianRef) {
    this.id = obj && obj.id;
    this.pkiDn = obj && obj.pkiDn;
    this.fullName = obj && obj.fullName;
  }

}
