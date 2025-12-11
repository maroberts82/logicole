import {Metadata} from '../../../models/metadata.model';

export class SlepLot {
  public nsn: string;
  public nomenclature: string;
  public lotNum: string;
  public status: string;
  public manufacturer: string;
  public origExpDate: string;
  public expDate: string;
  public createdBy?: string;
  public createdDate: string;
  public _metadata: Metadata;
  public addedDodaacId?: string;
  public recentProjectId?: string;
  public ndc?: string;
  public comment?: string;
  public action?: Array<string>;
  public approvedBy?: string;
  public approvedDate?: number;
  public selected: boolean;
  public fdaDecision?: string;
  public fdaDecisionDate?: string;
  public fdaStatus?: string;
  public newExpDate?: string;
  public verifiedBy?: string;
  public verificationStatus?: string;
  public isEditing?: boolean;
  public isNew?: boolean;
  // PT Only
  public origExpDateFormatted: string;
  public expDateFormatted: string;
  public newExpDateFormatted: string;
  public fdaDecisionDateFormatted: string;

  constructor(obj?: SlepLot) {
    this.nsn = obj && obj.nsn || '';
    this.nomenclature = obj && obj.nomenclature || '';
    this.lotNum = obj && obj.lotNum || '';
    this.status = obj && obj.status || '';
    this.manufacturer = obj && obj.manufacturer || '';
    this.origExpDate = obj && obj.origExpDate || '';
    this.expDate = obj && obj.expDate || '';
    this.createdDate = obj && obj.createdDate || '';
    this.createdBy = obj && obj.createdBy || '';
    this._metadata = obj && obj._metadata || new Metadata();
    this.addedDodaacId = obj && obj.addedDodaacId || null;
    this.recentProjectId = obj && obj.recentProjectId || null;
    this.ndc = obj && obj.ndc || null;
    this.comment = obj && obj.comment || null;
    this.action = obj && obj.action || null;
    this.approvedBy = obj && obj.approvedBy || null;
    this.approvedDate = obj && obj.approvedDate || null;
    this.selected = obj && obj.selected || null;
    this.fdaDecision = obj && obj.fdaDecision || '';
    this.fdaDecisionDate = obj && obj.fdaDecisionDate || '';
    this.fdaStatus = obj && obj.fdaStatus || '';
    this.newExpDate = obj && obj.newExpDate || '';
    this.verifiedBy = obj && obj.verifiedBy || '';
    this.verificationStatus = obj && obj.verificationStatus || '';
    this.isEditing = obj && obj.isEditing || null;
    this.isNew = obj && obj.isNew || null;
    this.expDateFormatted = obj && obj.expDateFormatted || '';
    this.origExpDateFormatted = obj && obj.origExpDateFormatted || '';
    this.newExpDateFormatted = obj && obj.newExpDateFormatted || '';
    this.fdaDecisionDateFormatted = obj && obj.fdaDecisionDateFormatted || '';
  }
}
