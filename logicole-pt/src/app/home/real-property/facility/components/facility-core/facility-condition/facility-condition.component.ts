import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

import {FacilityService} from '../../../../services/facility.service';
import {NotificationService} from '../../../../../../services/core';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {UtilService} from '../../../../../../services/util.service';

import {ConditionCodeRef} from '../../../../models/condition-code-ref.model';
import {FacilityCondition} from '../../../../models/facility-condition.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';


@Component({
  selector: 'lc-facility-condition',
  templateUrl: './facility-condition.component.html',
  styles: []
})
export class FacilityConditionComponent implements OnInit, OnDestroy {

  @Input() public newFacility: boolean = false;

  public collapsed: boolean = false;
  public editingCondition: boolean = false;

  public facilityConditionEdit: FacilityCondition;
  public loadingConditionCodeRefs: boolean = false;
  public conditionCodeRefs: ConditionCodeRef[] = [];

  public minConditionValue: number = 0;
  public maxConditionValue: number = 100;
  public canEdit: boolean = false;

  @ViewChild('editFacilityConditionForm') public editFacilityConditionForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public facilityService: FacilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_CONDITION_EDIT);
    this.loadConditionCodes();
    if (this.newFacility) {
      this.facilityConditionEdit = new FacilityCondition();
      this.collapsed = true;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadConditionCodes(): void {
    this.loadingConditionCodeRefs = true;
    this.realPropertyLookupService.getConditionCodeRefs().subscribe(refs => {
      this.conditionCodeRefs = this.utilService.sortByName(refs, 'code')
        .map(codeRef => this.mapConditionCodeDisplayText(codeRef));
      this.loadingConditionCodeRefs = false;
    });
  }

  public editFacilityConditionInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityConditionEdit = new FacilityCondition(this.facilityService.currentFacilityCondition);
    this.facilityConditionEdit.conditionCodeRef = this.mapConditionCodeDisplayText(this.facilityService.currentFacilityCondition.conditionCodeRef);
    this.setEditing(true);
  }

  public conditionCodeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.facilityConditionEdit.conditionCodeRef)) {
      this.facilityConditionEdit.conditionCodeRef = new ConditionCodeRef();
    }
  }

  public cancelEditFacilityCondition(): void {
    this.setEditing(false);
  }

  public saveFacilityCondition(): void {
    if (this.isValid()) {
      this.facilityConditionEdit.facilityId = this.facilityService.selectedFacility.id;

      this.facilityService.updateFacilityCondition(this.facilityConditionEdit)
              .pipe(takeUntil(this.destroy$))
              .subscribe(facilityCondition => {
                this.facilityService.currentFacilityCondition = new FacilityCondition(facilityCondition);
                this.notificationService.successMsg('Condition has been updated');
                this.setEditing(false);
              });
    }
  }

  public isValid(): boolean {
    if (this.editFacilityConditionForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editFacilityConditionForm));
      return false;
    }
    if (this.utilService.isNullOrEmpty(this.facilityConditionEdit.bciIndexValue)) {
      this.notificationService.errorMsg('Building Condition Index (BCI) must be between ' +
        this.minConditionValue + ' and ' + this.maxConditionValue + '.');
      this.facilityConditionEdit.bciIndexValue = 0;
      return false;
    }
    if (this.utilService.isNullOrEmpty(this.facilityConditionEdit.bfiIndexValue)) {
      this.notificationService.errorMsg('Building Functionality Index (BFI) must be between ' +
        this.minConditionValue + ' and ' + this.maxConditionValue + '.');
      this.facilityConditionEdit.bfiIndexValue = 0;
      return false;
    }
    if (this.utilService.isNullOrEmpty(this.facilityConditionEdit.bpiIndexValue)) {
      this.notificationService.errorMsg('Building Performance Index (BPI) must be between ' +
        this.minConditionValue + ' and ' + this.maxConditionValue + '.');
      this.facilityConditionEdit.bpiIndexValue = 0;
      return false;
    }
    if (this.utilService.isNullOrEmpty(this.facilityConditionEdit.fciIndexValue)) {
      this.notificationService.errorMsg('Facility Condition Index (FCI) must be between ' +
        this.minConditionValue + ' and ' + this.maxConditionValue + '.');
      this.facilityConditionEdit.fciIndexValue = 0;
      return false;
    }
    return true;
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  private setEditing(isEditing: boolean): void {
    this.editingCondition = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }

  private mapConditionCodeDisplayText(codeRef: ConditionCodeRef) {
    return {
      ...codeRef,
      displayText: codeRef && codeRef.id ? `${codeRef.code} - ${codeRef.name}` : null
    };
  }
}
