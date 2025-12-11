import {SortSettings} from './sort-settings.model';

export class PickListSortSettings {
  public pickListId: string;
  public sortSetting: SortSettings[];

  constructor(obj?: PickListSortSettings) {
    this.pickListId = obj && obj.pickListId || '';
    this.sortSetting = obj && obj.sortSetting || [];
  }
}
