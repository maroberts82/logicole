import {Component, OnDestroy, OnInit} from '@angular/core';
import {SectionService} from '../../../../services/section.service';
import {UtilService} from '../../../../../../services/util.service';
import {SectionCondition} from '../../../models/section-condition.model';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {DatePipe} from '@angular/common';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {SectionConditionDistress} from '../../../models/section-condition-distress.model';

@Component({
  selector: 'lc-section-current',
  templateUrl: './section-current.component.html',
  styles: []
})
export class SectionCurrentComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public sectionCurrentConditionEdit: Array<SectionCondition> = [];
  public sectionInspectionTypes: Array<string> = [];
  public loadingSectionInspectionTypes: boolean = false;
  public yesOrNo: Array<string> = ['N', 'Y'];
  public updatingSectionConditions: boolean = false;

  public updateElement: string = ElementConstants.REAL_PROPERTY_SECTION_CONDITIONS_UPDATE;

  public maxDate: Date = new Date();
  public minConditionIndexValue: number = 0;
  public maxConditionIndexValue: number = 100;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
              private notificationService: NotificationService,
              public utilService: UtilService,
              public sectionsLookupService: SectionsLookupService,
              public sectionService: SectionService) {
  }

  public ngOnInit() {
    this.getAllSectionInspectionTypes();
  }

  public getAllSectionInspectionTypes() {
    if (this.sectionInspectionTypes.length === 0) {
      this.loadingSectionInspectionTypes = true;
      this.sectionsLookupService.getAllSectionInspectionTypes().pipe(takeUntil(this.destroy$)).subscribe(sectionInspectionTypes => {
        this.sectionInspectionTypes = sectionInspectionTypes;
        this.loadingSectionInspectionTypes = false;
      });
    }
  }

  public addSectionDistressDetail(i: number): void {
    this.collapsed = false;

    if (!this.sectionCurrentConditionEdit[i].distressDetails) {
      this.sectionCurrentConditionEdit[i].distressDetails = [];
    }
    const distressDetail = new SectionConditionDistress();
    distressDetail.isNewRecord = true;
    this.sectionCurrentConditionEdit[i].distressDetails.push(distressDetail);
  }

  public addSectionCurrentCondition(): void {
    this.collapsed = false;

    if (!this.sectionCurrentConditionEdit) {
      this.sectionCurrentConditionEdit = [];
    }
    const sectionCurrentCondition = new SectionCondition();
    sectionCurrentCondition.isNewRecord = true;
    this.sectionCurrentConditionEdit.push(sectionCurrentCondition);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelCurrentConditionEdit(): void {
    this.sectionService.editingConditionCurrent = false;
    this.sectionService.editingAnyComponent = false;
    this.sectionCurrentConditionEdit = [];
  }

  private deleteAnyDistressDetailForDelete() {
    for (let i = this.sectionCurrentConditionEdit.length - 1; i >= 0; i--) {
      for (let j = this.sectionCurrentConditionEdit[i].distressDetails.length - 1; j >= 0; j--) {
        if (this.sectionCurrentConditionEdit[i].distressDetails[j].isMarkedForDelete) {
          this.deleteDistressDetail(i, j);
        }
      }
    }
  }

  private deleteDistressDetail(i: number, j: number) {
    if (!this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].distressDetails[j])) {
      this.sectionCurrentConditionEdit[i].distressDetails.splice(j, 1);
    }
  }

  private deleteAnyCurrentConditionMarkedForDelete() {
    for (let i = this.sectionCurrentConditionEdit.length - 1; i >= 0; i--) {
      if (this.sectionCurrentConditionEdit[i].isMarkedForDelete) {
        this.deleteSectionCurrentCondition(i);
      }
    }
  }

  private deleteSectionCurrentCondition(index: number) {
    if (!this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[index])) {
      this.sectionCurrentConditionEdit.splice(index, 1);
    }
  }

  public editCurrentConditions(): void {
    this.collapsed = false;
    this.sectionCurrentConditionEdit = [];
    this.updatingSectionConditions = false;
    if (this.sectionService.selectedSection.currentSectionConditionList.length === 0) {
      this.addSectionCurrentCondition();
    } else {
      for (let i = 0; i < this.sectionService.selectedSection.currentSectionConditionList.length; i++) {
        this.sectionCurrentConditionEdit.push(new SectionCondition(this.sectionService.selectedSection.currentSectionConditionList[i]));
      }
    }
    this.sectionService.editingConditionCurrent = true;
    this.sectionService.editingAnyComponent = true;
  }

  private isDateValid(dateValue?): boolean {
    const date = dateValue;
    return date && date.toString() !== 'Invalid Date';
  }

  public isValid(): boolean {
    let valid: boolean = true;

    for (let i = 0; i < this.sectionCurrentConditionEdit.length; i++) {
      if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].dataSource)) {
        valid = false;
        this.notificationService.errorMsg('Source is required');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].conditionType)) {
        valid = false;
        this.notificationService.errorMsg('Condition Rating is required');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].currentConditionIndex)) {
        valid = false;
        this.notificationService.errorMsg('Current Component Section Condition Index (CSCI) is required');
        break;
      } else if (this.sectionCurrentConditionEdit[i].currentConditionIndex < this.minConditionIndexValue ||
        this.sectionCurrentConditionEdit[i].currentConditionIndex > this.maxConditionIndexValue) {
        valid = false;
        this.notificationService.errorMsg('Current Component Section Condition Index (CSCI) must be between ' + this.minConditionIndexValue + ' and ' + this.maxConditionIndexValue);
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].inspectorName)) {
        valid = false;
        this.notificationService.errorMsg('Inspector Name is required');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].inspectionType)) {
        valid = false;
        this.notificationService.errorMsg('Inspection Type is required');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].inspectionSampledInd)) {
        valid = false;
        this.notificationService.errorMsg('Used Sampling is required');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].inspectionEvent)) {
        valid = false;
        this.notificationService.errorMsg('Inspection Source is required');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].inspectionDate)) {
        valid = false;
        this.notificationService.errorMsg('Last Inspection Date is required');
        break;
      } else if (this.sectionCurrentConditionEdit[i].inspectionDate.toString() === 'Invalid Date') {
        valid = false;
        this.notificationService.errorMsg('Last Inspection Date is invalid');
        break;
      } else if (this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].initialConditionIndex)) {
        valid = false;
        this.notificationService.errorMsg('Last Component Section Condition Index (CSCI) is required');
        break;
      } else if (this.sectionCurrentConditionEdit[i].initialConditionIndex < this.minConditionIndexValue ||
        this.sectionCurrentConditionEdit[i].initialConditionIndex > this.maxConditionIndexValue) {
        valid = false;
        this.notificationService.errorMsg('Last Component Section Condition Index (CSCI) must be between ' + this.minConditionIndexValue + ' and ' + this.maxConditionIndexValue);
        break;
      }
    }

    return valid;
  }

  public removeDistressDetail(i: number, j: number) {
    if (!this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[i].distressDetails[j])) {
      if (this.sectionCurrentConditionEdit[i].distressDetails[j].isNewRecord) {
        this.deleteDistressDetail(i, j);
      } else {
        this.sectionCurrentConditionEdit[i].distressDetails[j].isMarkedForDelete = true;
      }
    }
  }

  public removeSectionCurrentCondition(index: number) {
    if (!this.utilService.isNullOrEmpty(this.sectionCurrentConditionEdit[index])) {
      if (this.sectionCurrentConditionEdit[index].isNewRecord) {
        this.deleteSectionCurrentCondition(index);
      } else {
        this.sectionCurrentConditionEdit[index].isMarkedForDelete = true;
      }
    }
  }

  public save() {
    if (this.isValid()) {
      this.deleteAnyDistressDetailForDelete();
      this.deleteAnyCurrentConditionMarkedForDelete();
      this.updateSectionConditions(this.sectionService.selectedSection.id, this.sectionCurrentConditionEdit);
    }
  }

  public setInspectionDate(index: number, newValue?): void {
    if (this.isDateValid(newValue)) {
      this.sectionCurrentConditionEdit[index].inspectionDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.sectionCurrentConditionEdit[index].inspectionDate = null;
    }
  }

  public setEmergencyServiceCallDate(i: number, j: number, newValue?): void {
    if (this.isDateValid(newValue)) {
      this.sectionCurrentConditionEdit[i].distressDetails[j].emergencyServiceCallDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.sectionCurrentConditionEdit[i].distressDetails[j].emergencyServiceCallDate = null;
    }
  }

  public setConditionTypeGivenCurrentConditionIndex(index: number, currentConditionIndex: number): void {
    const conditionType = this.sectionService.getCondition(currentConditionIndex);
    this.sectionCurrentConditionEdit[index].conditionType = conditionType.name;
    this.sectionCurrentConditionEdit[index].conditionTypeLabel = conditionType.displayText;
  }

  private updateSectionConditions(sectionId: string, sectionCurrentConditions: SectionCondition[]) {
    const sectionConditions: SectionCondition[] = [];
    for (let i = 0; i < sectionCurrentConditions.length; i++) {
      // if sectionCurrentConditions contains a new current condition and an existing current condition
      // OR there is only a new current condition
      if (sectionCurrentConditions.length === 2 ||
        (sectionCurrentConditions.length === 1 && sectionCurrentConditions[i].isNewRecord)) {
        sectionCurrentConditions[i].isCurrent = sectionCurrentConditions[i].isNewRecord;
      }

      for (let j = 0; j < sectionCurrentConditions[i].distressDetails.length; j++) {
        sectionCurrentConditions[i].distressDetails[j] = sectionCurrentConditions[i].distressDetails[j].getServerObject();
      }
      sectionConditions.push(sectionCurrentConditions[i].getServerObject());
    }
    for (let i = 0; i < this.sectionService.selectedSection.historicalSectionConditionList.length; i++) {
      for (let j = 0; j < this.sectionService.selectedSection.historicalSectionConditionList[i].distressDetails.length; j++) {
        this.sectionService.selectedSection.historicalSectionConditionList[i].distressDetails[j]
          = this.sectionService.selectedSection.historicalSectionConditionList[i].distressDetails[j].getServerObject();
      }
      sectionConditions.push(this.sectionService.selectedSection.historicalSectionConditionList[i].getServerObject());
    }

    this.updatingSectionConditions = true;
    this.sectionService.updateSectionConditions(sectionId, sectionConditions).pipe(takeUntil(this.destroy$)).subscribe(section => {
      this.updatingSectionConditions = false;
      this.sectionService.setSelectedSection(section);
      this.notificationService.successMsg('Section Conditions saved');
      this.sectionService.editingConditionCurrent = false;
      this.sectionService.editingAnyComponent = false;
      this.sectionService.refreshSectionManagementDataRequired$.next(true);
    });
  }
}
