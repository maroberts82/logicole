import {
  Component, EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit, Output,
  SimpleChanges
} from '@angular/core';

import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {Project} from '../../models/project.model';
import {FundingType} from '../../../models/funding-type.enum';
import {ProjectWorkflowActions} from '../../models/project-workflow-actions.enum';


@Component({
  selector: 'lc-project-funding',
  templateUrl: './project-funding.component.html',
  styleUrls: ['./project-funding.component.scss']
})

export class ProjectFundingComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public project: Project;
  @Input() public isEditable: boolean = true;
  @Output() public fundingChanges: EventEmitter<Project> = new EventEmitter<Project>();

  public FundingType = FundingType;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public hasRequestedFundingUpdatePermission: boolean = false;
  public hasProgrammedFundingUpdatePermission: boolean = false;

  public showFundsProgrammed: boolean = false;

  constructor(private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.hasRequestedFundingUpdatePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_REQUESTED_FUNDING_UPDATE);
    this.hasProgrammedFundingUpdatePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_PROGRAMMED_FUNDING_UPDATE);
    this.showFundsProgrammed = this.areFundsProgrammed();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.requirement && !changes.requirement.firstChange) {
      this.showFundsProgrammed = this.areFundsProgrammed();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public fundingDetailChanges(project: Project) {
    this.fundingChanges.emit(project);
  }

  private areFundsProgrammed(): boolean {
    if ((this.project.workflowState?.workflowStepHistories?.length || 0) > 0) {
      return this.project.workflowState?.workflowStepHistories.findIndex(step => step.workflowActionName === ProjectWorkflowActions.FUNDS_PROGRAMMED) >= 0;
    } else {
      return false;
    }
  }
}
