import {InvPointOfContact} from './inv-point-of-contact.model';
import {InvNodeRef} from './inv-node-ref.model';
import {InvExcessRequest} from './inv-excess-request.model';
import {InventorySystemRef} from './inv-system-ref.model';
import {InvExcessReport} from './inv-excess-report.model';
import {InvRecordRef} from './inv-record-ref.model';
import { Product } from 'app/home/order/catalog/catalog-search/models/product.model';

export class InvExcess {
  public id: string;
  public reportingService: string;
  public itemId: string;
  public itemDescription: string;
  public enterpriseProductIdentifier: string;
  public unitOfSale: string;
  public unitOfSalePrice: number;
  public product: Product;
  public inventoryRecordId: string;
  public reportingOrgRef: InvNodeRef;
  public inventoryOwnerRef: InventorySystemRef;
  public reportedQty: number;
  public reportedDate: Date;
  public allServicesDate: Date;
  public dispositionDate: Date;
  public reportingOrgContact: InvPointOfContact;
  public availableQty: number;
  public cancelQty: number;
  public totalDays: number;
  public isActive: boolean;
  public sendToDRMO: boolean;
  public excessReports: InvExcessReport[];
  public excessRequests: InvExcessRequest[];
  public createdByRef: InvRecordRef;
  public createdDate: Date;
  public updatedByRef: InvRecordRef;
  public updatedDate: Date;
  public unitOfSalePriceQty: number;
  public requestQty: number;
  public qtyRequest: number;

  constructor(obj?: InvExcess) {
    this.id = obj && obj.id || '';
    this.reportingService = obj && obj.reportingService || '';
    this.itemId = obj && obj.itemId || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.unitOfSale = obj && obj.unitOfSale || '';
    this.unitOfSalePrice = obj && obj.unitOfSalePrice || 0;
    this.product = obj && obj.product || new Product();
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    this.reportingOrgRef = obj && obj.reportingOrgRef || new InvNodeRef();
    this.inventoryOwnerRef = obj && obj.inventoryOwnerRef || new InventorySystemRef();
    this.reportedQty = obj && obj.reportedQty || 0;
    this.reportedDate = obj && obj.reportedDate || new Date();
    this.allServicesDate = obj && obj.allServicesDate || new Date();
    this.dispositionDate = obj && obj.dispositionDate || new Date();
    this.reportingOrgContact = obj && obj.reportingOrgContact || new InvPointOfContact();
    this.availableQty = obj && obj.availableQty || 0;
    this.cancelQty = obj && obj.cancelQty || 0;
    this.totalDays = obj && obj.totalDays || 0;
    this.isActive = obj && obj.isActive || false;
    this.sendToDRMO = obj && obj.sendToDRMO || false;
    if (obj && obj.excessReports) {
      this.excessReports = [];
      for (let i = 0; i < obj.excessReports.length; i++) {
        this.excessReports.push(obj.excessReports[i]);
      }
    } else {
      this.excessReports = [];
    }
    if (obj && obj.excessRequests) {
      this.excessRequests = [];
      for (let i = 0; i < obj.excessRequests.length; i++) {
        this.excessRequests.push(obj.excessRequests[i]);
      }
    } else {
      this.excessRequests = [];
    }
    this.createdByRef = obj && obj.createdByRef || new InvRecordRef();
    this.createdDate = obj && obj.createdDate || new Date();
    this.updatedByRef = obj && obj.updatedByRef || new InvRecordRef();
    this.updatedDate = obj && obj.updatedDate || new Date();
    this.unitOfSalePriceQty = obj && obj.unitOfSalePriceQty || 0;
    this.requestQty = obj && obj.requestQty || 0;
    this.qtyRequest = obj && obj.qtyRequest || 0; // TODO is this the same as requestQty?
  }
}
