export class DeviceCodeNomenclatureOption {

  public optionValue: string;
  public deviceCode: string;
  public nomenclature: string;

  constructor(obj?: DeviceCodeNomenclatureOption) {
    this.optionValue = obj && obj.optionValue || null;
    this.deviceCode = obj && obj.deviceCode || null;
    this.nomenclature = obj && obj.nomenclature || null;
  }
}
