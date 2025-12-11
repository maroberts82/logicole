import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssetService} from '../../services/asset.service';
import {UtilService} from '../../../../../services/util.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {Asset} from '../../models/asset.model';
import {AssetConditionAssessment} from '../../models/asset-condition-assessment.model';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ConditionEntry} from '../../models/conditionEntry.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {AssetApiService} from '../../services/asset-api.service';
import {BusinessContact} from '../../../../utilities/business-contacts/models/business-contact.model';

@Component({
  selector: 'lc-condition',
  templateUrl: './condition.component.html',

})
export class ConditionComponent implements OnInit, OnDestroy {
  private static readonly MILLIS_TO_YEARS: number = 1000 * 60 * 60 * 24 * 365;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public conditionInformationCollapsed: boolean = false;
  public conditionAssessmentCollapsed: boolean = false;
  public isEditingConditionInformation: boolean = false;
  public isEditingConditionAssessment: boolean = false;
  public loadingAssessmentOrganizations: boolean = false;
  public loadingPocOptions: boolean = false;

  public asset: Asset;
  public assetEdit: Asset;
  public assessmentOrganizationOptions: Array<string> = [];
  public businessContacts: Array<BusinessContact> = [];
  public businessContactsList: Array<BusinessContact> = [];
  public pocOptions: Array<string> = [];
  public currentAssessment: AssetConditionAssessment = new AssetConditionAssessment();
  public currentAssessmentEdit: AssetConditionAssessment = new AssetConditionAssessment();
  public ageInYears: number = null;
  public lifeRemainingInYears: number = null;

  public assetCreateRequirementButtonElement: string = ElementConstants.ASSET_CREATE_REQUIREMENT_BUTTON;
  public assetCreateWorkOrderButtonElement: string = ElementConstants.ASSET_CREATE_WORK_ORDER_BUTTON;
  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild('conditionHistoryWrapper', {static: true})
  public conditionHistoryWrapperComponent: LcDataWrapperComponent;

  public conditionHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'conditionHistoryWrapper',
    title: 'Condition History',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 5},
    dataFields: [
      {name: 'isAssessmentRequired', label: 'Condition Required', sortable: true, filterable: true, exportable: true},
      {name: 'condition', label: 'Condition Code', sortable: true, filterable: true, exportable: true},
      {name: 'conditionDeterminationDate', label: 'Condition Date', sortable: true, filterable: true, exportable: true},
      {name: 'createdBy.fullName', label: 'Create By', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Create Date', sortable: true, filterable: true, exportable: true},
      {name: 'installDate', label: 'Install/Major Upgrade Date', sortable: true, filterable: true, exportable: true},
      {name: 'lifeExpectancyInYears', label: 'Life Expectancy', sortable: true, filterable: true, exportable: true},
      {name: 'assessingOrganization', label: 'Assessment Organization', sortable: true, filterable: true, exportable: true},
      {name: 'relatedCause', label: 'Related Cause', sortable: true, filterable: true, exportable: true},
      {name: 'pointOfContact', label: 'POC', sortable: true, filterable: true, exportable: true},
      {name: 'lifeUsed', label: 'Life Used', sortable: true, filterable: true, exportable: true},
      {name: 'conditionObservations', label: 'Condition Observations', sortable: true, filterable: true, exportable: true},
      {name: 'conditionRecommendations', label: 'Condition Recommendations', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'isAssessmentRequired', label: 'Condition Required'},
        {name: 'condition', label: 'Condition Code'},
        {name: 'conditionDeterminationDate', label: 'Condition Date'},
        {name: 'createdBy.fullName', label: 'Create By'},
        {name: 'createdDate', label: 'Create Date'},
        {name: 'installDate', label: 'Install/Major Upgrade Date'},
        {name: 'lifeExpectancyInYears', label: 'Life Expectancy'},
        {name: 'assessingOrganization', label: 'Assessment Organization'},
        {name: 'relatedCause', label: 'Related Cause'},
        {name: 'pointOfContact', label: 'POC'},
        {name: 'lifeUsed', label: 'Life Used'},
        {name: 'conditionObservations', label: 'Condition Observations'},
        {name: 'conditionRecommendations', label: 'Condition Recommendations'}
      ],
      sortDirection: '-',
      defaultSortField: 'createdDate'
    },
    isInnerObject: true
  };

  public rowData: Array<AssetConditionAssessment> = [];

  @ViewChild('editConditionInformationForm') public editConditionInformationForm: NgForm;
  @ViewChild('editConditionAssessmentForm') public editConditionAssessmentForm: NgForm;

  @Output() public createRequirementClicked: EventEmitter<void> = new EventEmitter<void>();

  constructor(public assetApiService: AssetApiService,
              public assetService: AssetService,
              public utilService: UtilService,
              public loginService: LoginService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.loadAssessmentOrganizations();
    this.assetService.loadConditionCodes();
    this.assetService.loadRelatedCauses();
    this.getCalculatedValues();
    this.getCurrentAssessment();
    this.utilService.subscribeToRefresh(this.destroy$, this.assetService.refreshConditionHistory$, this.refreshConditionHistory.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public assessmentOrganizationChange(name: string) {
    this.currentAssessmentEdit.pointOfContact = '';
    this.pocOptions = [];
    this.loadPocs(name);
  }

  public createRequirement() {
    if (this.permissionService.checkElements(this.assetCreateRequirementButtonElement)){
      this.createRequirementClicked.emit();
    }
  }

  public createWorkOrder() {
    if (this.permissionService.checkElements(this.assetCreateWorkOrderButtonElement)){
      this.assetService.createDeficiencyWorkOrder(this.assetService.selectedAsset.id)
        .subscribe(workOrder => {
          this.notificationService.successMsg('Work Order ' + workOrder.workOrderNumber + ' created successfully');
          this.refreshConditionHistory();
        });
    }
  }

  public refreshConditionHistory(): void {
    this.assetService.getAssetRecordById(this.assetService.selectedAsset.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.assetService.selectedAsset = asset;
        this.getCurrentAssessment();
        this.conditionHistoryWrapperComponent.populateDataList(this.assetService.selectedAsset.conditionInformation.assessments);
      });
  }

  public getCalculatedValues() {
    this.assetService.getAssetAge(this.assetService.selectedAsset.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(age => {
        this.ageInYears = age;
      });
    this.assetService.getAssetLifeRemaining(this.assetService.selectedAsset.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(lifeRemaining => {
        this.lifeRemainingInYears = lifeRemaining;
      });
  }

  public editConditionInformation() {
    this.assetEdit = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.isEditingConditionInformation = true;
    this.assetService.editingAnyComponent = true;
  }

  public cancelEditConditionInformation() {
    this.isEditingConditionInformation = false;
    this.assetService.editingAnyComponent = false;
  }

  public saveConditionInformation(): void {
    this.assetService.saveAssetConditionInformation(this.assetEdit.id, this.assetEdit.conditionInformation)
      .pipe(takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.assetService.selectedAsset = asset;
        this.notificationService.successMsg('Condition information saved');
        this.getCalculatedValues();
        this.conditionHistoryWrapperComponent.populateDataList(this.assetService.selectedAsset.conditionInformation.assessments);
        this.getCurrentAssessment();
        this.isEditingConditionInformation = false;
        this.assetService.editingAnyComponent = false;
      });
  }

  public saveConditionAssessment(): void {
    if (this.editConditionAssessmentForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editConditionAssessmentForm));
    } else {
      this.currentAssessmentEdit.createdDate = new Date();
      this.currentAssessmentEdit.createdBy = this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;
      this.assetEdit.conditionInformation.assessments = this.assetEdit.conditionInformation.assessments || [];
      this.assetEdit.conditionInformation.assessments.unshift(this.currentAssessmentEdit);
      this.assetService.saveAssetConditionAssessments(this.assetEdit.id, this.assetEdit.conditionInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
          this.assetService.selectedAsset = asset;
          this.getCurrentAssessment();
          this.conditionHistoryWrapperComponent.populateDataList(this.assetService.selectedAsset.conditionInformation.assessments);
          this.notificationService.successMsg('Condition assessment saved');
          this.isEditingConditionAssessment = false;
          this.assetService.editingAnyComponent = false;
        });
    }
  }

  public editConditionAssessment() {
    this.assetEdit = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.currentAssessmentEdit = this.utilService.deepCopy(this.currentAssessment);

    if (this.currentAssessment.assessingOrganization) {
      this.loadPocs(this.currentAssessment.assessingOrganization);
    }

    this.isEditingConditionAssessment = true;
    this.assetService.editingAnyComponent = true;
  }

  public cancelEditConditionAssessment() {
    this.assetService.selectedAsset = this.assetEdit;
    this.isEditingConditionAssessment = false;
    this.assetService.editingAnyComponent = false;
  }

  private getCurrentAssessment(): void {
    this.currentAssessment = new AssetConditionAssessment();
    if (!this.utilService.isArrayNullOrEmpty(this.assetService.selectedAsset.conditionInformation.assessments)) {
      for (const assessment of this.assetService.selectedAsset.conditionInformation.assessments) {
        assessment.createdDateFormatted = this.utilService.formatDateToCompare(assessment.createdDate);
      }
      const assessments = this.utilService.sortByName(
        this.assetService.selectedAsset.conditionInformation.assessments,
        'createdDateFormatted');
      this.currentAssessment = assessments[assessments.length - 1];
    }
  }

  public getSelectedAssessment(assessment: AssetConditionAssessment): void {
    this.currentAssessment = assessment;
  }

  public conditionHistoryDataDisplayUpdated(data: any): void {
    this.rowData = data.length ? data : [];
  }

  public getConditionString(conditionCode: string): string {
    let conditionString: string = '';
    if (this.assetService.conditionCode) {
      const condition: ConditionEntry = this.assetService.conditionCode.find(x => x.name === conditionCode);
      if (condition) {
        conditionString = condition.visibleName;
      }
    }
    return conditionString;
  }

  public loadAssessmentOrganizations(): void {
    this.loadingAssessmentOrganizations = true;
    this.assetApiService.getBusinessContacts(true).pipe(
      tap(() => this.loadingAssessmentOrganizations = false),
      takeUntil(this.destroy$)
    ).subscribe(businessContacts => {
      this.businessContactsList = this.utilService.sortByName(businessContacts, 'name');

      this.businessContactsList.forEach(businessContact => {
        this.assessmentOrganizationOptions.push(businessContact.name);
      });
    });
  }

  private loadPocs(name: string) {
    if (name) {
      this.pocOptions = new Array<string>();
      this.businessContactsList.forEach(businessContact => {
        if (businessContact.name.toLowerCase() === name.toLowerCase()) {
          businessContact.contacts.forEach(contact => {
            this.pocOptions.push(contact.firstName + ' ' + contact.lastName);
          });
        }
      });
    }
  }
}
