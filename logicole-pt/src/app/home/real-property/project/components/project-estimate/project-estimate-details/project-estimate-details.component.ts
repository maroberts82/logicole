import {Component, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Project} from '../../../models/project.model';
import {ProjectEstimate} from '../../../models/project-estimate.model';
import {ElementConstants} from '../../../../../../constants';
import {ProjectService} from '../../../../services/project.service';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '../../../../../../services/core';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-project-estimate-details',
  templateUrl: './project-estimate-details.component.html',
})
export class ProjectEstimateDetailsComponent implements OnInit, OnChanges {
  @Input() public collapsed: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;

  public newProjectEstimate: ProjectEstimate[] = [];
  public estimatesToEdit: ProjectEstimate[] = [];
  public loadingEstimateSourceTypeList: boolean = false;
  public estimateSourceTypeList: string[];
  public editingEstimateDetails: boolean = false;

  public hasEditEstimateDetailsPermission: string = ElementConstants.REAL_PROPERTY_PROJECT_ESTIMATE_UPDATE;

  @ViewChild('projectEstimateDetailsForm') public projectEstimateDetailsForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              public projectLookupService: ProjectLookupService,
              public utilService: UtilService,
              public permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.getProjectEstimateTypes();
    }
  }

  public ngOnInit() {
    this.getProjectEstimateTypes();
  }

  public setEditing(value: boolean) {
    this.editingEstimateDetails = value;
    this.projectService.editingChanged$.next(value);
  }

  public addProjectEstimate() {
    this.collapsed = false;

    if (!this.estimatesToEdit) {
      this.estimatesToEdit = [];
    }

    this.newProjectEstimate = this.utilService.deepCopy(this.estimatesToEdit);
    const estimate: ProjectEstimate = new ProjectEstimate();
    estimate.isNewRecord = true;
    estimate.estimateDate = new Date();
    estimate.designStatus = 'Not in Design';
    this.newProjectEstimate.splice(0, 0, estimate);
    this.estimatesToEdit = this.utilService.deepCopy(this.newProjectEstimate);
  }

  public editProjectEstimateDetails() {
    this.setEditing(true);
    this.estimatesToEdit = this.utilService.deepCopy(this.project.projectEstimateList);
   }

  public cancelEditEstimateDetails(): void {
    this.setEditing(false);
    this.estimatesToEdit = [];
  }

  public isValid() {
    let isValid = true;
    const listToValidate: ProjectEstimate[] = [];
    for (const record of this.estimatesToEdit) {
      if (!record.isMarkedForDelete) {
        listToValidate.push(record);
      }
    }
    if (listToValidate) {
      for (const estimates of listToValidate) {
        if (!estimates.isMarkedForDelete) {
          if ((listToValidate.filter(r => r.estimateSourceType === estimates.estimateSourceType)).length > 1) {
            this.notificationService.errorMsg(estimates.estimateSourceType + ' may only be selected on one estimate detail per project');
            isValid = false;
          }
        }
      }
    }
    return isValid;
  }

  public saveEstimateDetails() {
    if (this.isValid()) {
      if (this.projectEstimateDetailsForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectEstimateDetailsForm));
      } else {
        this.deleteAnyMarkedForDelete();
        this.projectService.saveEstimateDetails(this.estimatesToEdit, this.project.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(project => this.setEditing(false));
        if (this.project.requirementRefList && this.project.requirementRefList.length > 0){
          this.notificationService.warningMsg('Changes to Estimates will not be carried over to related Requirements.');
        }
      }
    }
  }

  public getProjectEstimateTypes() {
    if (this.utilService.isArrayNullOrEmpty(this.estimateSourceTypeList)) {
      this.loadingEstimateSourceTypeList = true;
      this.projectLookupService.getProjectEstimateTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.estimateSourceTypeList = result.sort();
          this.loadingEstimateSourceTypeList = false;
          });
     }
    }

    public checkForDuplicateEstimateTypes(estimate: ProjectEstimate) {
       if ((this.estimatesToEdit.filter(r => r.estimateSourceType === estimate.estimateSourceType)).length > 1) {
         this.notificationService.errorMsg(estimate.estimateSourceType + ' may only be selected on one estimate detail per project');
      }

   }

  private deleteEstimate(index: number) {
    if (!this.utilService.isNullOrEmpty(this.estimatesToEdit[index])) {
      this.estimatesToEdit.splice(index, 1);
    }
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.estimatesToEdit.length - 1; i >= 0; i--) {
      if (this.estimatesToEdit[i].isMarkedForDelete) {
        this.deleteEstimate(i);
      }
    }
  }

  public removeProjectEstimate(index: number) {
    if (!this.utilService.isNullOrEmpty(this.estimatesToEdit[index])) {
      this.estimatesToEdit.splice(index, 1);
    }
  }

}

