import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {ReceiptDetailService} from '../../../services/receipt-detail-service';
import {Discrepancy} from '../../../../models/discrepancy.model';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-discrepancies-list',
  templateUrl: './discrepancies-list.component.html'
})
export class DiscrepanciesListComponent implements OnInit, OnDestroy {

  @Input() public isNewReceiptDetail: boolean;
  public addDiscrepancyButtonIsDisabled: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public receiptDetailService: ReceiptDetailService) { }

  public ngOnInit(): void {
    this.receiptDetailService.disableAddDiscrepancy$.pipe(
      takeUntil(this.destroy$)
    ).subscribe(saveCompleted => {
      this.addDiscrepancyButtonIsDisabled = saveCompleted;
    });

    this.receiptDetailService.isNewReceiptDetailAndHasBeenSavedAlready$.pipe(
      takeUntil(this.destroy$)
    ).subscribe(saveHasOccurred => {
      if (saveHasOccurred) {
        this.isNewReceiptDetail = false;
      }
    });
  }

  public ngOnDestroy() {
      this.destroy$.next(true);
      this.destroy$.complete();
  }

  public addDiscrepancy() {
    const newDiscrepancy = new Discrepancy();
    newDiscrepancy.isNewRecord = true;
    newDiscrepancy.dueInQuantity = this.receiptDetailService.selectedReceipt?.dueIn?.quantity;
    newDiscrepancy.createdDate = new Date();
    this.receiptDetailService.selectedReceiptDetail?.discrepancies?.push(newDiscrepancy);
    this.receiptDetailService.disableAddDiscrepancyButton();
  }
}
