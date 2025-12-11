import {Component, OnDestroy, OnInit} from '@angular/core';
import {RealPropertyBase} from '../../../common/real-property.base';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {ProjectService} from '../../../services/project.service';
import {RouteConstants} from '@lc-constants/*';
import {FormArray, FormBuilder, FormControl, FormGroup, Validators} from '@angular/forms';
import {Project} from '../../models/project.model';
import {Contact, MessageBoxConfiguration} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {ProjectLookupService} from '../../../services/project-lookup.service';
import {ProjectCodeRef} from '../../models/project-code-ref.model';
import {ProjectTypeRef} from '../../models/project-type-ref.model';
import {NotificationService} from '@lc-services/*';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {TagRef} from '../../../../../models/tag-ref.model';
import {Subject} from 'rxjs';
import {ProjectPriority} from '../../models/project-priority.model';
import {ProjectType} from '../../models/project-type.model';
import {TextValue} from '../../../../../models/text-value.model';


@Component({
  selector: 'lc-new-project',
  templateUrl: './new-project.component.html'
})
export class NewProjectComponent extends RealPropertyBase implements OnInit, OnDestroy {
  private project: Project = new Project();
  private projectNumberControl: FormControl;
  public projectForm: FormGroup;
  public priorityList: FormArray;
  public configuration: MessageBoxConfiguration;
  public collapsed: boolean = false;
  public editing: boolean = true;
  public locationHierarchy: FormControl;

  public loadingProjectCodes: boolean = false;
  public loadingProjectTypes: boolean = false;
  public loadingTagRefList: boolean = false;
  public loadingProjectPriorities: boolean = false;
  public duplicateErrorMessage: string = 'Priorities may not be used more than once per project';
  public mtfErrorMessage: string = 'Priorities must include MTF';

  public tagRefList: TagRef[] = [];
  public projectCodes: ProjectCodeRef[];
  public priorityTypeList: string[] = [];
  public newPriority: ProjectPriority;

  public currentSystemDate: Date = new Date();
  public projectType: string;
  public projectTypes: ProjectTypeRef[];
  public rpirProjectTypes: ProjectTypeRef[];

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              protected locationHierarchyService: LocationHierarchyService,
              public projectService: ProjectService,
              public utilService: UtilService,
              public projectLookupService: ProjectLookupService,
              private notificationService: NotificationService,
              private formBuilder: FormBuilder) {
    super();
  }

  public ngOnInit() {
    this.loadProjectTypesAndCodes();
    this.configuration = this.projectService.projectBoxConfig;

    this.projectForm = this.createForm();
    this.priorityList = this.projectForm.get('priorityList') as FormArray;
    this.populateDefaultPriority();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private createForm(): FormGroup {
    this.projectNumberControl = new FormControl('');
    return this.formBuilder.group({
      locationHierarchy: ['', [Validators.required]],
      projectNumber: this.projectNumberControl,
      title: '',
      projectRequest: this.formBuilder.group({
        requesterName: '',
        requesterPhoneNumber: '',
        requesterEmail: '',
        requesterDesignation: '',
        requestDate: new Date(),
      }),
      description: '',
      justification: '',
      projectClassification: this.formBuilder.group({
        typeRefList: [null],
        rpirTypeRefList: [null],
        codeRefList: [null],
        workOrderNumber: ''
      }),
      priorityList: this.formBuilder.array([]),
      tagRefList: [null]
    });

  }

  public createProject() {
    if (this.locationHierarchyService.isFormValid(this.projectForm)) {
      let errorMessages: string[] = [];
      this.project = {...this.projectForm.value, isRecordActive: true};
      if (!this.project.priorityList.find(r => r.projectPriorityType === 'MTF')){
        errorMessages.push(this.mtfErrorMessage);
      }
      this.project.priorityList.forEach(priority => {
        if ((this.project.priorityList.filter(r => r.projectPriorityType === priority.projectPriorityType)).length > 1) {
          if (!errorMessages.includes(this.duplicateErrorMessage)) {
            errorMessages.push(this.duplicateErrorMessage);
          }
        }
      });
      if (errorMessages.length === 1) {
        this.notificationService.errorMsg(errorMessages[0]);
      } else {
        if (errorMessages.length > 1) {
          this.notificationService.errorMsgWithHtml(
            '<ul class="pl-3">' + (errorMessages.reduce((previous, current, i) =>
              (i === 0 ? '<li>' + current + '</li>' : previous + '<li>' + current + '</li>'), '') + '</ul>'));
        } else {
          const locationHierarchy = <FormControl>this.projectForm.get(`locationHierarchy`);

          this.project.facilityRefList = locationHierarchy.value.facility.map(facilityContainer => facilityContainer.facilityRef);
          this.project.managedByNodeRef = locationHierarchy.value.responsibleOrganization.organizationRef;


          delete this.project['locationHierarchy'];

          this.projectService.createProject(this.project)
            .pipe(
              takeUntil(this.destroy$)
            )
            .subscribe(_ => this.projectService.refreshProjectManagementDataRequired$.next(true));
        }
      }
    }
  }

  public cancelCreateProject() {
    this.locationHierarchyService.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
  }

  public populateDefaultPriority(): void {
    this.newPriority = new ProjectPriority();
    this.newPriority.projectPriorityType = 'MTF';
    this.newPriority.priorityValue = '0';
    this.newPriority.isNewRecord = true;
    this.newPriority.isMarkedForDelete = false;

    this.priorityList.push(this.getPriorityControl(this.newPriority));

  }

  public addProjectPriority(){
    this.collapsed = false;
    const newPriority: ProjectPriority = new ProjectPriority();
    newPriority.isNewRecord = true;
    this.priorityList.push(this.getPriorityControl(newPriority));
  }

  private getPriorityControl(projectPriority: ProjectPriority): FormGroup {
    return this.formBuilder.group({
      projectPriorityType: [projectPriority.projectPriorityType],
      priorityNumber: [projectPriority.priorityValue],
      isNewRecord: [projectPriority.isNewRecord],
      isMarkedForDelete: [projectPriority.isMarkedForDelete]
    });
  }

  public loadProjectTypesAndCodes() {
    this.loadingProjectTypes = true;
    this.projectLookupService.getProjectTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.projectTypes = this.filterAndSortProjectTypes(result, false);
        this.rpirProjectTypes = this.filterAndSortProjectTypes(result, true);
        });
    this.loadingProjectTypes = false;

    this.loadingProjectCodes = true;
    this.projectLookupService.getProjectCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.projectCodes = this.utilService.sortByName(result, 'code').map(projectCode => {
          return {
            ...projectCode,
            label: this.codeAndDescription(projectCode.code, projectCode.description)
          };
        });
        this.loadingProjectCodes = false;
      });

    this.loadingTagRefList = true;
    this.projectLookupService.getRealPropertyTags()
      .pipe(takeUntil(this.destroy$))
      .subscribe(tags => {
        this.tagRefList = tags;
        this.loadingTagRefList = false;
      });

    this.loadingProjectPriorities = true;
    this.projectLookupService.getRealPropertyPriorities()
      .pipe(takeUntil(this.destroy$))
      .subscribe(priorities => {
        this.priorityTypeList = priorities;
        this.loadingProjectPriorities = false;
      });
  }

  private filterAndSortProjectTypes(projectTypes: ProjectType[], isRpir: boolean): ProjectTypeRef[] {
    return projectTypes
      .filter(projectType => projectType.isRpir === isRpir)
      .map(projectType => new ProjectTypeRef({id: projectType.id, type: projectType.type}))
      .sort((a, b) => a.type.localeCompare(b.type, 'en-US', {sensitivity: 'base'}));
  }

  public codeAndDescription(code: string, description: string): string {
    let returnValue: string = '';
    returnValue = code || '';
    returnValue += (returnValue !== '' && (description || '') !== '') ? ' - ' : '';
    returnValue += description || '';
    return returnValue;
  }

  public trackById(index: number, item: any): string {
    return item.id;
  }

  public onPaste($event: ClipboardEvent) {
    if ($event.clipboardData) {
      // prevent paste operation, then manually get the data and make the change.  If not, then data is applied twice
      $event.preventDefault();

      // Concatenate previous data with new pasted data
      const description = `${this.projectForm.get('description').value}${$event.clipboardData.getData('text')}`;
      this.projectForm.patchValue({
        description: description,
      });
    }
  }

  public removeProjectPriority(index: number) {
      this.priorityList.removeAt(index);

  }

}
