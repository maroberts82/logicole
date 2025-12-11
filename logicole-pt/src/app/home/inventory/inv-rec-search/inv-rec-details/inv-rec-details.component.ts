import {Component, OnInit, OnDestroy} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InventoryService} from '../../services/inventory.service';
import {InvRecord} from '../../models/inv-record.model';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'lc-inv-rec-details',
  templateUrl: 'inv-rec-details.component.html',
})
export class InvRecDetailsComponent implements OnInit, OnDestroy {
  private componentName: string = 'Inventory Record Details Component';

  public selectedInventoryRecord: InvRecord;
  public canSetItemStatus: boolean = false;
  public setStatusButtonText: string = 'Set Record Inactive';
  protected destroy$: Subject<boolean> = new Subject<boolean>();


  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public inventoryService: InventoryService) {
    this.logger.info(`${this.componentName} - Start`);
  }

  public ngOnInit() {
    this.selectedInventoryRecord = new InvRecord(this.inventoryService.selectedInventoryRecord);
    this.determineIfSelectedInventoryItemHasShelfQuantity();
    this.setItemActiveStatusText();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public setInventoryItemStatus() {
    this.inventoryService.setInventoryRecordStatus()
      .pipe(takeUntil(this.destroy$))
      .subscribe(item => {
        this.selectedInventoryRecord = item;
        this.inventoryService.setSelectedInventoryRecord(item);
        this.setItemActiveStatusText();
        this.navigationService.navigateToState(RouteConstants.INVENTORY_REC_SEARCH, true);
    });
  }

  public determineIfSelectedInventoryItemHasShelfQuantity() {
    if (this.inventoryService.selectedInventoryRecord.recordTotalOnHandBalance.onHandQuantity > 0 &&
      this.inventoryService.selectedInventoryRecord.recordStatus === this.inventoryService.ACTIVE) {
      this.canSetItemStatus = false;
    } else {
      this.canSetItemStatus = true;
    }
  }

  public setItemActiveStatusText() {
    if (this.selectedInventoryRecord.recordStatus === this.inventoryService.ACTIVE) {
      this.setStatusButtonText = 'Set Record Inactive';
    } else {
      this.setStatusButtonText = 'Set Record Active';
    }

  }

  public goBack(): void {
    if (this.navigationService.getReturnRoute().name === RouteConstants.INVENTORY_MANAGEMENT.name) {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_MANAGEMENT);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_SEARCH);
    }
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }
}
