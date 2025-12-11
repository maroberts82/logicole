import {
  AfterContentInit,
  AfterViewInit,
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  ContentChildren,
  Input,
  OnInit,
  QueryList,
  TemplateRef,
  ViewChild
} from '@angular/core';
import {LcPrintHtmlReportCellComponent} from '../lc-print-html-report-cell/lc-print-html-report-cell.component';
import {LcPrintHtmlReportPage} from '../models/lc-print-html-report-page.model';
import {LcPrintHtmlReportRow} from '../models/lc-print-html-report-row.model';
import {LcPrintHtmlReportService} from '../services/lc-print-html-report.service';

@Component({
  selector: 'lc-print-html-report-section',
  templateUrl: './lc-print-html-report-section.component.html',
  styleUrls: ['./lc-print-html-report-section.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LcPrintHtmlReportSectionComponent implements OnInit, AfterContentInit, AfterViewInit {
  @Input()
  public weightPerRow: number = 12;
  @Input()
  public isKeepTogether: boolean = true;
  @Input()
  public border: boolean = false;

  @ViewChild(TemplateRef, {static: false})
  public template;
  @ContentChildren(LcPrintHtmlReportCellComponent, {descendants: true})
  public cells: QueryList<LcPrintHtmlReportCellComponent>;

  public isComplete: boolean;
  public headerRows: LcPrintHtmlReportRow[];
  public contentRows: LcPrintHtmlReportRow[];
  public pageRows: Map<number, LcPrintHtmlReportRow[]>;

  constructor(private htmlReportService: LcPrintHtmlReportService,
              private changeDetectorRef: ChangeDetectorRef) {
  }

  public ngOnInit() {
  }

  public ngAfterContentInit(): void {
    this.createRows();
  }

  public ngAfterViewInit(): void {
    this.changeDetectorRef.detectChanges();
  }

  private createRows(): void {
    let totalCellWeight: number = 0;
    this.contentRows = [];
    this.headerRows = [];
    this.pageRows = new Map();
    let contentRow = true;
    const reportRows: LcPrintHtmlReportRow[] = [];
    reportRows.push(new LcPrintHtmlReportRow());

    for (const cell of this.cells.toArray()) {
      contentRow = !cell.header && contentRow;

      if (totalCellWeight >= this.weightPerRow) {
        reportRows.push(new LcPrintHtmlReportRow());
        totalCellWeight = 0;
        contentRow = true;
      }

      cell.calculateNumberOfLines(this.weightPerRow);
      reportRows[reportRows.length - 1].isHeader = !contentRow;
      reportRows[reportRows.length - 1].cells.push(cell);
      totalCellWeight += 1 * cell.weight;
    }

    for (const row of reportRows) {
      if (row.isHeader) {
        this.headerRows.push(row);
      } else {
        this.contentRows.push(row);
      }
    }
  }

  private updateHeight(): void {
    for (const row of this.headerRows) {
      this.updateRowHeight(row);
    }

    for (const row of this.contentRows) {
      this.updateRowHeight(row);
    }
  }

  private updateRowHeight(row: LcPrintHtmlReportRow): void {
    row.maxHeight = 0;

    for (const cell of row.cells) {
      row.maxHeight = cell.getHeight() > row.maxHeight ? cell.getHeight() : row.maxHeight;
    }

    row.maxHeight = row.maxHeight === 0 ? this.htmlReportService.calculateHeightOfRows(1) : row.maxHeight;
  }

  public checkIfComplete(): boolean {
    let isComplete: boolean = true;

    for (const row of this.contentRows) {
      for (const cell of row.cells) {
        isComplete = isComplete && cell.isComplete;
      }
    }

    return isComplete;
  }

  private calculateSectionHeight(): number {
    let sectionHeight: number = 0;
    sectionHeight += 1 * this.calculateRowGroupHeight(this.headerRows);
    sectionHeight += 1 * this.calculateRowGroupHeight(this.contentRows, true);
    return sectionHeight;
  }

  private calculateRowGroupHeight(rowGroup: LcPrintHtmlReportRow[], isCompleteCheck?: boolean): number {
    let groupHeight: number = 0;

    for (const row of rowGroup) {
      if (!isCompleteCheck || !row.isComplete) {
        groupHeight += 1 * row.maxHeight + this.htmlReportService.BORDER_HEIGHT + this.htmlReportService.PADDING_HEIGHT;
      }
    }

    return groupHeight;
  }

  private calculateContentHeightForPage(remainingPageHeight: number): number {
    let contentHeight: number = 0;

    for (const row of this.contentRows) {
      if (!row.isComplete) {
        contentHeight = (1 * row.maxHeight + contentHeight <= remainingPageHeight) ? 1 * row.maxHeight + contentHeight : remainingPageHeight;
      }

      if (contentHeight >= remainingPageHeight) {
        break;
      }
    }

    return contentHeight;
  }

  public addToPage(page: LcPrintHtmlReportPage): boolean {
    this.updateHeight();
    const sectionHeight: number = this.calculateSectionHeight();
    const remainingPageHeight: number = page.height - page.usedHeight;

    this.startNewPageOnPageChange(page);

    if (sectionHeight < remainingPageHeight) {
      this.addAllToPage(page);
    } else if (this.isKeepTogether && sectionHeight >= remainingPageHeight) {
      this.endPage(page);
    } else {
      this.addFitToPage(page);
    }

    this.isComplete = this.checkIfComplete();
    page.sections.push(this);
    return this.isComplete;
  }

  private startNewPageOnPageChange(page: LcPrintHtmlReportPage): void {
    if (!this.pageRows.has(page.pageNumber)) {
      this.pageRows[page.pageNumber] = [];
    }
  }

  private endPage(page: LcPrintHtmlReportPage): void {
    page.usedHeight = page.height;
  }

  private addAllToPage(page: LcPrintHtmlReportPage): void {
    this.addHeader(page);
    this.addContent(page);
  }

  private addFitToPage(page: LcPrintHtmlReportPage): void {
    const remainingPageHeight: number = page.height - page.usedHeight;
    const heightOfHeader: number = this.calculateRowGroupHeight(this.headerRows);
    const heightOfContent: number = this.calculateContentHeightForPage(remainingPageHeight - heightOfHeader);

    if (heightOfContent > 0 && heightOfHeader + heightOfContent <= remainingPageHeight) {
      this.addHeader(page);
      this.addContent(page);
    } else {
      this.endPage(page);
    }
  }

  private addHeader(page: LcPrintHtmlReportPage): void {
    for (const row of this.headerRows) {
      this.pageRows[page.pageNumber].push(row);

      for (const cell of row.cells) {
        cell.addToPage(page);
      }

      page.usedHeight += row.maxHeight + this.htmlReportService.BORDER_HEIGHT + this.htmlReportService.PADDING_HEIGHT;
    }
  }

  private addContent(page: LcPrintHtmlReportPage): void {
    for (const row of this.contentRows) {
      if (!row.isComplete) {
        let rowUsedHeight: number = 0;

        for (const cell of row.cells) {
          if (cell.willFitOnPage(page)) {
            const cellUsedHeight = cell.addToPage(page);
            rowUsedHeight = cellUsedHeight > rowUsedHeight ? cellUsedHeight : rowUsedHeight;
          } else {
            this.endPage(page);
            return;
          }
        }

        this.pageRows[page.pageNumber].push(row);
        this.checkIfRowComplete(row);
        page.usedHeight += rowUsedHeight * 1 + this.htmlReportService.BORDER_HEIGHT + this.htmlReportService.PADDING_HEIGHT;
      }
    }
  }

  private checkIfRowComplete(row: LcPrintHtmlReportRow): void {
    let complete: boolean = true;

    for (const cell of row.cells) {
      complete = complete && cell.isComplete;
    }

    row.isComplete = complete;
  }
}
