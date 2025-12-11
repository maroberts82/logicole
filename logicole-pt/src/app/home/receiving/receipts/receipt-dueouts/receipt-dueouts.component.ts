import {Component, OnDestroy, OnInit} from '@angular/core';
import {ReceiptDetailService} from '../services/receipt-detail-service';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {ReceiptDetailApiService} from '../services/receipt-detail-api.service';
import {Receipt} from '../../models/receipt.model';
import {map, mergeMap, takeUntil} from 'rxjs/operators';
import {DueOut} from '../../../fulfillment/models/dueout.model';
import {forkJoin, Subject} from 'rxjs';
import {LocationService} from '../../../inventory/services/location.service';
import {InventorySystem} from '../../../inventory/models/inv-system.model';

@Component({
  selector: 'lc-receipt-dueouts',
  templateUrl: './receipt-dueouts.component.html'
})
export class ReceiptDueoutsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public selectedReceiptDetail: ReceiptDetail; // may not need depending upon how
  public selectedReceipt: Receipt;
  public dueOuts: DueOut[] = [];
  constructor(public receiptDetailService: ReceiptDetailService,
              private receiptDetailApiService: ReceiptDetailApiService,
              public locationService: LocationService) {

  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  ngOnInit(): void {
    if (this.receiptDetailService.selectedReceipt) {
      /* Get the dueouts list observable. Forkjoin in pipe with call to getInvSys observable and merge the invSys' observable's
         customer description to the output dueoutList observable */
      this.receiptDetailApiService.getDueOutListByDueInId(this.receiptDetailService.selectedReceipt.dueIn?.id).pipe(
        takeUntil(this.destroy$),
        mergeMap((dueOutsResponse: DueOut[]) => {
          return forkJoin(
            dueOutsResponse.map(dueOut => {
              return  this.locationService.getInventorySystemByNodeId(dueOut.customerDueinRef?.buyerRef?.currentNodeRef?.id).pipe(
                map((invSysResponse:InventorySystem) => {
                  dueOut.customerDescription = invSysResponse?.description;
                  return dueOut;
                })
              )
            })
          )}
        )
      ).subscribe((response:DueOut[]) => {
        this.dueOuts = response;
      });
    }
  }

}
