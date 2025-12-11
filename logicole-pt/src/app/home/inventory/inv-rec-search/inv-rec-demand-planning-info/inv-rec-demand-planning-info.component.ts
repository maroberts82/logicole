import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {InventoryApiService} from '../../services/inventory-api.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {PlanningService} from '../../services/planning.service';

@Component({
  selector: 'lc-inv-rec-demand-planning-info',
  templateUrl: './inv-rec-demand-planning-info.component.html',
  styles: []
})
export class InvRecDemandPlanningInfoComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public inventoryRecordCopy: InvRecord;
  public loadingInventoryRecordDetails: boolean = false;
  public computingLevels: boolean = false;

  public confirmingDelete: boolean = false;
  public isInvRecDemandPlanningInfoFormEnabled: boolean = true;
  public savingInventoryRecordDemandPlanningInfo: boolean = false;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('invRecDemandPlanningInfoForm') public invRecDemandPlanningInfoForm: NgForm;

  public acceptedLevelTypes: string[] = [
    'System Managed',
    'Manual'
  ];
  public loadingLevelTypes: boolean = false;

  constructor(private logger: LoggerService,
              public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              public planningService: PlanningService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.inventoryService.invRecDemandPlanningInformationSectionEditable = false;
    this.calculateLevelQuantity();
    this.calculateReorderQuantity();
    this.computeDailyDemandRate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public calculateLevelQuantity(): void {
    const calculateForLog = true;
    // this.planningApiService.calculateLevelQuantity(this.inventoryService.selectedInventoryRecord.id, calculateForLog).pipe(
    //   takeUntil(this.destroy$)
    // ).subscribe((result: number) => {
    //   this.inventoryService.selectedInventoryRecordLevelQuantity = result;
    //   this.logger.debug(`calculateLevelQuantity() result = ${JSON.stringify(result)}`);
    // });
  }

  public calculateReorderQuantity(): void {
    // const calculateForLog = true;
    // this.planningApiService.calculateReorderQuantity(this.inventoryService.selectedInventoryRecord.id, calculateForLog).pipe(
    //   takeUntil(this.destroy$)
    // ).subscribe((result: number) => {
    //   this.inventoryService.selectedInventoryRecordReorderQuantity = result;
    //   this.logger.debug(`calculateReorderQuantity() result = ${JSON.stringify(result)}`);
    // });
  }

  public computeRecommendedLevelValues(): void {
    // this.computingLevels = true;
    // this.inventoryApiService.updateRecommendedLevel(this.inventoryService.selectedInventoryRecord.id).pipe(
    //   tap(() => {
    //     this.computingLevels = false;
    //   }),
    //   takeUntil(this.destroy$)
    // ).subscribe((result: InvRecord) => {
    //   this.notificationService.successMsg('The Recommended Level Values have been computed');
    //   this.refreshSelectedInventoryRecord();
    // });
  }

  public computeDailyDemandRate(): void {
    // this.inventoryApiService.computeDailyDemandRate(this.inventoryService.selectedInventoryRecord.id).pipe(
    //   takeUntil(this.destroy$)
    // ).subscribe((result: number) => {
    //   this.inventoryService.selectedInventoryRecordDailyDemandRate = result;
    //   this.logger.debug(`computeDailyDemandRate() result = ${JSON.stringify(result)}`);
    // });
  }

  // public refreshSelectedInventoryRecord() {
  //   this.loadingInventoryRecordDetails = true;
  //   this.inventoryApiService.getInventoryRecordsByOrgId(this.inventoryService.getCurrentSearchOrgId()).pipe(
  //     tap(() => {
  //       this.loadingInventoryRecordDetails = false;
  //     }),
  //     takeUntil(this.destroy$)
  //   ).subscribe((result: InvRecord[]) => {
  //     this.logger.debug(`refreshSelectedInventoryRecord() - result = ${result}`);
  //     this.inventoryService.processInventorySearchResults(result);
  //     this.calculateLevelQuantity();
  //     this.calculateReorderQuantity();
  //     this.computeDailyDemandRate();
  //     this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
  //   });
  // }

  public goToInformationEditMode() {
    // make a new instance of the selectedInventoryRecord so if we cancel it can be restored
    this.inventoryRecordCopy = new InvRecord(this.inventoryService.getSelectedInventoryRecord());
    this.inventoryService.invRecDemandPlanningInformationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.isFormValid(this.invRecDemandPlanningInfoForm)) {
      this.save();
      this.inventoryService.invRecDemandPlanningInformationSectionEditable = false;
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    this.inventoryService.invRecDemandPlanningInformationSectionEditable = false;
  }

  public save() {
    /*this.savingInventoryRecordDemandPlanningInfo = true;
    this.inventoryApiService.saveDemandPlanningInfo(this.inventoryRecordCopy).pipe(
      tap(() => {
        this.savingInventoryRecordDemandPlanningInfo = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvRecord) => {
      this.logger.debug(`result = ${JSON.stringify(result)}`);
      this.inventoryService.selectedInventoryRecord = result;
      this.inventoryService.setSelectedInventoryRecord(this.inventoryService.selectedInventoryRecord);
      this.notificationService.successMsg('The Inventory Record Demand Planning Information has been saved');
      this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
    });*/
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }
}
