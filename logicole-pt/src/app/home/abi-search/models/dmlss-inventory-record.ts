import {SiteCatalogRecordRef} from './site-catalog-record-ref';
import {Metadata} from '../../../models/metadata.model';

export class DmlssInventoryRecord {
  public id: string = '';
  public siteCatalogRecordRef: SiteCatalogRecordRef;
  public productSequenceId: string;
  public packCode: string;
  public packQuantity: number;
  public assemblyInstanceCount: number;
  public operationalLevel: number;
  public dueInQty: number;
  public dueOutQty: number;
  public serviceableQty: number;
  public unserviceableQty: number;
  public suspendedQty: number;
  public fdaQty: number;
  public reparableQty: number;
  public specialProjectsDueInQty: number;
  public specialProjectsOnHandQty: number;
  public dmlssCreateDate: Date;
  public siteDate: Date;
  public burdenedPrice: string;
  public inventoryBalanceType: string;
  public assemblageIdentifier: string;
  public useQuantity: number;
  public _metadata: Metadata;

  // PT Display Fields
  public otherQty: number;
  public modifiedDateFormatted: string;
}
