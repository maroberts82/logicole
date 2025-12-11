
export class EquipmentRequestPrioritization {
  public id: string;
  public approvedOrgId: string;
  public criticalCode: string;
  public customer: string;
  public equipmentForwardType: string;
  public equipmentRequestId: string;
  public equipmentRequestNumber: string;
  public equipmentRequestTitle: string;
  public nomenclature: string;
  public requestDmlssStatus: string;
  public requestStatus: string;
  public requestTotal: number;
  public selected: boolean;
  public sequence: number;
  public sentForProcurementDate: Date;
  public submittedByOrgId: string;

  // PT only
  public canSendToDmlssAndCancel: boolean;
  public canDelete: boolean;
  public markedForDelete: boolean;

  constructor(obj?: Partial<EquipmentRequestPrioritization>) {
    this.id = obj && obj.id || '';
    this.approvedOrgId = obj && obj.approvedOrgId || '';
    this.criticalCode = obj && obj.criticalCode || '';
    this.customer = obj && obj.customer || '';
    this.equipmentForwardType = obj && obj.equipmentForwardType || '';
    this.equipmentRequestId = obj && obj.equipmentRequestId || '';
    this.equipmentRequestNumber = obj && obj.equipmentRequestNumber || '';
    this.equipmentRequestTitle = obj && obj.equipmentRequestTitle || '';
    this.nomenclature = obj && obj.nomenclature || '';
    this.requestDmlssStatus = obj && obj.requestDmlssStatus || '';
    this.requestStatus = obj && obj.requestStatus || '';
    this.requestTotal = obj && obj.requestTotal || null;
    this.selected = obj && obj.selected || false;
    this.sequence = obj && obj.sequence;
    this.sentForProcurementDate = obj && obj.sentForProcurementDate || null;
    this.submittedByOrgId = obj && obj.submittedByOrgId || '';

    this.canSendToDmlssAndCancel = obj && obj.requestStatus === 'Approved' && obj.requestDmlssStatus === 'Awaiting Prioritization';
    this.canDelete = obj && obj.requestStatus === 'Cancelled' || obj.requestStatus === 'Rejected' || (obj.requestStatus === 'Approved' && obj.requestDmlssStatus !== 'Awaiting Prioritization');
    this.markedForDelete = obj && obj.markedForDelete || false;
  }
}
