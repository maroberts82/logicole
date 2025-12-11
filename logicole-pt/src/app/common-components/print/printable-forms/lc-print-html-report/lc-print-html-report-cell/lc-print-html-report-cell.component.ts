import {AfterViewInit, ChangeDetectorRef, Component, Input, OnInit, ViewChild} from '@angular/core';
import {LcPrintHtmlReportPage} from '../models/lc-print-html-report-page.model';
import {LcPrintHtmlReportService} from '../services/lc-print-html-report.service';

@Component({
  selector: 'lc-print-html-report-cell',
  templateUrl: './lc-print-html-report-cell.component.html',
  styleUrls: ['./lc-print-html-report-cell.component.scss']
})
export class LcPrintHtmlReportCellComponent implements OnInit, AfterViewInit {
  @Input()
  public name: string;
  @Input()
  public weight: number;
  @Input()
  public fontSize: number;
  @Input()
  public label: boolean;
  @Input()
  public minHeight: number;
  @Input()
  public bold: boolean;
  @Input()
  public background: boolean;
  @Input()
  public align: string;
  @Input()
  public value: string;
  @Input()
  public isKeepTogether: boolean = true;
  @Input()
  public numberOfLines: number;
  @Input()
  public header: boolean;
  @Input()
  public border: boolean = true;
  @Input()
  public borderright: boolean = true;
  @Input()
  public borderleft: boolean = true;
  @Input()
  public borderbottom: boolean = true;
  @Input()
  public bordertop: boolean = true;
  @Input()
  public boldborderright: boolean = false;
  @Input()
  public boldborderbottom: boolean = false;
  @Input()
  public wrapText: boolean = true;
  @Input()
  public height: number;
  @Input()
  public padding: boolean = true;

  @ViewChild('cellTemplate', {static: false})
  public template;
  public isComplete: boolean = false;
  public remainingHeight: number;
  public lines: string[];
  public pageValues: Map<number, string>;
  public classNames: string;
  public styles = {};
  public isCalculationCompleted: boolean;

  constructor(private htmlReportService: LcPrintHtmlReportService,
              private changeDetectorRef: ChangeDetectorRef) {
    this.remainingHeight = 0;
    this.pageValues = new Map();
  }

  public ngOnInit(): void {
    this.createClassNames();
    this.createStyles();
  }

  public ngAfterViewInit(): void {
    this.changeDetectorRef.detectChanges();
  }

  private createClassNames(): void {
    this.classNames = '';

    if (this.label) {
      this.classNames += 'bold-style background-style ';
    } else if (this.bold) {
      this.classNames += 'bold-style ';
    } else if (this.background) {
      this.classNames += 'background-style ';
    }

    if (!this.border) {
      this.classNames += 'no-border ';
    }

    if (!this.borderright) {
      this.classNames += 'no-right-border ';
    }

    if (!this.borderleft) {
      this.classNames += 'no-left-border ';
    }

    if (!this.borderbottom) {
      this.classNames += 'no-bottom-border ';
    }

    if (!this.bordertop) {
      this.classNames += 'no-top-border ';
    }

    if (this.boldborderright) {
      this.classNames += 'bold-border-right ';
    }

    if (this.boldborderbottom) {
      this.classNames += 'bold-border-bottom ';
    }

    if (!this.wrapText) {
      this.classNames += 'no-text-wrap';
    }

    if (!this.padding) {
      this.classNames += 'no-padding ';
    }

    const alignStyles: string[] = this.align ? this.align.split(' ') : [];

    if (alignStyles && alignStyles.length > 0) {
      for (const alignStyle of alignStyles) {
        if (alignStyle === 'top' || alignStyle === 'bottom') {
          this.classNames += 'align-' + alignStyle + ' ';
        } else {
          this.classNames += 'text-' + alignStyle + ' ';
        }
      }
    }
  }

  private createStyles(): void {
    this.styles = {};

    if (this.minHeight) {
      this.styles['min-height'] = this.minHeight + 'px';
    }

    if (this.height) {
      this.styles['height'] = this.height + 'px';
      this.styles['overflow'] = 'hidden';
    }

    this.fontSize = this.fontSize ? this.fontSize : 13;

    if (this.fontSize) {
      this.styles['font-size'] = this.fontSize + 'px';
      this.styles['line-height'] = (1 * this.fontSize + 1) + 'px';
    }
  }

  public calculateNumberOfLines(weightPerRow: number): void {
    if (!this.isCalculationCompleted) {
      if (this.value) {
        const charactersPerLine: number = (this.weight / weightPerRow) * this.htmlReportService.MAX_CHARACTERS_PER_LINE;
        this.lines = this.htmlReportService.createListOfMultiLineTextLines(this.value, charactersPerLine);
      }

      this.calculateHeight();
      this.isCalculationCompleted = true;
    }
  }

  private calculateHeight(): void {
    let totalHeight: number = 0;

    if (this.lines && this.lines.length > 0) {
      totalHeight = this.htmlReportService.calculateHeightOfLines(this.lines.length);
    }

    if (this.numberOfLines) {
      totalHeight = this.htmlReportService.calculateHeightOfLines(this.numberOfLines);
    }

    if (this.minHeight > totalHeight) {
      totalHeight = this.minHeight;
    }

    if (this.height) {
      totalHeight = this.height;
    }

    this.remainingHeight = totalHeight;
  }

  public getHeight(): number {
    return this.remainingHeight;
  }

  public addToPage(page: LcPrintHtmlReportPage): number {
    let usedHeight: number = 0;

    if (this.lines && this.lines.length > 0) {
      usedHeight = this.addLines(page);
    } else {
      usedHeight = this.addCell();
    }

    return usedHeight;
  }

  public willFitOnPage(page: LcPrintHtmlReportPage): boolean {
    const availableHeight: number = page.height * 1 - page.usedHeight * 1;
    return (this.isKeepTogether && this.remainingHeight <= availableHeight) || !this.isKeepTogether;
  }

  public determineHeightToAdd(page: LcPrintHtmlReportPage): number {
    const availableHeight: number = page.height * 1 - page.usedHeight * 1;
    return this.remainingHeight < availableHeight ? this.remainingHeight : availableHeight;
  }

  private addLines(page: LcPrintHtmlReportPage): number {
    const heightToAdd: number = this.determineHeightToAdd(page);
    const linesToAdd = Math.ceil(heightToAdd / this.htmlReportService.LINE_HEIGHT);
    let linesForPage: string[];

    if (linesToAdd <= this.lines.length) {
      linesForPage = this.lines.splice(0, linesToAdd);
    } else {
      linesForPage = this.lines.splice(0, this.lines.length);
    }

    this.pageValues[page.pageNumber] = linesForPage.join('');
    this.value = this.pageValues[page.pageNumber];
    this.isComplete = this.lines.length <= 0;
    this.remainingHeight -= heightToAdd;

    return heightToAdd;
  }

  private addCell(): number {
    const usedHeight: number = this.remainingHeight;
    this.remainingHeight -= usedHeight;
    this.isComplete = true;
    return usedHeight;
  }
}
