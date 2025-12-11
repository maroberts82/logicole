import {SlepLot} from './slep-lot';
import {Attachment} from '@lc-app-models';

export class SlepProject {
  public id: string;
  public projectId: string;
  public status: string;
  public startDate: string;
  public endDate: string;
  public estimatedFdaCostAmt: number;
  public finalFdaCostAmt: number;
  public comment: string;
  public verificationStatus: string;
  public assignedLots: Array<SlepLot>;
  public action: Array<string>;
  public attachments: Array<Attachment>;

  constructor(obj?: SlepProject) {
    this.id = obj && obj.id || '';
    this.projectId = obj && obj.projectId || '';
    this.status = obj && obj.status || '';
    this.startDate = obj && obj.startDate || '';
    this.endDate = obj && obj.endDate || '';
    this.estimatedFdaCostAmt = obj && obj.estimatedFdaCostAmt || null;
    this.finalFdaCostAmt = obj && obj.finalFdaCostAmt || null;
    this.comment = obj && obj.comment || '';
    this.verificationStatus = obj && obj.verificationStatus || '';
    this.assignedLots = obj && obj.assignedLots || [];
    this.action = obj && obj.action || [];
    this.attachments = obj && obj.attachments || [];
  }
}
