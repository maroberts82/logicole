import {LcPrintHtmlReportHeaderComponent} from '../lc-print-html-report-header/lc-print-html-report-header.component';
import {LcPrintHtmlReportFooterComponent} from '../lc-print-html-report-footer/lc-print-html-report-footer.component';
import {LcPrintHtmlReportSectionComponent} from '../lc-print-html-report-section/lc-print-html-report-section.component';

export class LcPrintHtmlReportPage {
  public height: number = 0;
  public usedHeight: number = 0;
  public pageNumber: number;
  public isContinued: boolean;

  public header: LcPrintHtmlReportHeaderComponent;
  public footer: LcPrintHtmlReportFooterComponent;
  public sections: LcPrintHtmlReportSectionComponent[] = [];
}
