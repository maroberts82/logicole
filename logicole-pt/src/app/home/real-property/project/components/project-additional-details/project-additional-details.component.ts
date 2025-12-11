import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ProjectService} from '../../../services/project.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {MessageBoxConfiguration} from '@lc-app-models';
import {CapitalImprovementReasonRef} from '../../models/capital-improvement-reason-ref.model';
import {ProjectLookupService} from '../../../services/project-lookup.service';
import {NgForm} from '@angular/forms';
import {ProjectTypeRef} from '../../models/project-type-ref.model';
import {ProjectCodeRef} from '../../models/project-code-ref.model';
import {ProjectLookupApiService} from '../../../services/project-lookup-api.service';
import {DatePipe} from '@angular/common';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {ProjectCapitalImprovement} from '../../models/project-capital-improvement.model';
import {TagRef} from '../../../../../models/tag-ref.model';
import {ProjectAudit} from '../../models/project-audit.model';
import {Project} from '../../models/project.model';
import {LcCustomFieldValuesComponent} from '../../../../../common-components/lc-custom-field-values/lc-custom-field-values.component';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {ProjectApiService} from '../../../services/project-api.service';
import {ProjectPriority} from '../../models/project-priority.model';
import {TextValue} from '../../../../../models/text-value.model';
import {ProjectType} from '../../models/project-type.model';

@Component({
  selector: 'lc-project-additional-details',
  templateUrl: './project-additional-details.component.html',
})
export class ProjectAdditionalDetailsComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;
  @Input() public configuration: MessageBoxConfiguration;

  @Output() public editingChanged = new EventEmitter<{component: string, isEditing: boolean}>();

  public showCapitalImprovementPanel: boolean;
  public loadingReasonRefList: boolean = false;
  public collapsed: boolean = false;
  public loadingProjectCodes: boolean = false;
  public loadingProjectTypes: boolean = false;
  public loadingProjectPriorities: boolean = false;
  public projectCodes:  Array<{ text: string, value: string, sortBy: string }> = [];
  public selectedProjectCodes: Array<{ text: string, value: string, sortBy: string }> = [];
  public editProjectCustomFieldsElement: string = ElementConstants.REAL_PROPERTY_PROJECT_CUSTOM_FIELDS_UPDATE;
  public loadingTagRefList: boolean = false;
  public tagRefList: TagRef[] = [];
  public priorityList: string[] = [];
  private allProjectCodeRefs: ProjectCodeRef[];
  public selectedProjectTypes: TextValue[] = [];
  public selectedRpirProjectType: TextValue;
  private allProjectTypeRefs: ProjectTypeRef[];
  public projectType: string;
  public projectTypes: TextValue[] = [];
  public rpirProjectTypes: TextValue[] = [];
  public reasonRefList: CapitalImprovementReasonRef[];
  public prioritiesToSave: ProjectPriority[] = [];
  public hasEditProgramPlansPermission: boolean = false;
  public hasEditClassificationPermission: boolean = false;
  public hasEditAdditionalPermission: boolean = false;
  public hasEditDescriptionPermission: boolean = false;
  public hasEditJustificationPermission: boolean = false;
  public hasEditCapitalImprovementPermission: boolean = false;
  public hasEditRequestInfoPermission: boolean = false;
  public hasEditAuditPermission: boolean = false;
  public hasEditPriorityPermission: boolean = false;
  public auditFieldsRequired: boolean = false;
  public duplicateErrorMessage: string = 'Priorities may not be used more than once per project';
  public mtfErrorMessage: string = 'Priorities must include MTF';
  public projectCopy: Project;

  public maxDate: Date = new Date();

  @ViewChild('projectRequestInfoForm') public projectRequestInfoForm: NgForm;
  @ViewChild('projectProgramPlansForm') public projectProgramPlansForm: NgForm;
  @ViewChild('projectClassificationForm') public projectClassificationForm: NgForm;
  @ViewChild('projectPriorityForm') public projectPriorityForm: NgForm;
  @ViewChild('projectAdditionalForm') public projectAdditionalForm: NgForm;
  @ViewChild('projectCustomFieldValues') public projectCustomFieldValues: LcCustomFieldValuesComponent;
  @ViewChild('projectDescriptionForm') public projectDescriptionForm: NgForm;
  @ViewChild('projectJustificationForm') public projectJustificationForm: NgForm;
  @ViewChild('projectCapitalImprovementForm') public projectCapitalImprovementForm: NgForm;
  @ViewChild('projectAuditForm') public projectAuditForm: NgForm;

  public editingDescription: boolean = false;
  public editingJustification: boolean = false;
  public editingProgramPlans: boolean = false;
  public editingCapitalImprovement: boolean = false;
  public editingCustomFields: boolean = false;
  public editingClassification: boolean = false;
  public editingPriority: boolean = false;
  public editingRequestInfo: boolean = false;
  public editingAudit: boolean = false;
  public editingAdditional: boolean = false;


  private destroy$: Subject<boolean> = new Subject<boolean>();
  public toEditProject: Project;

  constructor(public projectService: ProjectService,
              public projectApiService: ProjectApiService,
              public projectLookupService: ProjectLookupService,
              public projectLookupApiService: ProjectLookupApiService,
              public utilService: UtilService,
              private datePipe: DatePipe,
              public stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              public permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.refreshProjectDetailsData();
    }
  }

  public ngOnInit() {
    this.hasEditProgramPlansPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_PROGRAM_PLANS_UPDATE);
    this.hasEditClassificationPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_CLASSIFICATION_UPDATE);
    this.hasEditAdditionalPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ADDITIONAL_UPDATE);
    this.hasEditDescriptionPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_DESCRIPTION_UPDATE);
    this.hasEditJustificationPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_JUSTIFICATION_UPDATE);
    this.hasEditRequestInfoPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_REQUEST_INFO_UPDATE);
    this.hasEditCapitalImprovementPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_CAPITAL_IMPROVEMENT_UPDATE);
    this.hasEditAuditPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_AUDIT_UPDATE);
    this.hasEditPriorityPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_PRIORITY_UPDATE);
    if (this.project.projectClassification.rpirTypeRefList) {
      if ((this.project.projectClassification.rpirTypeRefList.filter(r => r.type === 'Capital Improvement')).length > 0) {
        this.getCapitalImprovementReasons();
        this.showCapitalImprovementPanel = true;
      }
    }
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.projectCopy = this.toEditProject;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshProjectDetailsData() {
    if (this.project.projectClassification.rpirTypeRefList) {
      if ((this.project.projectClassification.rpirTypeRefList.filter(r => r.type === 'Capital Improvement')).length > 0) {
        this.getCapitalImprovementReasons();
        this.showCapitalImprovementPanel = true;
      } else {
        this.showCapitalImprovementPanel = false;
      }
    }
  }

  public setEditing(component: string, value: boolean) {
    switch (component) {
      case 'description':
        this.editingDescription = value;
        this.editingChanged.emit({component: component, isEditing: value});
        break;
      case 'justification':
        this.editingJustification = value;
        this.editingChanged.emit({component: component, isEditing: value});
        break;
      case 'programPlans': this.editingProgramPlans = value; break;
      case 'capitalImprovement': this.editingCapitalImprovement = value; break;
      case 'customFields': this.editingCustomFields = value; break;
      case 'classification': this.editingClassification = value; break;
      case 'priority': this.editingPriority = value; break;
      case 'requestInfo': this.editingRequestInfo = value; break;
      case 'audit': this.editingAudit = value; break;
      case 'additional': this.editingAdditional = value; break;
    }
    this.projectService.editingChanged$.next(value);
  }

  public openProjectDescriptionBox() {
    this.projectService.descriptionBoxClicked = true;
  }

  public openProjectJustificationBox() {
    this.projectService.justificationBoxClicked = true;
  }

  public editProjectAudit() {
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('audit', true);
  }

  public editProjectClassification(){
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('classification', true);
    this.loadingProjectTypes = true;

    this.selectedProjectTypes = this.initSelectedProjectTypes(this.toEditProject.projectClassification.typeRefList);
    const selectedRpirProjectTypes: TextValue[] = this.initSelectedProjectTypes(this.project.projectClassification.rpirTypeRefList);
    if ((selectedRpirProjectTypes?.length || 0) > 0) {
      this.selectedRpirProjectType = selectedRpirProjectTypes[0];
      this.toEditProject.projectClassification.rpirTypeRefList = this.toEditProject.projectClassification.rpirTypeRefList
        .filter(type => type.id === this.selectedRpirProjectType.value);

    }

    this.projectLookupService.getProjectTypes()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingProjectTypes = false)
      )
      .subscribe(result => {
        this.allProjectTypeRefs = result.map(projectType => new ProjectTypeRef(projectType));
        this.projectTypes = this.filterAndSortProjectTypes(result, false);
        this.rpirProjectTypes = this.filterAndSortProjectTypes(result, true);
      });

    this.initSelectedProjectCodes();
    this.loadingProjectCodes = true;
    this.projectLookupService.getProjectCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.allProjectCodeRefs = result;
        this.projectCodes = [];
        for (const code of result) {
          this.projectCodes.push({
            text: code.code + ' - ' + code.description,
            value: code.id,
            sortBy: code.code
          });
        }
        this.projectCodes = this.stringArrayCaseInsensitiveSortPipe.transform(this.projectCodes, 'text');
        this.loadingProjectCodes = false;
      });
  }

  private filterAndSortProjectTypes(projectTypes: ProjectType[], isRpir: boolean): TextValue[] {
    return projectTypes
      .filter(projectType => projectType.isRpir === isRpir)
      .map(projectType => new TextValue({text: projectType.type, value: projectType.id}))
      .sort((a, b) => a.text.localeCompare(b.text, 'en-US', {sensitivity: 'base'}));
  }

  public editProjectPriority(){
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('priority', true);
    this.getRealPropertyPriorities();
  }

  public addProjectPriority() {
    this.collapsed = false;
    let newPriorityToAdd: ProjectPriority[];

    newPriorityToAdd = this.utilService.deepCopy(this.toEditProject.priorityList);
    const newPriority: ProjectPriority = new ProjectPriority();
    newPriority.isNewRecord = true;
    newPriorityToAdd.splice(0, 0, newPriority);
    this.toEditProject.priorityList = this.utilService.deepCopy(newPriorityToAdd);
  }

  private initSelectedProjectTypes(typeRefList: ProjectTypeRef[]): TextValue[] {
    return typeRefList
      ?.map(typeRef => new TextValue({text: typeRef.type, value: typeRef.id}))
      .sort((a, b) => a.text.localeCompare(b.text, 'en-US', {sensitivity: 'base'})) || [];
  }

  private initSelectedProjectCodes(): void {
    this.selectedProjectCodes = [];
    if (this.project.projectClassification && !this.utilService.isArrayNullOrEmpty(this.project.projectClassification.codeRefList)) {
      this.project.projectClassification.codeRefList.forEach(projectCodeRef => {
        this.selectedProjectCodes.push({
          text: projectCodeRef.code + ' - ' + projectCodeRef.description,
          value: projectCodeRef.id,
          sortBy: projectCodeRef.code
        });
      });
      this.selectedProjectCodes = this.stringArrayCaseInsensitiveSortPipe.transform(this.selectedProjectCodes, 'text');
    }
  }

  public editProjectProgramPlans(){
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('programPlans', true);
  }

  public editProjectDescription(){
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('description', true);
  }

  public editProjectJustification(){
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('justification', true);
  }

  public editProjectRequestInfo(){
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('requestInfo', true);
  }

  public editProjectAdditional(){
    this.getRealPropertyTags();
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing('additional', true);
  }

  public saveProjectAudit() {
    if (this.projectAuditForm.invalid) {
      this.notificationService.warningMsg('Missing Required Fields');
    } else {
      this.projectService.saveProjectAudit(this.toEditProject)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          complete: () => {
            this.setEditing('audit', false);
            this.notificationService.successMsg('Audit information saved successfully');
          }
        });
    }
  }

  public saveProjectClassification() {
  if (this.projectClassificationForm.invalid) {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectClassificationForm));
  } else {
    this.projectService.saveProjectClassification(this.toEditProject)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        complete: () => {
          this.setEditing('classification', false);
          this.notificationService.successMsg('Classification information saved successfully');
          this.projectService.refreshProjectManagementDataRequired$.next(true);
        }
      });
  }
}

  public saveProjectPriority() {
    if (this.projectPriorityForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectPriorityForm));
    } else {
        let errorMessages: string[] = [];
        this.prioritiesToSave = [];
        this.toEditProject.priorityList.forEach(priority => {
          if (!priority.isMarkedForDelete) {
            if (this.utilService.isNullOrEmpty(this.prioritiesToSave)){
              this.prioritiesToSave.push(priority);
            } else {
              if ((this.prioritiesToSave.filter(r => r.projectPriorityType === priority.projectPriorityType)).length > 0) {
                if (!errorMessages.includes(this.duplicateErrorMessage)) {
                  errorMessages.push(this.duplicateErrorMessage);
                }
              } else {
                  this.prioritiesToSave.push(priority);
              }
            }
          }
        });
      if ((this.prioritiesToSave.filter(r => r.projectPriorityType === 'MTF')).length === 0) {
           errorMessages.push(this.mtfErrorMessage);
      }
      if (errorMessages.length === 1) {
        this.notificationService.errorMsg(errorMessages[0]);
      } else {
        if (errorMessages.length > 1) {
          this.notificationService.errorMsgWithHtml(
            '<ul class="pl-3">' + (errorMessages.reduce((previous, current, i) =>
              (i === 0 ? '<li>' + current + '</li>' : previous + '<li>' + current + '</li>'), '') + '</ul>'));
        } else {
          this.projectService.saveProjectPriority(this.toEditProject.id, this.prioritiesToSave)
            .pipe(takeUntil(this.destroy$))
            .subscribe(result => {
                this.projectService.currentProjectChanged$.next(result);
              this.setEditing('priority', false);
              this.notificationService.successMsg('Priority information saved successfully');
              }, error => {
                this.notificationService.errorMsg(error.text);
              }, () => this.projectService.refreshProjectManagementDataRequired$.next(true)
            );
        }
      }

    }
  }

  public saveProjectProgramPlans() {
    if (this.isValid()) {
      if (this.projectProgramPlansForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectProgramPlansForm));
      } else {
        this.projectService.saveProjectProgramPlans(this.toEditProject)
          .pipe(takeUntil(this.destroy$))
          .subscribe({
            complete: () => {
              this.setEditing('programPlans', false);
              this.notificationService.successMsg('Program Plans information saved successfully');
              this.projectService.refreshProjectManagementDataRequired$.next(true);
            }
          });
      }
    }
  }

  public isValid() {
    let isValid = true;
    if (this.utilService.isNullOrEmpty(this.toEditProject.estimatedStartDate) &&
      (!this.utilService.isNullOrEmpty(this.toEditProject.estimatedEndDate))) {
      this.notificationService.errorMsg('The Estimated Start Date is required if there is an Estimated End Date');
      isValid = false;
    }
    if (!this.utilService.isNullOrEmpty(this.toEditProject.estimatedStartDate)) {
      const estimatedStartDate = this.utilService.formatDateToCompare(new Date(this.toEditProject.estimatedStartDate));
      if (!this.utilService.isNullOrEmpty(this.toEditProject.estimatedEndDate)) {
        const estimatedEndDate = this.utilService.formatDateToCompare(new Date(this.toEditProject.estimatedEndDate));
        if (estimatedEndDate < estimatedStartDate) {
          this.notificationService.errorMsg('The Estimated End Date cannot be before the Estimated Start Date');
          isValid = false;
        }
      }
      if (!this.utilService.isNullOrEmpty(this.toEditProject.projectCompleteDate)) {
        const projectCompleteDate = this.utilService.formatDateToCompare(new Date(this.toEditProject.projectCompleteDate));
        if (projectCompleteDate < estimatedStartDate) {
            this.notificationService.errorMsg('The Actual Completion Date cannot be before the Estimated Start Date');
            isValid = false;
        }
      }
      if (!this.utilService.isNullOrEmpty(this.toEditProject.projectCancelDate)) {
        const projectCancelDate = this.utilService.formatDateToCompare(new Date(this.toEditProject.projectCancelDate));
        if (projectCancelDate < estimatedStartDate) {
            this.notificationService.errorMsg('The Project Cancel Date cannot be before the Estimated Start Date');
            isValid = false;
        }
      }
    }

    return isValid;

  }

  public saveProjectDescription() {
    if (this.projectDescriptionForm.invalid) {
      this.notificationService.warningMsg('A description is required.');
    } else {
      this.projectService.saveProjectDescription(this.toEditProject)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Description saved successfully.');
          this.setEditing('description', false);
          this.editingChanged.emit({component: 'description', isEditing: false});
        });
    }
  }

  public saveProjectJustification() {
    if (this.projectJustificationForm.invalid) {
      this.notificationService.warningMsg('A justification is required.');
    } else {
      this.projectService.saveProjectJustification(this.toEditProject)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Justification saved successfully.');
          this.setEditing('justification', false);
          this.editingChanged.emit({component: 'justification', isEditing: false});
        });
    }
  }

  public saveProjectRequestInfo() {
    if (this.projectRequestInfoForm.invalid) {
      this.notificationService.warningMsg('Missing required info');
    } else {
      this.projectService.saveProjectRequestInfo(this.toEditProject)
        .pipe(takeUntil(this.destroy$))
        .subscribe(_ => {
          this.setEditing('requestInfo', false);
          this.notificationService.successMsg('Request Information saved successfully.');
        });
    }
  }

  public saveProjectAdditional() {
    if (this.projectAdditionalForm.invalid) {
      this.notificationService.warningMsg('Missing required info');
    } else {
      this.projectService.saveProjectAdditional(this.toEditProject)
        .pipe(takeUntil(this.destroy$))
        .subscribe(_ => {
          this.setEditing('additional', false);
        });
    }
  }

  public cancelEditProjectAudit(): void {
    this.setEditing('audit', false);
  }

  public cancelEditProjectClassification(): void {
    this.setEditing('classification', false);
  }

  public cancelEditProjectAdditional(): void {
    this.toEditProject = this.projectCopy;
    this.setEditing('additional', false);
  }

  public cancelEditProjectProgramPlans(): void {
    this.setEditing('programPlans', false);
  }

  public cancelEditProjectDescription(): void {
    this.setEditing('description', false);
  }

  public cancelEditProjectJustification(): void {
    this.setEditing('justification', false);
  }

  public cancelEditProjectRequestInfo(): void {
    this.setEditing('requestInfo', false);
  }

  public cancelEditProjectCapitalImprovement(): void {
    this.setEditing('capitalImprovement', false);
  }

  public cancelEditProjectPriority(): void {
    this.setEditing('priority', false);
  }

  public editProjectCapitalImprovement(){
    this.getCapitalImprovementReasons();
    this.toEditProject = this.projectService.getEditProject(this.project);
    if (!this.toEditProject.capitalImprovement){
      if (this.toEditProject.projectClassification.rpirTypeRefList) {
        if ((this.toEditProject.projectClassification.rpirTypeRefList.filter(r => r.type === 'Capital Improvement')).length > 0) {
          this.toEditProject.capitalImprovement = new ProjectCapitalImprovement();
        }
      }
    }
    this.setEditing('capitalImprovement', true);
  }

  public saveProjectCapitalImprovement(): void {
    if (this.projectCapitalImprovementForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectCapitalImprovementForm));
    } else {
      this.projectService.saveProjectCapitalImprovement(this.toEditProject)
        .pipe(takeUntil(this.destroy$))
        .subscribe(_ => this.setEditing('capitalImprovement', false));
    }
  }

  public getCapitalImprovementReasons() {
    if (this.utilService.isArrayNullOrEmpty(this.reasonRefList)) {
      this.loadingReasonRefList = true;
      this.projectLookupApiService.getCapitalImprovementReasons()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.reasonRefList = result;
          this.loadingReasonRefList = false;
        });
    }
  }

  public getRealPropertyTags(): void {
    this.loadingTagRefList = true;
    this.projectLookupService.getRealPropertyTags()
      .pipe(takeUntil(this.destroy$))
      .subscribe(tags => {
        this.tagRefList = tags;
        this.loadingTagRefList = false;
      });
  }

  public getRealPropertyPriorities(): void {
    this.loadingProjectPriorities = true;
    this.projectLookupService.getRealPropertyPriorities()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingProjectPriorities = false)
      )
      .subscribe(priorities => {
        this.priorityList = priorities;
      });
  }

  public getAllCustomFieldValues(): void {
    this.projectApiService.getAllCustomFieldValues(this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((getAllCustomFieldValuesResults: CustomFieldValue[]) => {
        this.toEditProject.customFieldValues = getAllCustomFieldValuesResults;
      });
  }

  public saveCustomFieldValues(customFieldValues: CustomFieldValue[]): void {
    this.projectApiService.saveCustomFieldValues(this.project.id, customFieldValues)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.setEditing('customFields', false); }))
      .subscribe((customFieldValueResults: CustomFieldValue[]) => {
        this.project.customFieldValues = customFieldValueResults;
        this.notificationService.successMsg('Custom Field Values saved');
      });
  }

  public trackById(index: number, item: any): string {
    return item.id;
  }

  private isDateValid(dateValue?): boolean {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date' && date) {
      return true;
    } else {
      return false;
    }
  }

  public setLastAuditDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.toEditProject.projectAudit.lastAuditDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.toEditProject.projectAudit.lastAuditDate = null;
    }
  }

  public onProjectCodeValueChange(vals: any): void {
    this.toEditProject.projectClassification.codeRefList = [];
    if (!this.utilService.isNullOrEmpty(vals)) {
      for (const val of vals) {
        for (const projectCode of this.projectCodes) {
          if (val.text === projectCode.text) {
            const codeRef: ProjectCodeRef = this.getProjectCodeRef(projectCode.value);
            if ( codeRef !== null ) {
              this.toEditProject.projectClassification.codeRefList.push(codeRef);
            }
          }
        }
      }
      this.selectedProjectCodes = vals;
    }
  }

  private getProjectCodeRef(id: string): ProjectCodeRef {
    let foundCodeRef: ProjectCodeRef = null;
    if (!this.utilService.isNullOrEmpty(id) && !this.utilService.isArrayNullOrEmpty(this.allProjectCodeRefs)) {
      this.allProjectCodeRefs.forEach(codeRef => {
        if ( codeRef.id === id ) {
          foundCodeRef = codeRef;
          return;
        }
      });
    }

    return foundCodeRef;
  }

  public onRpirProjectTypeValueChange(selectedValue: TextValue) {
    if (selectedValue) {
      this.toEditProject.projectClassification.rpirTypeRefList = this.getProjectTypeRefs([selectedValue]);
    } else {
      this.toEditProject.projectClassification.rpirTypeRefList = [];
    }
  }

  public onProjectTypeValueChange(selectedValues: TextValue[]): void {
    this.toEditProject.projectClassification.typeRefList = this.getProjectTypeRefs(selectedValues);
  }

  private getProjectTypeRefs(selectedValues: TextValue[]): ProjectTypeRef[] {
    let typeRefList = [];
    if (!this.utilService.isNullOrEmpty(selectedValues)) {
      typeRefList = selectedValues.map(textValue => {
        const typeRef: ProjectTypeRef = this.getProjectTypeRef(textValue.value);
        if (typeRef) {
          return typeRef
        }
      });
    }
    return typeRefList;
  }

  private getProjectTypeRef(id: string): ProjectTypeRef {
    let foundTypeRef: ProjectTypeRef = null;
    if (!this.utilService.isNullOrEmpty(id) && !this.utilService.isArrayNullOrEmpty(this.allProjectTypeRefs)) {
      this.allProjectTypeRefs.forEach(typeRef => {
        if (typeRef.id === id) {
          foundTypeRef = typeRef;
          return;
        }
      });
    }

    return foundTypeRef;
  }

  public auditField_valueChange (val: any) {
    const projectAudit: ProjectAudit = this.project.projectAudit;
    if (!this.utilService.isNullOrUndefined(projectAudit)) {
      this.auditFieldsRequired = (!this.utilService.isNullOrUndefined(projectAudit.lastAuditDate) !==
        !this.utilService.isNullOrEmpty(projectAudit.lastAuditBy));
    }
  }

  public removeProjectPriority(index: number) {
    if (!this.utilService.isNullOrEmpty(this.toEditProject.priorityList)) {
      this.toEditProject.priorityList.splice(index, 1);
    }
  }
}
