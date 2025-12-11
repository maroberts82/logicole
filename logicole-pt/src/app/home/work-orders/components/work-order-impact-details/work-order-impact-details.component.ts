import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '../../../../services/core';
import {Subject} from 'rxjs';
import {Impact} from '../../models/impact.model';
import {UtilService} from '../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {ImpactArea} from '../../models/impact-area.model';
import {ImpactOccupant} from '../../models/impact-occupant.model';
import {WorkOrder} from '../../models/work-order.model';
import {ImpactTypeRef} from '../../models/impact-type-ref.model';
import {ImpactReasonRef} from '../../models/impact-reason-ref.model';

@Component({
  selector: 'lc-work-order-impact-details',
  templateUrl: './work-order-impact-details.component.html'
})
export class WorkOrderImpactDetailsComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild('impactEditDetailsForm') public impactEditDetailsForm: NgForm;
  public isEditMode: boolean;
  public dateCompareErrorMessage: string = 'End Date/Time must be after Start Date/Time';

  constructor(public workOrdersService: WorkOrdersService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.prepare();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.prepare();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private prepare(): void {
    this.isEditMode = this.utilService.isNullOrEmpty(this.workOrdersService.currentImpact) ? false : !this.workOrdersService.currentImpact.id;
    this.workOrdersService.currentImpact = new Impact(this.workOrdersService.currentImpact);
  }

  public onEdit() {
    this.isEditMode = true;
  }

  public onAdd() {
    if (this.isImpactFormValid() && this.isValidateImpactOccupants() && this.isValidateImpactZones()) {
      this.removeEmptyImpactAreas();
      this.workOrdersService.addImpact(this.workOrder.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder.impacts = workOrder.impacts;
        this.notificationService.successMsg('Impact added successfully');
        this.workOrdersService.updateImpacts$.next(true);
        this.leaveEditImpacts();
      });
    }
  }

  public onSave() {
    if (this.isImpactFormValid() && this.isValidateImpactOccupants() && this.isValidateImpactZones()) {
      this.removeEmptyImpactAreas();
      this.updateImpactAreasList();
      this.updateImpactOccupantsList();
      this.workOrdersService.saveImpact(this.workOrder.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder.impacts = workOrder.impacts;
        this.notificationService.successMsg('Impact updated successfully');
        this.workOrdersService.updateImpacts$.next(true);
        this.leaveEditImpacts();
      });
    }
  }

  public onRemove(): void {
    this.workOrdersService.removeImpact(this.workOrder.id, this.workOrdersService.currentImpact).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder.impacts = workOrder.impacts;
      this.notificationService.successMsg('Impact removed successfully');
      this.workOrdersService.updateImpacts$.next(true);
      this.leaveEditImpacts();
    });
  }

  public onCancel() {
    this.leaveEditImpacts();
  }

  public isImpactFormValid(): boolean {
    let isValid: boolean = false;
    if (this.impactEditDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.impactEditDetailsForm));
    } else if (this.workOrdersService.currentImpact.durationMilliseconds < 0) {
      this.notificationService.warningMsg(this.dateCompareErrorMessage);
    } else {
      isValid = true;
    }
    return isValid;
  }

  private isValidateImpactOccupants(): boolean {
    const impactOccupants: ImpactOccupant[] = this.workOrdersService.currentImpact.impactOccupants;
    let isValid: boolean = true;
    impactOccupants.forEach(occupant => {
      if (!this.utilService.isNullOrEmpty(occupant.occupantRef.departmentId)
        && this.utilService.isNullOrEmpty(occupant.occupantRef.customerId)) {
          this.notificationService.warningMsg('Impact Occupants Service ID - Name is required with Department ID - Name');
          isValid = false;
      }
    });
    return isValid;
  }

  private isValidateImpactZones(): boolean {
    const impactAreas: ImpactArea[] = this.workOrdersService.currentImpact.impactAreas;
    let isValid: boolean = true;
    impactAreas.forEach(area => {
      if ((this.utilService.isNullOrEmpty(area.zoneRef.id)) &&
        ((!this.utilService.isNullOrEmpty(area.date)) ||
          (!this.utilService.isNullOrEmpty(area.pointOfContact)))){
        this.notificationService.errorMsg('Impact Area - Zone is required');
        isValid = false;
      }
    });
    return isValid;
  }

  private leaveEditImpacts(): void {
    this.workOrdersService.displayImpactDetails = false;
    this.workOrdersService.editingImpacts = false;
    this.isEditMode = false;
  }

  private removeEmptyImpactAreas(): void {
    const impactAreas: ImpactArea[] = this.workOrdersService.currentImpact.impactAreas
      .filter(impactArea => impactArea.date ||
        !this.utilService.isNullOrEmpty(impactArea.pointOfContact) ||
        (impactArea.zoneRef && !this.utilService.isNullOrEmpty(impactArea.zoneRef.name)));
    this.workOrdersService.currentImpact.impactAreas = impactAreas;
  }

  private updateImpactAreasList(): void {
    if (this.workOrdersService.currentImpact.impactAreas !== null) {
      const impactAreas: ImpactArea[] = this.workOrdersService.currentImpact.impactAreas.filter(impactArea => !impactArea.isMarkedForDelete);
      this.workOrdersService.currentImpact.impactAreas = [];
      this.workOrdersService.currentImpact.impactAreas = impactAreas;
    }
  }

  private updateImpactOccupantsList(): void {
    if (this.workOrdersService.currentImpact.impactOccupants !== null) {
      const impactOccupants: ImpactOccupant[] = this.workOrdersService.currentImpact.impactOccupants.filter(impactOccupant => !impactOccupant.isMarkedForDelete);
      this.workOrdersService.currentImpact.impactOccupants = [];
      this.workOrdersService.currentImpact.impactOccupants = impactOccupants;
    }
  }

  public updateDuration(impact: Impact): void {
    impact.durationMilliseconds = this.utilService.calculateDatetimeDuration(impact.startDate, impact.endDate);
    impact.durationDisplay = this.utilService.formatDatetimeDuration(this.utilService.calculateDatetimeDuration(impact.startDate, impact.endDate));
  }
}


