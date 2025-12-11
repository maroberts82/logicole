import {HelpSearchCriteria} from '../../models/help-search-criteria.model';

export class HelpTable {
  public title: string;
  public criteria: HelpSearchCriteria;

  constructor(obj?: any) {
    this.title = obj && obj.title || null;
    if (obj && obj.criteria) {
      this.criteria = new HelpSearchCriteria(obj.criteria);
    } else {
      this.criteria = new HelpSearchCriteria();
    }
    this.criteria.clearAnyValues();
  }

}
