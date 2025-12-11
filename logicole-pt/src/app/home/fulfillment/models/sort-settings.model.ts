export class SortSettings {
  public name: string;
  public direction: string;
  public index: number;

  constructor(obj?: SortSettings) {
    this.name = obj && obj.name || '';
    this.direction = obj && obj.direction || '';
    this.index = obj && obj.index || -1;
  }
}
