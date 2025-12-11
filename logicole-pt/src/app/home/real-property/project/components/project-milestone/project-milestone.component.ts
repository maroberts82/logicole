import {Component, ElementRef, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Project} from '../../models/project.model';
import {FormControl, FormGroup, NgForm, ValidationErrors} from '@angular/forms';
import {Subject} from 'rxjs';
import {ProjectService} from '../../../services/project.service';
import {ProjectLookupApiService} from '../../../services/project-lookup-api.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {ProjectMilestone} from '../../models/project-milestone.model';
import {MilestoneRef} from '../../models/milestone-ref.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-project-milestone',
  templateUrl: './project-milestone.component.html'
})
export class ProjectMilestoneComponent implements OnInit, OnChanges {
  @Input() public collapsed: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;

  @Input() public milestoneId: string;
  public loadingData: boolean = false;
  public milestoneRefList: MilestoneRef[] = [];
  public loadingMilestoneRefList: boolean = false;
  public loadingMilestones: boolean = false;
  public canEditMilestone: boolean;
  public isRequired: boolean = true;
  public milestonesToEdit: ProjectMilestone[] = [];
  public milestonesToAdd: ProjectMilestone[] = [];
  public milestonesToSave: ProjectMilestone[] = [];
  public milestonesAll: ProjectMilestone[] = [];
  public milestonesOnPage: ProjectMilestone[] = [];
  public duplicateErrorMessage: string = 'Milestones may not be used more than once per project';
  public dateCompareErrorMessage: string = 'Projected Completion Date must be on or after Projected Start Date';
  public completionDateCompareErrorMessage: string = 'Actual Completion Date must be on or after Projected Start Date';
  public editingMilestone: boolean = false;

  public minValue = 0;
  public maxValue = 100;
  public maxDate: Date = new Date();

  @ViewChild('milestoneDataWrapper') public milestoneDataWrapperComponent: LcDataWrapperComponent;
  public milestoneDataWrapperSettings: LcDataWrapperSettings = {
    id: 'milestoneDataWrapper',
    dataFields: [
      {name: 'milestoneRef.code', label: 'Milestone', sortable: true, filterable: true, exportable: true},
      {name: 'startDate', label: 'Projected Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'projectedCompletionDate', label: 'Projected Completion Date', sortable: true, filterable: true, exportable: true},
      {name: 'percentComplete', label: '% Complete', sortable: true, filterable: true, exportable: true},
      {name: 'actualCompletionDate', label: 'Actual Completion Date', sortable: true, filterable: true, exportable: true},
    ],
    sortSettings: {
      sortFields: [
        {name: 'milestoneRef.code', label: 'Milestone'},
        {name: 'startDate', label: 'Projected Start Date'},
        {name: 'projectedCompletionDate', label: 'Projected Completion Date'},
        {name: 'percentComplete', label: '% Complete'},
        {name: 'actualCompletionDate', label: 'Actual Completion Date'},
      ],
      sortDirection: '',
      defaultSortField: 'startDate'
    },
    showRefresh: true,
    showExport: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    isInnerObject: true
  };

  public milestonesPagingSelections: number[] = [5, 10, 25, 50, 75, 100];
  @ViewChild('milestoneTable', {static: true})
  public milestoneTable: ElementRef<HTMLTableElement>;

  @ViewChild('projectMilestoneForm') public projectMilestoneForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private permissionService: PermissionService,
              private projectLookupApiService: ProjectLookupApiService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.initializeData();
      if (this.milestoneDataWrapperComponent){
        this.milestoneDataWrapperComponent.populateDataList(this.milestonesAll);
      }
    }
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_MILESTONE_UPDATE)){
      this.canEditMilestone = true;
    }
    this.initializeData();
    if (this.milestoneDataWrapperComponent){
      this.milestoneDataWrapperComponent.populateDataList(this.milestonesAll);
    }
  }

  public setEditing(value: boolean) {
    this.editingMilestone = value;
    this.projectService.editingChanged$.next(value);
  }

  public initializeData() {
    this.loadingMilestones = true;
    this.milestonesAll = [];
    this.milestonesToEdit = [];
    this.milestonesToAdd = [];
    if (!this.utilService.isNullOrEmpty(this.project.milestoneList)) {
      this.project.milestoneList.forEach(milestone => {
        const currentMilestone: ProjectMilestone = new ProjectMilestone(milestone);
        this.milestonesAll.push(currentMilestone);
        this.milestonesToEdit.push(currentMilestone);
      });
    }
    this.loadingMilestones = false;

  }

  public refreshProjectMilestones() {
    this.projectService.getProjectById(this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(project => {
        this.projectService.currentProjectChanged$.next(project);
    });
  }

  public addProjectMilestone() {
    this.collapsed = false;
    let newMilestonesToAdd: ProjectMilestone[];

    if (!this.milestonesToAdd) {
      this.milestonesToAdd = [];
    }
    newMilestonesToAdd = this.utilService.deepCopy(this.milestonesToEdit);
    const newMilestone: ProjectMilestone = new ProjectMilestone();
    newMilestone.isNewRecord = true;
    newMilestonesToAdd.splice(0, 0, newMilestone);
    this.milestonesToEdit = this.utilService.deepCopy(newMilestonesToAdd);

  }

  public editProjectMilestone() {
    if (this.milestoneRefList.length === 0) {
       this.getProjectMilestones();
    }

    if (this.milestonesToEdit.length === 0) {
      this.addProjectMilestone();
    }
    this.collapsed = false;
    this.setEditing(true);
  }

  public cancelEditProjectMilestones(): void {
    this.setEditing(false);
    this.initializeData();
  }

   public saveProjectMilestones() {
     if (this.projectMilestoneForm.invalid) {
       this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectMilestoneForm));
     } else {
       let errorMessages: string[] = [];
       let milestoneToSave: ProjectMilestone;
       this.milestonesToAdd = [];
       this.milestonesToEdit.forEach(milestone => {
         if (milestone.isNewRecord) {
           this.milestonesToAdd.push(milestone);
         }
       });
       this.milestonesToSave = [];
       this.milestonesToAdd.concat(this.milestonesAll).forEach(milestone => {
         // look to see if the milestone is in the array of milestones to edit. If it is, use that, otherwise use the original.
         milestoneToSave = this.milestonesToEdit.find(milestonesToEdit => milestonesToEdit.ptId === milestone.ptId && !this.utilService.isNullOrEmpty(milestone.ptId));
         if (this.utilService.isNullOrEmpty(milestoneToSave)) {
           milestoneToSave = milestone;
         }
         if (!milestoneToSave.isMarkedForDelete) {
           if ((this.milestonesToAdd.concat(this.milestonesAll).filter(r => r.milestoneRef.code === milestone.milestoneRef.code)).length > 1) {
             if (!errorMessages.includes(this.duplicateErrorMessage)) {
               milestone.hasMilestoneDuplicateError = true;
               errorMessages.push(this.duplicateErrorMessage);
             }
           }

           if (!this.utilService.isNullOrEmpty(milestone.projectedCompletionDate)) {
             const milestoneStartDate = this.utilService.formatDateToCompare(new Date(milestone.startDate));
             const milestoneEndDate = this.utilService.formatDateToCompare(new Date(milestone.projectedCompletionDate));
             if (milestoneEndDate < milestoneStartDate) {
               milestone.hasDateError = true;
               errorMessages.push(this.dateCompareErrorMessage);
             }
           }
           if (!this.utilService.isNullOrEmpty(milestone.actualCompletionDate)) {
             const milestoneStartDate = this.utilService.formatDateToCompare(new Date(milestone.startDate));
             const milestoneCompletionDate = this.utilService.formatDateToCompare(new Date(milestone.actualCompletionDate));
             if (milestoneCompletionDate < milestoneStartDate) {
               milestone.hasCompletionDateError = true;
               errorMessages.push(this.completionDateCompareErrorMessage);
             }
           }
           this.milestonesToSave.push(milestoneToSave);
         }
       });

       errorMessages = errorMessages.concat(this.getValidationErrors(this.projectMilestoneForm.form));

       if (errorMessages.length > 0) {
         let errorMessagesFormatted: string = '<ul>';
         errorMessages.forEach(error => {
           errorMessagesFormatted += '<li>' + error + '</li>';
         });
         errorMessagesFormatted += '</ul>';
         this.notificationService.errorMsgWithHtml(errorMessagesFormatted);
       } else {
         this.projectService.saveProjectMilestones(this.milestonesToSave, this.project.id)
           .pipe(takeUntil(this.destroy$))
           .subscribe(result => {
               this.projectService.currentProjectChanged$.next(result);
               this.setEditing(false);
               this.notificationService.successMsg('Milestones saved successfully.');
             }, error => {
               this.notificationService.errorMsg(error.text);
             }, () => this.projectService.refreshProjectManagementDataRequired$.next(true)
           );
       }
     }
  }

  public getProjectMilestones() {
    if (this.utilService.isArrayNullOrEmpty(this.milestoneRefList)) {
      this.loadingMilestoneRefList = true;
      this.projectLookupApiService.getProjectMilestones()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.milestoneRefList = this.utilService.sortByName(result, 'code');
          this.loadingMilestoneRefList = false;
        });
    }
  }

  public removeProjectMilestone(index: number) {
    if (!this.utilService.isNullOrEmpty(this.milestonesToEdit[index])) {
      this.milestonesToEdit.splice(index, 1);
    }
  }

  public milestoneDataUpdated(data: any): void {
    this.milestonesOnPage = data.length ? data : [];
  }

  public milestoneAllDataUpdated(data: any) {
    this.milestonesToEdit = data.length ? data : [];
  }

  private getValidationErrors(formGroup: FormGroup): string[] {
    const formControls = formGroup.controls;
    let validationError: ValidationErrors = null;
    const errorMessages: string[] = [];

    if (formControls != null) {
      for (const key in formControls) {
        if (formControls.hasOwnProperty(key)) {
          const control = formControls[key];
          control.markAsTouched();
          control.updateValueAndValidity();

          if (control instanceof FormControl && control.errors != null) {
            validationError = control.errors;
            // There may be many validations, loop thru each one and find the one that has the property 'errorMsg'
            for (const validationKey of Object.keys(validationError)) {
              const errorMessage: string = validationError[validationKey].errorMsg;
              if (errorMessage) {
                if (!errorMessages.includes(errorMessage)) {
                  errorMessages.push(errorMessage);
                }
              }
            }
          }
        }
      }
    }

    return errorMessages;
  }

}
