
export class GroupItemsPageIndex {
  public listStartIndex: number;
  public listEndIndex: number;

  constructor(obj?: GroupItemsPageIndex) {
    this.listStartIndex = obj && obj.listStartIndex || 0;
    this.listEndIndex = obj && obj.listEndIndex || 0;
  }
}
