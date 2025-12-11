import {LcHtmlReportSectionComponent} from '../../../common-components/lc-html-report/lc-html-report-section/lc-html-report-section.component';
import {LcHtmlReportHeaderComponent} from '../../../common-components/lc-html-report/lc-html-report-header/lc-html-report-header.component';
import {LcHtmlReportFooterComponent} from '../../../common-components/lc-html-report/lc-html-report-footer/lc-html-report-footer.component';

export class LcReportPage {
  public height: number = 0;
  public usedHeight: number = 0;
  public pageNumber: number;
  public pageCount: number;
  public isContinued: boolean;
  public fontSize: number;

  public header: LcHtmlReportHeaderComponent;
  public footer: LcHtmlReportFooterComponent;
  public sections: LcHtmlReportSectionComponent[] = [];
}
