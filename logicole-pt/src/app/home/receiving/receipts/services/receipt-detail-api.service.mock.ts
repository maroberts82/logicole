import {ReceiptDetail} from '../../models/receipt-detail.model';
import {Observable, of} from 'rxjs';
import {Attachment, Note} from '@lc-app-models';
import {DueOut} from '../../../fulfillment/models/dueout.model';

export class ReceiptDetailApiServiceMock {
  public createReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
    return of(new ReceiptDetail());
  }

  public updateReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
    return of(new ReceiptDetail());
  }

  public getReceiptDetailByDueInId(id: string): Observable<ReceiptDetail> {
    return of(new ReceiptDetail());
  }

  public getMaxAttachmentSize() {
    return of(1000);
  }

  public saveAttachment(id: string, attachment: Attachment): Observable<Attachment> {
    return of(new Attachment());
  }

  public removeAttachment(id: string, fileId: string): Observable<boolean> {
    return of(true);
  }

  public saveNote(id: string, noteToSave: Note) {
    return of(new ReceiptDetail());
  }

  public deleteNote(id: string, noteId: string) {
    return of(new ReceiptDetail());
  }

  public getDueOutListByDueInId(dueInId: string): Observable<DueOut[]> {
    const dueOuts: DueOut[] = [];
    const x = new DueOut();
    dueOuts.push(x);
    return of(dueOuts);

  }


}
