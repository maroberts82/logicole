import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Project} from '../../../models/project.model';
import {ProjectDonate} from '../../../models/project-donate.model';
import {ElementConstants} from '../../../../../../constants';
import {ProjectService} from '../../../../services/project.service';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '../../../../../../services/core';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-project-donated-resources',
  templateUrl: './project-donated-resources.component.html',
})
export class ProjectDonatedResourcesComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public collapsed: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;

  public projectDonate: ProjectDonate;
  public hasEditDonateDetailsPermission: string = ElementConstants.REAL_PROPERTY_PROJECT_DONATE_UPDATE;
  public editingProjectDonate: boolean = false;

    @ViewChild('projectDonateDetailsForm') public projectDonateDetailsForm: NgForm;

  constructor(public projectService: ProjectService,
              public utilService: UtilService,
              public permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.initProjectDonate();
    }
  }

  public ngOnInit() {
    this.initProjectDonate();
  }

  public setEditing(value: boolean) {
    this.editingProjectDonate = value;
    this.projectService.editingChanged$.next(value);
  }

  private initProjectDonate() {
    this.projectDonate = (this.project.projectDonate) ? this.project.projectDonate : new ProjectDonate();
  }

  public editProjectDonateDetails() {
    this.setEditing(true);
  }

  public cancelEditDonateDetails(): void {
    this.setEditing(false);
  }

  public saveDonateDetails() {
    if (this.projectDonateDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectDonateDetailsForm));
    } else {
      this.projectService.saveProjectDonate(this.project)
        .pipe(takeUntil(this.destroy$))
        .subscribe(project => this.setEditing(false));
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
