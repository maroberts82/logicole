import {LcHtmlReportCellComponent} from '../../../common-components/lc-html-report/lc-html-report-cell/lc-html-report-cell.component';

export class LcReportRow {
  public maxHeight: number = 0;
  public isComplete: boolean;
  public isHeader: boolean;
  public cells: LcHtmlReportCellComponent[] = [];
}
