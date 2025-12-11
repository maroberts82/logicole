export class TreeDragData<T> {
  public dataItem: T;
  public parentId: string;
  public index: number;

  constructor(data: T, parentId: string, location: number) {
    this.dataItem = data;
    this.parentId = parentId;
    this.index = location;
  }
}
