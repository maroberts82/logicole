export class FieldConfig {
  public name: string;
  public labelValue: string;
  public display: boolean;

  constructor(obj?: FieldConfig) {
    this.name = obj && obj.name || null;
    this.labelValue = obj && obj.labelValue || null;
    this.display = obj && obj.display || null;
  }
}
