import {Discrepancy} from './discrepancy.model';
import {Metadata} from '../../../models/metadata.model';
import {DueinRef} from './dueIn-ref.model';
import {Attachment, Note} from '@lc-app-models';
import {DueOutRef} from './dueOut-ref.model';

export class ReceiptDetail {
  public id: string;
  public dueinRef: DueinRef;
  public discrepancies: Array<Discrepancy>;
  public notes: Array<Note>;
  public dueOuts: Array<DueOutRef>;
  public attachments: Array<Attachment>;

  constructor(obj?: ReceiptDetail) {
    this.id = obj && obj.id || '';
    this.dueinRef = obj && obj.dueinRef || null;  // <-- we should not allow this to be null...what is the standard here
    this.discrepancies = obj && obj.discrepancies || [];
    this.notes = obj && obj.notes || [];
    this.dueOuts = obj && obj.dueOuts || [];
    this.attachments = obj && obj.attachments || [];
  }
}
