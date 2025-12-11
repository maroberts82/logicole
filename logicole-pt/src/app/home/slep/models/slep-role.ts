export class SlepRole {
  public id: string;
  public name: string;
  public description: string;

  public isServiceSelectable: boolean;
  public isDodaacSelectable: boolean;
  public isDodaacMultiSelectable: boolean;

  constructor(obj?: SlepRole) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;

    this.isDodaacSelectable = obj && obj.isDodaacSelectable || false;
    this.isServiceSelectable = obj && obj.isServiceSelectable || false;
    this.isDodaacMultiSelectable = obj && obj.isDodaacMultiSelectable || false;
  }
}
