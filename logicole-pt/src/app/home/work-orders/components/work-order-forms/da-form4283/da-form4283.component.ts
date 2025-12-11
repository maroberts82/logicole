import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrder} from '../../../models/work-order.model';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {DaForm4283Form} from '../../../models/da-form-4283-form.model';
import {LcHtmlReportService} from '../../../../../common-components/lc-html-report/services/lc-html-report.service';
import {TextOverflow} from '../../../../../common-components/lc-html-report/model/lc-report-text-overflow.model';

type WorkOrderDaForm4283Form = DaForm4283Form & {
  descriptionBase: string,
  remarksBase: string,
  overflowTextBlocks: string[]
};

@Component({
  selector: 'lc-da-form4283',
  templateUrl: './da-form4283.component.html',
  styleUrls: ['./da-form4283.component.scss']
})
export class DaForm4283Component implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input()
  public workOrders: WorkOrder[];

  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  public isLoadComplete: boolean;
  public reportData: WorkOrderDaForm4283Form[];

  public descriptionCharsPerLine: number = 175;
  public descriptionLineCount: number = 3;
  public remarksCharsPerLine: number = 175;
  public remarksLineCount: number = 2;

  public overflowCharsPerLine: number = 175;
  public overflowLineCount: number = 48;
  public overflowText: string = '';
  public overflowTextBlocks: string[] = [];

  constructor(private workOrdersApiService: WorkOrdersApiService,
              private htmlReportService: LcHtmlReportService) {
  }

  public ngOnInit() {

    const workOrderIds = [];
    this.workOrders.forEach(workOrder => workOrderIds.push(workOrder.id));

    this.workOrdersApiService.generateDaForm4283Form(workOrderIds)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadComplete = true)
      )
      .subscribe(reportData => {
      // doing the sort to maintain the original order.
      this.reportData = reportData
        .map(reportData => {

          const descriptionTextOverflow: TextOverflow = this.htmlReportService.determineOverflowText(reportData.descriptionAndJustification, this.descriptionCharsPerLine, this.descriptionLineCount);
          const remarksTextOverflow: TextOverflow = this.htmlReportService.determineOverflowText(reportData.remarks, this.remarksCharsPerLine, this.remarksLineCount);

          if (descriptionTextOverflow.overflowText?.trim()?.length || 0 > 0) {
            this.overflowText = ('<strong>Continuation of Description</strong>\n' + descriptionTextOverflow.overflowText.trim());
          }

          if (remarksTextOverflow.overflowText?.trim()?.length || 0 > 0) {
            if (this.overflowText.length > 0) {
              this.overflowText += '\n\n';
            }
            this.overflowText += ('<strong>Continuation of Remarks</strong>\n' + remarksTextOverflow.overflowText.trim());
          }

          while ((this.overflowText?.length || 0) > 0) {
            const textOverflowBlock: TextOverflow = this.htmlReportService.determineOverflowText(this.overflowText, this.overflowCharsPerLine, this.overflowLineCount);
            this.overflowText = textOverflowBlock.overflowText.trim();
            this.overflowTextBlocks.push(textOverflowBlock.text + ((this.overflowText?.length || 0) > 0 ? '... [CONTINUED]' : ''));
          }

          return ({
            ...reportData,
            descriptionBase: descriptionTextOverflow.text,
            remarksBase: remarksTextOverflow.text,
            overflowTextBlocks: this.overflowTextBlocks
          });
        })
        .sort(function (a, b) {
          const index1 = workOrderIds.indexOf(a);
          const index2 = workOrderIds.indexOf(b);
          return (index1 > -1 ? index1 : Infinity) - (index2 > -1 ? index2 : Infinity);
        });
        this.loadForm();
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadForm(): void {
    this.loadComplete.emit(true);
    this.toggleClassificationPane();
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
