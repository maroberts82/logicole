import {
  Component, EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit, Output,
  SimpleChanges
} from '@angular/core';
import {Requirement} from '../../models/requirement.model';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {RequirementWorkflowActions} from '../../models/requirement-workflow/requirement-workflow-actions.enum';
import {FundingType} from '../../../models/funding-type.enum';

@Component({
  selector: 'lc-requirement-funding',
  templateUrl: './requirement-funding.component.html',
  styleUrls: ['./requirement-funding.component.scss']
})

export class RequirementFundingComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean = true;
  @Output() public fundingChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  public FundingType = FundingType;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public hasRequestedFundingUpdatePermission: boolean = false;
  public hasProgrammedFundingUpdatePermission: boolean = false;

  public showFundsProgrammed: boolean = false;

  constructor(private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.hasRequestedFundingUpdatePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_REQUESTED_FUNDING_UPDATE);
    this.hasProgrammedFundingUpdatePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_PROGRAMMED_FUNDING_UPDATE);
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

  public fundingDetailChanges(requirement: Requirement) {
    this.fundingChanges.emit(requirement);
  }

  private areFundsProgrammed(): boolean {
    if ((this.requirement.workflowState?.workflowStepHistories?.length || 0) > 0) {
      return this.requirement.workflowState?.workflowStepHistories.findIndex(step => step.workflowActionName === RequirementWorkflowActions.WF_FUNDS_PROGRAMMED) >= 0;
    } else {
      return false;
    }
  }
}
