import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrder} from '../../../models/work-order.model';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {takeUntil} from 'rxjs/operators';
import {Navfac9WorkRequestForm} from '../../../models/navfac9-work-request-form.model';
import {LcHtmlReportService} from '../../../../../common-components/lc-html-report/services/lc-html-report.service';

@Component({
  selector: 'lc-navfac9-work-request-form',
  templateUrl: './navfac9-work-request-form.component.html',
  styleUrls: ['./navfac9-work-request-form.component.scss']
})
export class Navfac9WorkRequestFormComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrders: WorkOrder[];
  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  public isLoadComplete: boolean;
  public reportData: Navfac9WorkRequestForm[];

  constructor(private workOrdersApiService: WorkOrdersApiService,
              private htmlReportService: LcHtmlReportService) {
  }

  public ngOnInit(): void {
    const workOrderIds = [];
    this.workOrders.forEach(workOrder => workOrderIds.push(workOrder.id));

    this.workOrdersApiService.generateNavfac9WorkRequestForm(workOrderIds).pipe(
      takeUntil(this.destroy$)
    ).subscribe((reportData) => {
      this.reportData = reportData;
      this.loadForm();
    });

    this.toggleClassificationPane();
  }

  public ngOnDestroy(): void {
    this.toggleClassificationPane();
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadForm(): void {
    for (let i = 0; i < this.reportData.length; i++) {
      const reportItem: Navfac9WorkRequestForm = this.reportData[i];
      const descriptionLines: string[] = this.htmlReportService.createListOfMultiLineTextLines(reportItem.descriptionAndJustification);
      reportItem.isDescriptionContinued = descriptionLines.length > 5;
    }


    this.loadComplete.emit(true);
    this.isLoadComplete = true;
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
