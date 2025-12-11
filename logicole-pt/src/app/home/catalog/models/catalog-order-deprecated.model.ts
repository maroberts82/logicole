import {Catalog} from './catalog.model';
import {EnterpriseSourcingRef} from './enterprise-sourcing-ref.model';
import {Item} from './item.model';
import {ItemSummary} from '../item-management/models/item-summary.model';
import {AssemblageRef} from '../../assemblage/models/assemblage-ref.model';

export class CatalogOrderDeprecated extends Catalog {
  public enterpriseSourcingRef: EnterpriseSourcingRef;
  public enterpriseSourcingIdentifier: string;
  public enterpriseProductIdentifier: string;
  public oneTimeBuy: boolean;
  public item: Item;
  public itemSummary: ItemSummary;
  public assemblageRef: AssemblageRef;
  public createdDate: Date;  // from Metadata?
  public packageUnitDescription: string;
  public text: string;
  public orderQuantity: number = 1;

  constructor(obj?: any) {
    super(obj);
    this.enterpriseSourcingRef = obj && obj.enterpriseSourcingRef || new EnterpriseSourcingRef();
    this.enterpriseSourcingIdentifier = obj && obj.enterpriseSourcingIdentifier || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.oneTimeBuy = obj && obj.oneTimeBuy || false;
    this.item = obj && obj.item || new Item();
    this.itemSummary = obj && obj.itemSummary || new ItemSummary();
    this.assemblageRef = obj && obj.assemblageRef || new AssemblageRef();
    this.createdDate = obj && obj.createdDate || null;
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.text = obj && obj.text || '';
    this.orderQuantity = obj && obj.orderQuantity || 1;
  }
}
