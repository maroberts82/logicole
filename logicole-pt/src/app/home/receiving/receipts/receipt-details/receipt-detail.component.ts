import {Component, OnDestroy, OnInit,  ViewChild} from '@angular/core';

import {StateNavigationService} from '../../../../services/state-navigation.service';
import {ReceiptDetailTabNames} from '../../enums/receipt-detail-tab-names.enum';
import {Receipt} from '../../models/receipt.model';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {DueinRef} from '../../models/dueIn-ref.model';
import {ReceiptAttachmentsComponent} from '../receipt-attachments/receipt-attachments.component';
import {ReceiptNotesComponent} from '../receipt-notes/receipt-notes.component';
import {ReceiptDetailService} from '../services/receipt-detail-service';

@Component({
  selector: 'lc-receipt-details',
  templateUrl: './receipt-detail.component.html'
})
export class ReceiptDetailComponent implements OnInit, OnDestroy {

  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public receiptDetail: ReceiptDetail = null;
  public isNewReceiptDetail: boolean = false;

  public receipt: Receipt;
  public isPriceValid: boolean = true;

  @ViewChild('receiptAttachmentsComponent') public receiptAttachmentsComponent: ReceiptAttachmentsComponent;
  @ViewChild('receiptNotesComponent') public receiptNotesComponent: ReceiptNotesComponent;

  constructor( private navigationService: StateNavigationService,
               public receiptDetailService: ReceiptDetailService
             ) { }

  public ngOnInit(): void {
    if (this.receiptDetailService.selectedReceipt) {
      this.receiptDetailService.getReceiptDetailByDueInId(this.receiptDetailService.selectedReceipt?.dueIn?.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(receiptDetail => {
          receiptDetail ? this.receiptDetailService.selectedReceiptDetail = receiptDetail : this.initializeNewReceiptDetail();
          this.receiptDetailService.selectedReceiptDetailId = this.receiptDetailService.selectedReceiptDetail.id;
        });
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private initializeNewReceiptDetail(){
    this.isNewReceiptDetail = true;
    this.receiptDetailService.selectedReceiptDetail = new ReceiptDetail();
    this.addReferenceDataToReceiptDetail();
  }

  public get receiptDetailTabNames() {
    return ReceiptDetailTabNames;
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public goBack(): void {
    this.receiptDetailService.selectedReceipt = new Receipt();
    this.receiptDetailService.selectedReceiptDetail = new ReceiptDetail();
    this.receiptDetailService.receiptDetailActiveTab = ReceiptDetailTabNames.DISCREPANCY;
    this.navigationService.back();
  }

  private addReferenceDataToReceiptDetail() {
    this.addDueinRefToReceiptDetail();
    this.addDueOutsToReceiptDetail();
    this.addNotesToReceiptDetail();
  }

  private addDueinRefToReceiptDetail() {
    const newDueinRef: DueinRef = new DueinRef();
    newDueinRef.id = this.receiptDetailService.selectedReceipt?.dueIn?.id;
    newDueinRef.orderItemLineId = this.receiptDetailService.selectedReceipt?.dueIn?.orderItemLineId;
    newDueinRef.buyerRef = this.receiptDetailService.selectedReceipt?.dueIn?.buyerRef;
    newDueinRef.callNumber = this.receiptDetailService.selectedReceipt?.dueIn?.callNumber;
    newDueinRef.documentNumber = this.receiptDetailService.selectedReceipt?.dueIn?.documentNumber;
    this.receiptDetailService.selectedReceiptDetail.dueinRef = newDueinRef;
  }

  private addDueOutsToReceiptDetail() {
    this.receiptDetailService.selectedReceiptDetail.dueOuts = [];
  }

  private addNotesToReceiptDetail() {
    this.receiptDetailService.selectedReceiptDetail.notes = [];
  }

}
