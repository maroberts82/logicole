import {DueIn} from './duein.model';
import {ManifestDetail} from './manifest-detail.model';
import {Attachment, Note} from '@lc-app-models';

export class Receipt {
  public id: string;
  public completed: boolean;
  public contractNumber: string;
  public createdDate: Date;
  public dueIn: DueIn;
  public manifestItems: Array<ManifestDetail>;
  public price: number;
  public quantity: number;
  public cancelledQuantity: number;
  public userRef: any;
  public attachments: Attachment[] = [];
  public notes: Note[] = [];

  // PT ONLY
  public receiptQty: number; // sum of manifestItems quantities
  public dueOutQuantity: number;

  constructor(obj?: Receipt) {
    this.id = obj && obj.id || '';
    this.completed = obj && obj.completed || false;
    this.contractNumber = obj && obj.contractNumber || '';
    this.createdDate = obj && obj.createdDate || null;
    this.dueIn = obj && obj.dueIn || null;
    this.price = obj && obj.price || null;
    this.cancelledQuantity = obj && obj.cancelledQuantity || 0;
    this.userRef = obj && obj.userRef || null;
    this.manifestItems = obj && obj.manifestItems || [];
    this.receiptQty = obj?.receiptQty || 0;
    this.dueOutQuantity = obj?.dueOutQuantity || 0;

    if (obj && obj.attachments) {
      this.attachments = [];
      for (let i = 0; i < obj.attachments.length; i++) {
        this.attachments.push(obj.attachments[i]);
      }
    } else {
      this.attachments = [];
    }

    if (obj && obj.notes) {
      this.notes = [];
      for (let i = 0; i < obj.notes.length; i++) {
        this.notes.push(obj.notes[i]);
      }
    } else {
      this.notes = [];
    }
  }
}
