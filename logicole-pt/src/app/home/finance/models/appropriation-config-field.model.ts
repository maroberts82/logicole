export class AppropriationConfigField {
  public name: string;
  public defaultValue: string;
  public isDisplayed: boolean;
  public isEditable: boolean;

  constructor(obj?: any) {
    this.name = obj && obj.name || '';
    this.defaultValue = obj && obj.defaultValue || '';
    this.isDisplayed = obj && obj.isDisplayed || false;
    this.isEditable = obj && obj.isEditable || false;
  }
}
