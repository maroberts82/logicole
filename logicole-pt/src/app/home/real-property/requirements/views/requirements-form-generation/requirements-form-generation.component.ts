import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Transition} from '@uirouter/core';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementSummary} from '../../models/requirement-summary.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-requirements-form-generation',
  templateUrl: './requirements-form-generation.component.html'
})
export class RequirementsFormGenerationComponent implements OnInit, OnDestroy {
  public requirementSummaries: RequirementSummary[];
  public displayRequirementSummaries: RequirementSummary[];
  public allRequirementSummaries: RequirementSummary[];

  public requirementIds: string[] = [];

  public readonly DA_FORM_4283 = 'da-form-4283';
  public readonly DD_FORM_1391 = 'dd-form-1391';

  public selectedForm: string;

  public isLoading: boolean = false;
  public showReport: boolean;

  public formOptions = [
    {text: 'DA Form 4283', value: this.DA_FORM_4283},
    {text: 'DD Form 1391', value: this.DD_FORM_1391}
  ];

  @ViewChild('requirementFormGenerationForm') private requirementFormGenerationForm: NgForm;

  @ViewChild('requirementSummariesDataWrapper', {static: true}) public requirementSummariesDataWrapper: LcDataWrapperComponent;
  public requirementSummariesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'requirementSummariesDataWrapper',
    title: 'Form Generation',
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'interimFacilityNumber', label: 'Interim Facility Number', sortable: false, filterable: false, exportable: true},
      {name: 'facilityRpuid', label: 'RPUID', sortable: true, filterable: true, exportable: true},
      {name: 'requester', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'requestDateFormatted', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'requirementType', label: 'Requirement Type', sortable: true, filterable: true, exportable: true},
      {name: 'requirementPriority', label: 'Requirement Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Title', sortable: true, filterable: true, exportable: true},
      {name: 'packageNumber', label: 'Associated Package Number', sortable: true, filterable: true, exportable: true},
      {name: 'localProjectNumber', label: 'Local Project Number', sortable: true, filterable: true, exportable: true},
      {name: 'programFiscalYear', label: 'Work Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'workflowCurrentStepName', label: 'Current Status', sortable: true, filterable: true, exportable: true},
      {name: 'workflowPreviousActionName', label: 'Last Action', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: false,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  public requirementSummariesPagingSelections: Array<number> = [20, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsService: RequirementsService,
              private transition: Transition,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().requirementSummaries) {
      this.requirementSummaries = this.transition.params().requirementSummaries;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public generateForms() {
    if (this.requirementFormGenerationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.requirementFormGenerationForm));
    } else {
      this.requirementIds = this.allRequirementSummaries.map(requirementSummary => requirementSummary.id);
      this.showReport = true;
    }
  }

  public onCancel() {
    this.navigationService.back();
  }

  public trackById(index: number, requirementSummary: RequirementSummary): string {
    return requirementSummary.id;
  }
}
