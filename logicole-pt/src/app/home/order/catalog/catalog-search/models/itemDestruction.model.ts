export class ItemDestruction {
  public destructCd: string;
  public destructDesc: number;

  constructor(obj?: any);
  constructor(obj: ItemDestruction) {
    this.destructCd = obj && obj.destructCd || null;
    this.destructDesc = obj && obj.destructDesc || null;
  }
}
