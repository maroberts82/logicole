import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {DaForm4283Form} from '../../../models/da-form-4283-form.model';
import {RequirementsService} from '../../../../services/requirements.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LcHtmlReportService} from '../../../../../../common-components/lc-html-report/services/lc-html-report.service';
import {TextOverflow} from '../../../../../../common-components/lc-html-report/model/lc-report-text-overflow.model';

type RequirementDaForm4283Form = DaForm4283Form & {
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
  @Input() public requirementIds: string[] = [];
  @Output() public isCanceled = new EventEmitter<boolean>();

  public isLoadComplete: boolean;
  public reportData: RequirementDaForm4283Form[];

  public descriptionCharsPerLine: number = 175;
  public descriptionLineCount: number = 3;
  public remarksCharsPerLine: number = 175;
  public remarksLineCount: number = 2;

  public overflowCharsPerLine: number = 175;
  public overflowLineCount: number = 48;
  public overflowText: string = '';
  public overflowTextBlocks: string[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private requirementsService: RequirementsService,
              public navigationService: StateNavigationService,
              private htmlReportService: LcHtmlReportService) {
  }

  public ngOnInit() {
    const requirementIds = this.requirementIds;
    this.requirementsService.generateDaForm4283Form(requirementIds)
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
            const index1 = requirementIds.indexOf(a.id);
            const index2 = requirementIds.indexOf(b.id);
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
