import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {RPProjectBusinessEvent} from '../../../../models/real-property-models/rp-project-business-event.model';
import {Project} from '../../../../../../real-property/project/models/project.model';
import {ProjectService} from '../../../../../../real-property/services/project.service';
import {takeUntil} from 'rxjs/operators';
import {ProjectContract} from '../../../../../../real-property/project/models/project-contract.model';
import {ProjectMilestone} from '../../../../../../real-property/project/models/project-milestone.model';
import {ContentConstants, RouteConstants} from '@lc-constants/*';
import {DatePipe} from '@angular/common';
import {ProjectSummary} from '../../../../../../real-property/project/models/project-summary.model';
import {StateNavigationService} from '../../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-project-business-event-details',
  templateUrl: './project-business-event-details.component.html'
})
export class ProjectBusinessEventDetailsComponent implements OnInit, OnDestroy {

  @Input() public rpProjectBusinessEvent: RPProjectBusinessEvent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public project: Project;
  public facilityList: string[] = [];
  public projectTypeList: string[] = [];
  public projectCodeList: string[] = [];
  public contract: ProjectContract;
  public lastCompletedMilestone: ProjectMilestone;

  constructor(private projectService: ProjectService,
              private datePipe: DatePipe,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.getProject();
  }

  public getProject() {
    if (this.rpProjectBusinessEvent?.realPropertyProjectRef?.id) {
      this.projectService.getProjectById(this.rpProjectBusinessEvent.realPropertyProjectRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(project => {
          this.project = new Project(project);
          this.facilityList = this.project.facilityRefList.map(facilityRef => facilityRef.facilityNumber + ' - ' + facilityRef.name)
          this.projectTypeList = this.project.projectClassification?.typeRefList?.map(typeRef => typeRef.type);
          this.projectCodeList = this.project.projectClassification?.codeRefList?.map(codeRef => codeRef.code + ' - ' + codeRef.description)
          this.contract = this.project.projectContractList?.find(contract => contract.contractType === this.rpProjectBusinessEvent.realPropertyProjectFund.contractType);

          if (this.project.milestoneList) {
            const completedMilestones: ProjectMilestone[] = this.project.milestoneList
              .filter(milestone => milestone.actualCompletionDate !== null)
              .sort((a, b) => {
                return (this.datePipe.transform(b.actualCompletionDate, ContentConstants.FORMAT_DATE) || '')
                  .localeCompare((this.datePipe.transform(a.actualCompletionDate, ContentConstants.FORMAT_DATE) || ''));
              });
            if ((completedMilestones?.length || 0) > 0) {
              this.lastCompletedMilestone = completedMilestones[0];
            }
          }
        });
    }
  }

  public goToProject(projectId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {
      id: projectId
    });
  }


  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
