export class FacilityChildrenStatus {
  public childType: string;
  public statusType: string;
  public statusValue: string;
  public count: number = 0;

  constructor(obj?: FacilityChildrenStatus) {
    this.childType = obj && obj.childType || '';
    this.statusType = obj && obj.statusType || '';
    this.statusValue = obj && obj.statusValue || '';
    this.count = obj && obj.count || 0;
  }
}
