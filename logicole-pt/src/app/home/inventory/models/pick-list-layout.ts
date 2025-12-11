export class PickListLayout {
  public breakBy: string = '';
  public sortPrimary: string = '';
  public sortSecondary: string = '';
  public sortTertiary: string = '';

  constructor(obj?: PickListLayout) {
    this.breakBy = obj && obj.breakBy || '';
    this.sortPrimary = obj && obj.sortPrimary || '';
    this.sortSecondary = obj && obj.sortSecondary || '';
    this.sortTertiary = obj && obj.sortTertiary || '';
  }
}
