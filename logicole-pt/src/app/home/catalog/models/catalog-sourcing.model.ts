import {Catalog} from './catalog.model';
import {PackagingDetail} from './packaging-detail.model';
import {CatalogItem} from './catalog-item.model';

export class CatalogSourcing {
  public catalogItemIdentifier: string;
  public templateRecord: CatalogItem;
  public catalogSourcingRecords: Array<Catalog>;

  constructor(obj?: any) {
    this.catalogItemIdentifier = obj && obj.catalogItemIdentifier || '';
    this.templateRecord = obj && obj.templateRecord || null;
    this.catalogSourcingRecords = obj && obj.catalogSourcingRecords || [];
  }
}
