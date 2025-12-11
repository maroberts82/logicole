import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {InventoryApiService} from '../../services/inventory-api.service';
import {PlanningService} from '../../services/planning.service';
import {InvPlanning} from '../../models/inv-planning.model';
import {Item} from '../../../catalog/models/item.model';

@Component({
  selector: 'lc-inv-rec-info',
  templateUrl: './inv-rec-info.component.html',
  styles: []
})
export class InvRecInfoComponent implements OnInit, OnDestroy {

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
  public planningCopy: InvPlanning;
  public savingInventoryPlanningRecordInfo: boolean = false;
  public selectedItemRecordBasedOnItemRef: Item;

  public levelingTypeCollection: Array<any> = [
    {text: 'SYSTEM', value: 'System'},
    {text: 'MANUAL', value: 'Manual'},
    {text: 'NON_STOCKED', value: 'Non-Stocked'}
  ];

  @ViewChild('inventoryRecordInfoForm') public inventoryRecordInfoForm: NgForm;

  constructor(private logger: LoggerService,
              public inventoryService: InventoryService,
              public planningService: PlanningService,
              private inventoryApiService: InventoryApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.inventoryService.invRecInformationSectionEditable = false;
    if (this.inventoryService.selectedInventoryRecord.itemRef !== null) {
      this.inventoryApiService.getItemById(this.inventoryService.selectedInventoryRecord.itemRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe( result => {
          this.selectedItemRecordBasedOnItemRef = new Item(result);
        });
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToInformationEditMode() {
    // make a new instance of the selectedInventoryRecord so if we cancel it can be restored
    if (this.inventoryService) {
      this.inventoryRecordCopy = new InvRecord(this.inventoryService.getSelectedInventoryRecord());
      this.planningCopy = new InvPlanning(this.inventoryRecordCopy.inventoryPlanning);
      this.inventoryService.invRecInformationSectionEditable = true;
    }
  }

  public saveInformationSection() {
    if (this.isFormValid(this.inventoryRecordInfoForm)) {
      let valid: boolean = true;
      if (this.planningCopy?.currentReorder === 0 && this.planningCopy?.currentLevel === 0) {
        valid = true;
      } else if (this.planningCopy?.currentReorder >= this.planningCopy?.currentLevel) {
        this.notificationService.errorMsg('The Reorder value must be less that the Level');
        valid = false;
      }
      if (valid) {
        this.save();
        this.inventoryService.invRecInformationSectionEditable = false;
      }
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
      this.logger.debug(`result = ${JSON.stringify(result)}`);
      this.updatePlanningInfo(this.inventoryRecordCopy, this.planningCopy);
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

  public updatePlanningInfo(invRec: InvRecord, invPlanning) {
    this.savingInventoryPlanningRecordInfo = true;
    this.planningService.updatePlanningRecord(invPlanning).pipe(
      tap( () => {
        this.savingInventoryPlanningRecordInfo = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe( (result: InvPlanning) => {
      this.inventoryService.selectedInventoryRecord = invRec;
      this.inventoryService.selectedInventoryRecord.inventoryPlanning = new InvPlanning(result);
      this.inventoryService.selectedInventoryRecord.itemLocations.forEach( location => location.inventoryPlanning = new InvPlanning(result));
      this.inventoryService.setSelectedInventoryRecord(this.inventoryService.selectedInventoryRecord);
      this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
      this.notificationService.successMsg('The Inventory Record and Planning Information has been saved');
    });
  }
}
