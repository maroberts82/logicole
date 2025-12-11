import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {ProjectService} from '../../../../services/project.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Subject, Subscription} from 'rxjs';
import {Project} from '../../../models/project.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-project-environmental-impacts',
  templateUrl: './project-environmental-impacts.component.html'
})
export class ProjectEnvironmentalImpactsComponent implements OnInit, OnDestroy {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;

  @ViewChild('projectEnvironmentalImpactsEditForm') public projectEnvironmentalImpactsEditForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public environmentalImpactOptions: string[];
  public loadingEnvironmentalImpactOptions: boolean = false;
  public toEditProject: Project;
  public canEditEnvImpacts: boolean;
  public editingEnvironmentalImpacts: boolean = false;

  constructor(public projectService: ProjectService,
              public notificationService: NotificationService,
              public permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ENV_IMPACT_UPDATE)){
      this.canEditEnvImpacts = true;
    }
    this.loadEnvironmentalImpactOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingEnvironmentalImpacts = value;
    this.projectService.editingChanged$.next(value);
  }

  public onEnvironmentalImpactsEdit() {
    this.toEditProject = this.projectService.getEditProject(this.project);
    this.setEditing(true);
  }

  public onCancelEnvironmentalImpactsEdit() {
    this.setEditing(false);
  }

  public onUpdateEnvironmentalImpacts() {
      if (this.projectEnvironmentalImpactsEditForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.projectEnvironmentalImpactsEditForm));
      } else {
        this.projectService.saveEnvironmentalImpacts(this.toEditProject)
          .pipe(takeUntil(this.destroy$))
          .subscribe(project => this.setEditing(false));
    }
  }

  public loadEnvironmentalImpactOptions() {
    this.loadingEnvironmentalImpactOptions = true;
    let environmentalImpactOptsSubscription: Subscription;
    environmentalImpactOptsSubscription = this.projectService.getEnvironmentalImpactOptions()
      .pipe(takeUntil(this.destroy$))
      .subscribe((options: string[]) => {
        this.environmentalImpactOptions = options;
      }, error => {
        this.notificationService.errorMsg('There was an issue retrieving the environmental impact options');
      });
    environmentalImpactOptsSubscription.add(() => this.loadingEnvironmentalImpactOptions = false);
  }
}
