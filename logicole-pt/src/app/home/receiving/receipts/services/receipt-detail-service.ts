import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ReceiptDetailApiService} from './receipt-detail-api.service';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {Observable, Subject} from 'rxjs';
import {Receipt} from '../../models/receipt.model';
import {ReceiptDetailTabNames} from '../../enums/receipt-detail-tab-names.enum';
import {ReceiptService} from '../services/receipt.service';
import {Attachment, Note} from '@lc-app-models';
import {DueinRef} from '../../models/dueIn-ref.model';

@Injectable()
export class ReceiptDetailService {
  public selectedReceipt: Receipt = new Receipt();
  public selectedReceiptDetail: ReceiptDetail = null;
  public selectedReceiptDetailId: string;
  public receiptDetailActiveTab: ReceiptDetailTabNames = ReceiptDetailTabNames.DISCREPANCY;

  public disableAddDiscrepancySubj: Subject<boolean> = new Subject<boolean>();
  public disableAddDiscrepancy$ = this.disableAddDiscrepancySubj.asObservable();

  public disableAddNoteSubj: Subject<boolean> = new Subject<boolean>();
  public disableAddNote$ = this.disableAddNoteSubj.asObservable();

  public isNewReceiptDetailAndHasBeenSavedAlreadySubj: Subject<boolean> = new Subject<boolean>();
  public isNewReceiptDetailAndHasBeenSavedAlready$ = this.isNewReceiptDetailAndHasBeenSavedAlreadySubj.asObservable();

  constructor(private logger: LoggerService,
              private receiptService: ReceiptService,
              private receiptDetailApiService: ReceiptDetailApiService) {
  }

  public createReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
    return this.receiptDetailApiService.createReceiptDetail(receiptDetail);
  }

  public updateReceiptDetail(receiptDetail: ReceiptDetail): Observable<ReceiptDetail> {
    return this.receiptDetailApiService.updateReceiptDetail(receiptDetail);
  }

  public getReceiptDetailByDueInId(dueinId: string): Observable<ReceiptDetail> {
    return this.receiptDetailApiService.getReceiptDetailByDueInId(dueinId);
  }

  public alertDiscrepancyListThatReceiptDetailHasBeenSaved() {
    this.isNewReceiptDetailAndHasBeenSavedAlreadySubj.next(true);
  }

  public disableAddDiscrepancyButton() {
    this.disableAddDiscrepancySubj.next(true);
  }

  public enableAddDiscrepancyButton() {
    this.disableAddDiscrepancySubj.next(false);
  }
  public setSelectedReceiptDetail(receiptDetail: ReceiptDetail) {
    this.selectedReceiptDetail = new ReceiptDetail(receiptDetail);
  }

  public addReferenceDataToReceiptDetail() {
    const newDueInRef: DueinRef = new DueinRef();
    newDueInRef.id = this.selectedReceipt.dueIn?.id;
    newDueInRef.buyerRef = this.selectedReceipt?.dueIn?.buyerRef;
    newDueInRef.callNumber = this.selectedReceipt?.dueIn?.callNumber;
    newDueInRef.documentNumber = this.selectedReceipt?.dueIn?.documentNumber;
    this.selectedReceiptDetail.dueinRef = newDueInRef;
  }

  public removeAttachment(fileId: string): Observable<boolean> {
    return this.receiptDetailApiService.removeAttachment(this.selectedReceiptDetail.id, fileId);
  }

  public saveNote(id: string, noteToSave: Note) {
    return this.receiptDetailApiService.saveNote(id, noteToSave);
  }

  public saveAttachment(id: string, attachment: Attachment): Observable<Attachment> {
    return this.receiptDetailApiService.saveAttachment(id, attachment);
  }

  public deleteNote(id: string, noteId: string) {
    return this.receiptDetailApiService.deleteNote(id, noteId);
  }

}
