import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {Observable} from 'rxjs';
import {Attachment, Note} from '@lc-app-models';
import {DueOut} from '../../../fulfillment/models/dueout.model';

@Injectable()
export class ReceiptDetailApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.RECEIPT_DETAIL_API, logger, http, authenticationService, loaderService);
  }

  public createReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
      return this.post('createReceiptDetail', receiptDetail);
    }

  public updateReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
    return this.post('updateReceiptDetail', receiptDetail);
  }

  public getReceiptDetailByDueInId(id: string): Observable<ReceiptDetail> {
    return this.get('getReceiptDetailByDueInId?id=' + id);
  }

  // Note: BT has lowercase 'b' in by
  // public getDueOutListByEnterpriseProductId(enterpriseProductIdentifier: string): Observable<DueOut[]> {
  //   return this.get('getDueOutListbyEnterpriseProductId?enterpriseProductIdentifier=' + enterpriseProductIdentifier);
  // }
  public getDueOutListByDueInId(dueInId: string): Observable<DueOut[]> {
    return this.get('getDueOutListByDueInId?id=' + dueInId);
  }

  public getReceiptsByBuyerId(buyerId) {
      return this.get('getReceiptsByBuyerId?id=' + buyerId);
    }

  public getMaxAttachmentSize() {
    return this.get('getMaxAttachmentSize');
  }

  public saveAttachment(id: string, attachment: Attachment): Observable<Attachment> {
    return this.post(`saveAttachment?id=${id}`, attachment);
  }

  public removeAttachment(id: string, fileId: string): Observable<boolean> {
    return this.post(`removeAttachment?id=${id}&fileId=${fileId}`, null);
  }

  public saveNote(id: string, noteToSave: Note) {
    return this.post(`saveNote?id=${id}`, noteToSave);
  }

  public deleteNote(id: string, noteId: string) {
    return this.get('removeNote?id=' + id + '&noteId=' + noteId);
  }
}
