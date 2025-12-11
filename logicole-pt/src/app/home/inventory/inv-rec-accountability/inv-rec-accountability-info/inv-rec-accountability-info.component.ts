import {Component, OnInit, OnDestroy, ViewChild} from '@angular/core';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {InventoryApiService} from '../../services/inventory-api.service';

@Component({
  selector: 'lc-inv-rec-accountability-info',
  templateUrl: './inv-rec-accountability-info.component.html',
  styles: []
})
export class InvRecAccountabilityInfoComponent implements OnInit, OnDestroy {

  public productImagePath: string = '/assets/images/imageNotAvailable.jpg';

  public collapsed: boolean = false;
  public inventoryRecordCopy: InvRecord;

  public collapseInventoryRecordInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isInventoryRecordInfoFormEnabled: boolean = true;
  public savingInventoryRecordInfo: boolean = false;
  // will be taken out once the field is there in data
  public isCriticalItem: boolean = false;

  public retrievingProductInfo: boolean = false;
  public isProductInfoDisplayed: boolean = false;
  public displayProductInfoButtonText: string = 'Display Product Information';
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('inventoryRecordInfoForm', { static: false }) public inventoryRecordInfoForm: NgForm;

  constructor(private logger: LoggerService,
              public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.inventoryService.invRecInformationSectionEditable = false;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToInformationEditMode() {
    // make a new instance of the selectedInventoryRecord so if we cancel it can be restored
    this.inventoryRecordCopy = new InvRecord(this.inventoryService.getSelectedInventoryRecord());
    this.inventoryService.invRecInformationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.isFormValid(this.inventoryRecordInfoForm)) {
      this.save();
      this.inventoryService.invRecInformationSectionEditable = false;
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    this.inventoryService.invRecInformationSectionEditable = false;
  }

  public save() {
    this.savingInventoryRecordInfo = true;
    this.inventoryApiService.saveInventoryRecordInfo(this.inventoryRecordCopy).pipe(
      tap(() => {
        this.savingInventoryRecordInfo = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvRecord) => {
      // this.logger.debug(`result = ${JSON.stringify(result)}`);
      this.inventoryService.selectedInventoryRecord = result;
      this.inventoryService.setSelectedInventoryRecord(this.inventoryService.selectedInventoryRecord);
      this.notificationService.successMsg('The Inventory Record Information has been saved');
      this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
    });
  }

  public productLinkOptionsClicked(data: any) {
    this.logger.debug(`productLinkOptionsClicked() - data = ${JSON.stringify(data)}`);
  }

  public retrieveProductInfo() {
    this.logger.debug(`retrieveProductInfo()`);
    this.isProductInfoDisplayed = !this.isProductInfoDisplayed;
    if (this.isProductInfoDisplayed) {
      this.displayProductInfoButtonText = 'Hide Product Information';
    } else {
      this.displayProductInfoButtonText = 'Display Product Information';
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }
}
