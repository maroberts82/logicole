import {
  AfterContentInit,
  AfterViewInit,
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  ContentChildren,
  Input,
  Optional,
  QueryList
} from '@angular/core';
import {LcHtmlReportSectionComponent} from './lc-html-report-section/lc-html-report-section.component';
import {LcHtmlReportHeaderComponent} from './lc-html-report-header/lc-html-report-header.component';
import {LcHtmlReportService} from './services/lc-html-report.service';
import {LcReportPage} from './model/lc-report-page.model';
import {LcHtmlReportFooterComponent} from './lc-html-report-footer/lc-html-report-footer.component';
import {LcHtmlReportPrintComponent} from './lc-html-report-print/lc-html-report-print.component';

@Component({
  selector: 'lc-html-report',
  templateUrl: './lc-html-report.component.html',
  styleUrls: ['./lc-html-report.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LcHtmlReportComponent implements AfterContentInit, AfterViewInit {
  @Input()
  public fontSize: number;
  @Input()
  public resetPageNumber: boolean;

  @ContentChildren(LcHtmlReportSectionComponent, {descendants: true})
  public sections: QueryList<LcHtmlReportSectionComponent>;
  @ContentChildren(LcHtmlReportHeaderComponent, {descendants: true})
  public header: QueryList<LcHtmlReportHeaderComponent>;
  @ContentChildren(LcHtmlReportFooterComponent, {descendants: true})
  public footer: QueryList<LcHtmlReportFooterComponent>;

  public pages: LcReportPage[];
  public isLoadComplete: boolean = false;

  constructor(private htmlReportService: LcHtmlReportService,
              private changeDetectorRef: ChangeDetectorRef,
              @Optional() private htmlReportPrintComponent: LcHtmlReportPrintComponent) {
  }

  public ngAfterViewInit(): void {
    this.changeDetectorRef.detectChanges();
  }

  public ngAfterContentInit(): void {
    this.loadReport();
    this.changeDetectorRef.detectChanges();
  }

  public loadReport(): void {
    if (this.resetPageNumber) {
      this.htmlReportService.resetPageNumbers();
    }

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
    this.updatePageCount();
  }

  private removeEmptyPages(): void {
    const finalPages: LcReportPage[] = [];

    for (const page of this.pages) {
      if (page.sections != null && page.sections.length > 0) {
        finalPages.push(page);
      }
    }

    this.pages = finalPages;
  }

  private updatePageCount() {
    for (const page of this.pages) {
      page.pageCount = this.pages.length;
    }
  }

  public addSection(reportSection: LcHtmlReportSectionComponent): void {
    let isComplete: boolean = false;

    while (!isComplete) {
      const page: LcReportPage = this.pages[this.pages.length - 1];
      isComplete = reportSection.addToPage(page);
      if (page.height - page.usedHeight < this.htmlReportService.LINE_HEIGHT) {
        this.startNewPage();
      }
    }
  }

  public startNewPage(): void {
    const newPage = new LcReportPage();
    newPage.pageNumber = this.htmlReportService.getNextPageNumber();

    if (this.header && this.header.toArray().length > 0) {
      newPage.header = this.header.toArray()[0];
      newPage.header.pageNumber = newPage.pageNumber;
      newPage.header.isContinued = newPage.pageNumber > 1;
      newPage.usedHeight += newPage.header.getHeight();
      newPage.isContinued = this.pages.length > 0;
    }

    if (this.footer && this.footer.toArray().length > 0) {
      newPage.footer = this.footer.toArray()[0];
      newPage.usedHeight += newPage.footer.getHeight();
    }

    if (this.htmlReportPrintComponent && this.htmlReportPrintComponent.landscape) {
      newPage.height = this.htmlReportService.MAX_LANDSCAPE_HEIGHT;
    } else {
      newPage.height = this.htmlReportService.MAX_HEIGHT;
    }

    if (this.fontSize) {
      newPage.fontSize = this.fontSize;
    }

    this.pages.push(newPage);
  }
}
