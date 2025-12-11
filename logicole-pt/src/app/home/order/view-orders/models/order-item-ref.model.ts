import {Catalog} from 'app/home/catalog/models/catalog.model';

export class OrderItemRef {
  public id: string;
  public cancelledQuantity: number;
  public increasedQuantity: number;
  public catalog: Catalog;
  public price: number;
  public receivedQuantity: number;
  public remainingQuantity: number;
  public requestedQuantity: number;

  constructor(obj?: OrderItemRef) {
    this.id = obj && obj.id;
    this.cancelledQuantity = obj && obj.cancelledQuantity || 0;
    this.increasedQuantity = obj && obj.increasedQuantity;
    this.catalog = obj && obj.catalog;
    this.price = obj && obj.price;
    this.receivedQuantity = obj && obj.receivedQuantity || 0;
    this.remainingQuantity = obj && obj.remainingQuantity || 0;
    this.requestedQuantity = obj && obj.requestedQuantity || 0;
  }
}

