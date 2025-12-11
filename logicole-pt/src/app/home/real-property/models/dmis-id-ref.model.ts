export class DmisIdRef {
  public id: string;
  public dmisId: string;
  public facilityName: string;

  // PT Only for Dropdown
  public optionValue: string = '';

  constructor(obj?: DmisIdRef) {
    this.id = obj && obj.id || null;
    this.dmisId = obj && obj.dmisId || '';
    this.facilityName = obj && obj.facilityName || '';
    this.createOptionValue();
  }

  private createOptionValue() {
    if (this.dmisId !== '') {
      this.optionValue = this.dmisId + ' - ' + this.facilityName;
    }
  }
}
