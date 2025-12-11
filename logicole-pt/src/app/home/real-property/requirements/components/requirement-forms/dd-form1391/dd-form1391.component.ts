import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {RequirementsService} from '../../../../services/requirements.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {DdForm1391Form} from '../../../models/dd-form-1391-form.model';
import {LcHtmlReportService} from '../../../../../../common-components/lc-html-report/services/lc-html-report.service';

@Component({
  selector: 'lc-dd-form1391',
  templateUrl: './dd-form1391.component.html',
  styleUrls: ['./dd-form1391.component.scss']
})
export class DdForm1391Component implements OnInit, OnDestroy {
  @Input() public requirementIds: string[] = [];
  @Output() public isCanceled = new EventEmitter<boolean>();

  public isLoadComplete: boolean;
  public reportData: DdForm1391Form[];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private requirementsService: RequirementsService,
              public navigationService: StateNavigationService,
              private reportService: LcHtmlReportService) {
  }

  public ngOnInit() {
    const requirementIds = this.requirementIds;
    this.requirementsService.generateDdForm1391Form(requirementIds)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadComplete = true)
      )
      .subscribe(reportData => {
        // doing the sort to maintain the original order.
        this.reportData = reportData.sort(function(a, b){
          const index1 = requirementIds.indexOf(a.id);
          const index2 = requirementIds.indexOf(b.id);
          return (index1 > -1 ? index1 : Infinity) - (index2 > -1 ? index2 : Infinity);
        });

        for (const item of this.reportData) {
          if (item.projectTitle) {
            item.projectTitleNumberOfLines = Math.ceil((item.projectTitle.length / (this.reportService.MAX_CHARACTERS_PER_LINE / 2)) + 1);
          }
        }

        this.loadForm();
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadForm(): void {
    this.toggleClassificationPane();
  }

  public counter(i: number) {
    return new Array(i);
  }

  private toggleClassificationPane(): void {
    // This is only being done to not print the classification pane
    // in order to allow for the NAVFAC-9 form to look exactly like the original
    const classificationPane = document.querySelector('.classificationPane');

    if (classificationPane) {
      document.querySelector('.classificationPane').classList.toggle('print');
      document.querySelector('.classificationPane').classList.toggle('no-print');
    }
  }
}
