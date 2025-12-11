import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {RequirementsService} from '../../../services/requirements.service';
import {Requirement} from '../../models/requirement.model';
import {Journal} from '../../../../../models/journal.model';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {WorkflowStepName} from '../../../../work-orders/constants/workflow-step-name.enum';

@Component({
  selector: 'lc-requirement-journals',
  templateUrl: './requirement-journals.component.html'
})
export class RequirementJournalsComponent implements OnDestroy, OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean;

  constructor(public requirementsService: RequirementsService, private permissionService: PermissionService) { }

  public ngOnInit(): void {
    if ( this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ADD_JOURNAL)) {
      this.isEditable = true;
    }
    if (this.requirement.workflowState && this.requirement.workflowState.currentStep && this.requirement.workflowState.currentStep.name === WorkflowStepName.CLOSED ) {
      this.isEditable = false;
    }
  }

  public onSaveCallback(journalToSave: Journal) {
    this.requirementsService.saveRequirementJournal(this.requirement.id, journalToSave, this.destroy$)
      .subscribe(requirement => {
        this.requirement = requirement;
      });
  }

  public onRemoveCallback(journalToBeDeleted: Journal) {
    this.requirementsService.deleteRequirementJournal(this.requirement.id, journalToBeDeleted.journalId, this.destroy$)
      .subscribe(requirement => {
        this.requirement = requirement;
        if (!this.requirement.journals) {
          this.requirement.journals = [];
        }
      });
  }

  public onRefreshCallback() {
    this.requirementsService.getRequirementJournals(this.requirement.id, this.destroy$)
      .subscribe(journals => {
        this.requirement.journals = journals;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
