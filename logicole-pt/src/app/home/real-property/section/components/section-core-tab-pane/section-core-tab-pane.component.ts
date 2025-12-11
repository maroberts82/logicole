import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SectionDataComponent} from './section-data/section-data.component';
import {SectionPaintInformationComponent} from './section-paint-information/section-paint-information.component';
import {SectionAuditComponent} from './section-audit/section-audit.component';
import {SectionCommentsComponent} from './section-comments/section-comments.component';
import {SectionSystemInformationComponent} from './section-system-information/section-system-information.component';
import {SectionAdditionalDetailsComponent} from './section-additional-details/section-additional-details.component';
import {LcCustomFieldValuesComponent} from '../../../../../common-components/lc-custom-field-values/lc-custom-field-values.component';
import {SectionService} from '../../../services/section.service';
import {SectionApiService} from '../../../services/section-api.service';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-section-core-tab-pane',
  templateUrl: './section-core-tab-pane.component.html',
  styles: []
})
export class SectionCoreTabPaneComponent implements OnInit, OnDestroy {

  @Input() public newSection: boolean = false;

  @ViewChild('sectionSystemInformation', {static: true}) public sectionSystemInformation: SectionSystemInformationComponent;
  @ViewChild('sectionData', {static: true}) public sectionData: SectionDataComponent;
  @ViewChild('sectionPaintInformation', {static: true}) public sectionPaintInformation: SectionPaintInformationComponent;
  @ViewChild('sectionAdditionalDetails', {static: true}) public sectionAdditionalDetails: SectionAdditionalDetailsComponent;
  @ViewChild('sectionCustomFieldValues') public sectionCustomFieldValues: LcCustomFieldValuesComponent;
  @ViewChild('sectionComments', {static: true}) public sectionComments: SectionCommentsComponent;
  @ViewChild('sectionAudit', {static: true}) public sectionAudit: SectionAuditComponent;

  public editSectionCustomFieldsElement: string = ElementConstants.REAL_PROPERTY_SECTION_CUSTOM_FIELDS_UPDATE;
  public customFieldValuesEdit: CustomFieldValue[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              public sectionService: SectionService,
              public sectionApiService: SectionApiService) {
  }

  public ngOnInit() {
    this.sectionService.editingCustomFields = false;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllCustomFieldValues(): void {
    this.sectionApiService.getAllCustomFieldValues(this.sectionService.selectedSection.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((getAllCustomFieldValuesResults: CustomFieldValue[]) => {
        this.customFieldValuesEdit = getAllCustomFieldValuesResults;
      });
  }

  public saveCustomFieldValues(customFieldValues: CustomFieldValue[]): void {
    this.sectionApiService.saveCustomFieldValues(this.sectionService.selectedSection.id, customFieldValues)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.sectionService.editingCustomFields = false;
      }) )
      .subscribe((customFieldValueResults: CustomFieldValue[]) => {
        this.sectionService.selectedSection.customFieldValues = customFieldValueResults;
        this.notificationService.successMsg('Custom Field Values saved');
      });
  }

  public refreshCoreTabPane() {
    this.sectionData.rating = this.sectionService.getCondition(this.sectionService.selectedSection.sectionConditionIndex).displayText;
  }
}
