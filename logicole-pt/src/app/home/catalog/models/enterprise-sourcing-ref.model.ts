import {ItemRef} from './item-ref.model';

export class EnterpriseSourcingRef {
  public id: string;
  public gtin: string;
  public itemRef: ItemRef;
  public enterpriseSourcingIdentifier: string;
  public nsn: string;
  public sellerProductIdentifier: string;

  constructor(obj?: EnterpriseSourcingRef) {
    this.id = obj && obj.id;
    this.gtin = obj && obj.gtin;
    this.itemRef = obj && obj.itemRef || new ItemRef();
    this.enterpriseSourcingIdentifier = obj && obj.enterpriseSourcingIdentifier;
    this.nsn = obj && obj.nsn;
    this.sellerProductIdentifier = obj && obj.sellerProductIdentifier;
  }
}
