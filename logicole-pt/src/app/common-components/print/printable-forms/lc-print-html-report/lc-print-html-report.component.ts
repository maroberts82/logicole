import {
  AfterContentInit,
  AfterViewInit,
  ChangeDetectionStrategy, ChangeDetectorRef,
  Component,
  ContentChildren,
  OnInit, QueryList
} from '@angular/core';
import {LcPrintHtmlReportSectionComponent} from './lc-print-html-report-section/lc-print-html-report-section.component';
import {LcPrintHtmlReportHeaderComponent} from './lc-print-html-report-header/lc-print-html-report-header.component';
import {LcPrintHtmlReportFooterComponent} from './lc-print-html-report-footer/lc-print-html-report-footer.component';
import {LcPrintHtmlReportPage} from './models/lc-print-html-report-page.model';
import {LcPrintHtmlReportService} from './services/lc-print-html-report.service';

@Component({
  selector: 'lc-print-html-report',
  templateUrl: './lc-print-html-report.component.html',
  styleUrls: ['./lc-print-html-report.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LcPrintHtmlReportComponent implements AfterContentInit, AfterViewInit {
  @ContentChildren(LcPrintHtmlReportSectionComponent, {descendants: true})
  public sections: QueryList<LcPrintHtmlReportSectionComponent>;
  @ContentChildren(LcPrintHtmlReportHeaderComponent, {descendants: true})
  public header: QueryList<LcPrintHtmlReportHeaderComponent>;
  @ContentChildren(LcPrintHtmlReportFooterComponent, {descendants: true})
  public footer: QueryList<LcPrintHtmlReportFooterComponent>;

  public pages: LcPrintHtmlReportPage[];
  public isLoadComplete: boolean = false;

  constructor(private htmlReportService: LcPrintHtmlReportService,
              private changeDetectorRef: ChangeDetectorRef) {
  }

  public ngAfterViewInit(): void {
    this.changeDetectorRef.detectChanges();
  }

  public ngAfterContentInit(): void {
    this.loadReport();
    this.changeDetectorRef.detectChanges();
  }

  public loadReport(): void {
    this.createPages();
    this.isLoadComplete = true;
  }

  public createPages(): void {
    this.pages = [];
    this.startNewPage();

    for (let i = 0; i < this.sections.toArray().length; i++) {
      const reportSection = this.sections.toArray()[i];
      this.addSection(reportSection);
    }

    this.removeEmptyPages();
  }

  private removeEmptyPages(): void {
    const finalPages: LcPrintHtmlReportPage[] = [];

    for (const page of this.pages) {
      if (page.sections != null && page.sections.length > 0) {
        finalPages.push(page);
      }
    }

    this.pages = finalPages;
  }

  public addSection(reportSection: LcPrintHtmlReportSectionComponent): void {
    let isComplete: boolean = false;

    while (!isComplete) {
      const page: LcPrintHtmlReportPage = this.pages[this.pages.length - 1];
      isComplete = reportSection.addToPage(page);

      if (page.height - page.usedHeight < this.htmlReportService.LINE_HEIGHT) {
        this.startNewPage();
      }
    }
  }

  public startNewPage(): void {
    const newPage = new LcPrintHtmlReportPage();

    if (this.header && this.header.toArray().length > 0) {
      newPage.header = this.header.toArray()[0];
      newPage.header.pageNumber = this.htmlReportService.getNextPageNumber();
      newPage.pageNumber = newPage.header.pageNumber;
      newPage.header.isContinued = newPage.pageNumber > 1;
      newPage.usedHeight += newPage.header.getHeight();
      newPage.isContinued = this.pages.length > 0;
    }

    if (this.footer && this.footer.toArray().length > 0) {
      newPage.footer = this.footer.toArray()[0];
      newPage.usedHeight += newPage.footer.getHeight();
    }

    newPage.height = this.htmlReportService.MAX_HEIGHT;
    this.pages.push(newPage);
  }
}
