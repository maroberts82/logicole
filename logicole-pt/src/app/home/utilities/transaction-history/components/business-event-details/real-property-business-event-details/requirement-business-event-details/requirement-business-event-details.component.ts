import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {Requirement} from '../../../../../../real-property/requirements/models/requirement.model';
import {RequirementsService} from '../../../../../../real-property/services/requirements.service';
import {RPRequirementBusinessEvent} from '../../../../models/real-property-models/rp-requirement-business-event.model';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-requirement-business-event-details',
  templateUrl: './requirement-business-event-details.component.html'
})
export class RequirementBusinessEventDetailsComponent implements OnInit, OnDestroy {

  @Input() public rpRequirementBusinessEvent: RPRequirementBusinessEvent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public requirement: Requirement;

  constructor(private requirementService: RequirementsService) {
  }

  public ngOnInit(): void {
    this.getRequirement();
  }

  private getRequirement() {
    if (this.rpRequirementBusinessEvent?.requirementRef?.id) {
      this.requirementService.getRequirementById(this.rpRequirementBusinessEvent.requirementRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(requirement => {
          this.requirement = new Requirement(requirement);
        });
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
