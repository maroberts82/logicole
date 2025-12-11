import {InvNodeRef} from './inv-node-ref.model';
import {InvRecordRef} from './inv-record-ref.model';

export class InvExcessRequest {
  public excessRequestId: string;
  public excessReportIndex: number;
  public requestingOrgRef: InvNodeRef;
  public requestedQty: number;
  public isRequestForLog: boolean;
  public requestDate: Date;
  public dispositionDate: Date;
  public shippingStatus: string;
  public shippingStatusDate: Date;
  public delinquentDaysQty: number;
  public shippedQty: number;
  public receivedQty: number;
  public tcnGbl: string;
  public shipmentMode: string;
  public shipmentDate: Date;
  public receiptDate: Date;
  public isActive: boolean;
  public createdByRef: InvRecordRef;
  public createdDate: Date;
  public updatedByRef: InvRecordRef;
  public updatedDate: Date;

  constructor(obj?: InvExcessRequest) {
    this.excessRequestId = obj && obj.excessRequestId || '';
    this.excessReportIndex = obj && obj.excessReportIndex || 0;
    this.requestingOrgRef = obj && obj.requestingOrgRef || new InvNodeRef();
    this.requestedQty = obj && obj.requestedQty || 0;
    this.isRequestForLog = obj && obj.isRequestForLog || false;
    this.requestDate = obj && obj.requestDate || new Date();
    this.dispositionDate = obj && obj.dispositionDate || new Date();
    this.shippingStatus = obj && obj.shippingStatus || '';
    this.shippingStatusDate = obj && obj.shippingStatusDate || new Date();
    this.delinquentDaysQty = obj && obj.delinquentDaysQty || 0;
    this.shippedQty = obj && obj.shippedQty || 0;
    this.receivedQty = obj && obj.receivedQty || 0;
    this.tcnGbl = obj && obj.tcnGbl || '';
    this.shipmentMode = obj && obj.shipmentMode || '';
    this.shipmentDate = obj && obj.shipmentDate || new Date();
    this.receiptDate = obj && obj.receiptDate || new Date();
    this.isActive = obj && obj.isActive || false;
    this.createdByRef = obj && obj.createdByRef || new InvRecordRef();
    this.createdDate = obj && obj.createdDate || new Date();
    this.updatedByRef = obj && obj.updatedByRef || new InvRecordRef();
    this.updatedDate = obj && obj.updatedDate || new Date();
  }
}
