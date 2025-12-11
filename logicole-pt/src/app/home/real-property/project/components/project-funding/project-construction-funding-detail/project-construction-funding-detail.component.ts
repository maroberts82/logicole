import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {Project} from '../../../models/project.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ProjectService} from '../../../../services/project.service';
import {ProjectConstructionFundDetail} from '../../../models/project-construction-fund-detail.model';

@Component({
  selector: 'lc-construction-funding-detail',
  templateUrl: './project-construction-funding-detail.component.html'
})
export class ProjectConstructionFundingDetailComponent implements OnInit, OnChanges {

  @Input() public project: Project;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingData: boolean = true;
  public contractDetailsCollapsed: boolean = false;

  public constructionDetails: ProjectConstructionFundDetail[] = [];
  public totalCommittedAmount: number = 0;
  public totalAvailableAmount: number = 0;

  constructor(private projectService: ProjectService) { }

  public ngOnInit(): void {
    this.initData();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.project && !changes.project.firstChange) {
      this.initData();
    }
  }

  public initData() {
    this.totalCommittedAmount = 0;
    this.totalAvailableAmount = 0;
    this.projectService.getConstructionFundingDetails(this.project.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingData = false)
      )
      .subscribe(constructionFundingDetails => {
        this.constructionDetails = constructionFundingDetails
          .map(detail => new ProjectConstructionFundDetail(detail))
          .reduce((result: ProjectConstructionFundDetail[], current) => {
            const i = result.findIndex(detail =>
              detail.fiscalYear === current.fiscalYear
              && detail.funding?.projectFundingNodeRef?.name === current.funding?.projectFundingNodeRef?.name
              && detail.funding?.expenseFundingNodeRef?.name === current.funding?.expenseFundingNodeRef?.name
              && detail.funding?.commodityCodeRef?.name === current.funding?.commodityCodeRef?.name
              && detail.organizationCodeRef?.code === current.organizationCodeRef?.code
            )
            if (i < 0) {
              result.push(current);
            } else {
              result[i].committedAmount += current.committedAmount;
            }
            return result;
            }, []
          )
          .map(fund => {
            fund.availableAmount = (fund.committedAmount || 0) - (fund.obligatedAmount || 0);
            this.totalCommittedAmount += (fund.committedAmount || 0);
            this.totalAvailableAmount += (fund.availableAmount || 0);
            return fund;
          })
          .sort((a, b) => {
            return a.fiscalYear.localeCompare(b.fiscalYear)
              || a.funding.projectFundingNodeRef?.name.localeCompare(b.funding.projectFundingNodeRef?.name)
              || a.funding.expenseFundingNodeRef?.name.localeCompare(b.funding.expenseFundingNodeRef?.name)
              || a.funding.commodityCodeRef?.name.localeCompare(b.funding.commodityCodeRef?.name)
              || a.organizationCodeRef?.code.localeCompare(b.organizationCodeRef?.code);
          });
      });
  }
}
