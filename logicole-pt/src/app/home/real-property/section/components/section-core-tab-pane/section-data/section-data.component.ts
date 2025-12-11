import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SectionService} from '../../../../services/section.service';
import {NgForm} from '@angular/forms';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Section} from '../../../models/section.model';
import {SectionData} from '../../../models/section-data.model';

@Component({
  selector: 'lc-section-data',
  templateUrl: './section-data.component.html',
  styles: []
})
export class SectionDataComponent implements OnInit, OnDestroy {
  @ViewChild('editSectionDataForm') public editSectionDataForm: NgForm;
  @Input() public newSection: boolean = false;
  public collapsed: boolean = false;
  public sectionDataEdit: SectionData;

  public minConditionValue: number = 0;
  public maxConditionValue: number = 100;
  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 999999;
  public minValue: number = 0;
  public maxValue: number = 999999;
  public rating: string;
  public facilityYearBuilt: number;

  public updateElement: string = ElementConstants.REAL_PROPERTY_SECTION_DATA_UPDATE;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
              public sectionService: SectionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.sectionService.editingSectionData = false;
    this.sectionService.editingAnyComponent = false;

    if (this.newSection) { // if this component is being displayed on the New Section view
      this.sectionDataEdit = new SectionData();
      if (this.sectionService.addingNewSectionLikeSelectedSection) {
        // if this component is being displayed on the New Section view when doing a "clone"
        this.sectionDataEdit.quantity_1 = this.sectionService.selectedSection.quantity_1;
        this.sectionDataEdit.measurementUnit_1 = this.sectionService.selectedSection.measurementUnit_1;
        this.sectionDataEdit.sectionConditionIndex = this.sectionService.selectedSection.sectionConditionIndex;
      }
    }
    this.rating = this.sectionService.getCondition(this.sectionService.selectedSection.sectionConditionIndex).displayText;
    this.subscribeToRefreshMeasurementUnit();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefreshMeasurementUnit() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.sectionService.refreshMeasurementUnitRequired$,
      this.refreshMeasurementUnit.bind(this)
    );
  }

  public refreshMeasurementUnit() {
    if (!this.utilService.isNullOrEmpty(this.sectionDataEdit)) {
      this.sectionDataEdit.measurementUnit_1 = this.sectionService.getMeasurementUnitPerSelectedComponentSubtype();
    }
  }

  public getSectionDataEdit() {
    return this.sectionDataEdit;
  }

  public editSectionDataInfo(): void {
    this.collapsed = false;
    if (!this.utilService.isNullOrEmpty(this.sectionService.selectedSection.facilityRef.id)) {
      this.sectionService.determineFacilityYearBuilt(this.sectionService.selectedSection.facilityRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(facility => {
        const yearBuilt: Date = new Date(facility.yearBuilt);
        this.facilityYearBuilt = yearBuilt.getFullYear();
      });
    }

    this.sectionDataEdit = new SectionData(this.sectionService.selectedSection);
    this.sectionService.editingSectionData = true;
    this.sectionService.editingAnyComponent = true;
  }

  public cancelEditSectionDataInfo(): void {
    this.sectionService.editingSectionData = false;
    this.sectionService.editingAnyComponent = false;
  }

  public save(): void {
    this.saveSectionDataInfo();
  }

  public saveSectionDataInfo(): void {
    if (this.isValid()) {
      this.sectionService.updateSectionData(this.sectionDataEdit).pipe(takeUntil(this.destroy$)).subscribe(section => {
        this.setSectionData(section);
        this.notificationService.successMsg('Section Data has been updated');
        this.sectionService.editingSectionData = false;
        this.sectionService.editingAnyComponent = false;

        // refresh Section Summaries list
        this.sectionService.refreshSectionManagementDataRequired$.next(true);
      });
    }
  }

  private setSectionData(section: Section) {
    this.sectionService.setSelectedSection(section);
  }

  public isValid(): boolean {
    let isValid: boolean = true;
    if (!this.utilService.isNullOrEmpty(this.sectionDataEdit.installYear)
      && parseInt(this.sectionDataEdit.installYear, 10) < this.facilityYearBuilt) {
      this.notificationService.errorMsg('Install Year must be equal to or later than the year the Facility was built (' +
        this.facilityYearBuilt + ').');
      isValid = false;
    }
    if (!this.utilService.isNullOrEmpty(this.sectionDataEdit.installYear) && (!this.utilService.isNullOrEmpty(this.sectionDataEdit.renewalYear))) {
      if (parseInt(this.sectionDataEdit.renewalYear, 10) < parseInt(this.sectionDataEdit.installYear, 10)) {
        this.notificationService.errorMsg('Renewal year must be equal to or greater than Install year (' +
          this.sectionDataEdit.installYear + ').');
        isValid = false;
      }
    }
    if (this.utilService.isNullOrEmpty(this.sectionDataEdit.sectionConditionIndex)) {
      this.notificationService.errorMsg('Component Section Condition Index (CSCI) must be between ' +
        this.minConditionValue + ' and ' + this.maxConditionValue + '.');
      isValid = false;
      this.sectionDataEdit.sectionConditionIndex = 0;
    }
    if (isValid) {
      if (!this.editSectionDataForm.invalid) {
        // form is valid
      } else {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editSectionDataForm));
        isValid = false;
      }
    }
    return isValid;
  }

  public onChange(event: Event, name: string) {
    const value = parseInt(((event.target as HTMLInputElement).value), 0);
    if (isNaN(value)) {
      switch (name) {
        case 'remainingServiceLife':
          this.sectionDataEdit.remainingServiceLife = 0;
          break;
        case 'designLife':
          this.sectionDataEdit.designLife = 0;
          break;
        case 'designLifeRemaining':
          this.sectionDataEdit.designLifeRemaining = 0;
          break;
        case 'sectionConditionIndex':
          this.sectionDataEdit.sectionConditionIndex = 0;
          break;
        default:
          this.logger.error('section-data.onChange - invalid field name passed: ' + name);
          break;
      }
    }
  }
}
