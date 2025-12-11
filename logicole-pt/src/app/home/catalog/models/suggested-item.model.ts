import {Item} from './item.model';

export class SuggestedItem extends Item {
  public source: string;
  public catalogItemIdentifier: string;
  public catalogId: string;

  constructor(obj?: SuggestedItem) {
    super(obj);
    this.source = obj && obj.source || '';
    this.catalogItemIdentifier = obj && obj.catalogItemIdentifier || '';
    this.catalogId = obj && obj.catalogId || '';
  }
}
