import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {CustodianService} from '../../services/custodian.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {CustodianApiService} from '../../services/custodian-api.service';
import {Custodian} from '../../models/custodian.model';

@Component({
  selector: 'lc-subcustodian-details',
  templateUrl: './subcustodian-details.component.html'
})
export class SubcustodianDetailsComponent implements OnInit, OnDestroy {

  @Input() public isEditingSubcustodian: boolean;
  @Output() public editAndDisplayTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @ViewChild('subcustodianEditDetailsForm') public subcustodianEditDetailsForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public subcustodianDetailsCollapsed: boolean;
  public subcustodianCopy: Custodian;
  public currentPage: number = 1;

  constructor(public custodianApiService: CustodianApiService,
              public custodianService: CustodianService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.setSubcustodianCopy();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setSubcustodianCopy(): void {
    this.subcustodianCopy = this.utilService.deepCopy(this.custodianService.currentSubcustodianRecord);
  }

  public onAdd() {
    if (this.subcustodianEditDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.subcustodianEditDetailsForm));
    } else {
      this.custodianApiService.createSubcustodian(this.custodianService.currentCustodianRecord.id, this.subcustodianCopy).pipe(
        takeUntil(this.destroy$)
      ).subscribe((subcustodian: Custodian) => {
        this.custodianService.currentSubcustodianRecord = subcustodian;
        this.setSubcustodianCopy();
        this.notificationService.successMsg('Subcustodian added successfully');
        this.custodianService.refreshSubcustodianList$.next(true);
        this.leaveEditSubcustodians();
      });
    }
  }

  public onSave() {
    if (this.subcustodianEditDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.subcustodianEditDetailsForm));
    } else {
      this.custodianApiService.saveSubcustodian(this.subcustodianCopy).pipe(
        takeUntil(this.destroy$)
      ).subscribe((subcustodian: Custodian) => {
        this.custodianService.currentSubcustodianRecord = subcustodian;
        this.setSubcustodianCopy();
        this.notificationService.successMsg('Subcustodian updated successfully');
        this.custodianService.refreshSubcustodianList$.next(true);
        this.leaveEditSubcustodians();
      });
    }
  }

  public onRemove(): void {
    this.custodianApiService.removeSubcustodian(this.subcustodianCopy.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe((_) => {
      this.custodianService.currentSubcustodianRecord = new Custodian();
      this.setSubcustodianCopy();
      this.notificationService.successMsg('Subcustodian removed successfully');
      this.custodianService.refreshSubcustodianList$.next(true);
      this.leaveEditSubcustodians();
    });
  }

  private leaveEditSubcustodians(): void {
    this.editAndDisplayTriggered.emit(false);
  }

  public isPaginationVisible(): boolean {
    return this.custodianService.selectedSubcustodians
      && this.custodianService.selectedSubcustodians.length > 1;
  }

  public onPageChanged(index: number): void {
    this.custodianService.currentSubcustodianChanged(index);
    this.custodianService.currentSubcustodianRecord = this.custodianService.selectedSubcustodians[index];
    this.custodianService.refreshAssignedEquipmentList$.next(true);
    this.setSubcustodianCopy();
  }
}


