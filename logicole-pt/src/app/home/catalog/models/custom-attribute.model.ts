export class CustomAttribute {
  public name: string;
  public value: string;

  constructor(obj?: CustomAttribute) {
    this.name = obj && obj.name || '';
    this.value = obj && obj.value || '';
  }
}
