import {LcPrintHtmlReportCellComponent} from '../lc-print-html-report-cell/lc-print-html-report-cell.component';

export class LcPrintHtmlReportRow {
  public maxHeight: number = 0;
  public isComplete: boolean;
  public isHeader: boolean;
  public cells: LcPrintHtmlReportCellComponent[] = [];
}
