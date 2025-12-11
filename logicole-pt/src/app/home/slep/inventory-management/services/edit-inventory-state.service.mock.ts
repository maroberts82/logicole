export class EditInventoryStateServiceMock {
  public gridData: Array<any> = [];
  public originalGridData: Array<any> = [];
  public currentDodaac: any = '192206';
  public gridHasUnsavedChanges: boolean = false;
  public repopulateNeeded: boolean;
  public skipDataSort: boolean = false;
  private serviceName: string = 'EditInventoryStateService';

  public reset(): void {
    this.gridData = [];
    this.currentDodaac = null;
    this.gridHasUnsavedChanges = false;
  }

  public setGridDirtyValue(): void {
    this.gridHasUnsavedChanges = true;
  }
}
