import {AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnInit, Optional, ViewChild} from '@angular/core';
import {LcHtmlReportService} from '../services/lc-html-report.service';
import {LcReportPage} from '../model/lc-report-page.model';
import {LcHtmlReportPrintComponent} from '../lc-html-report-print/lc-html-report-print.component';

@Component({
  selector: 'lc-html-report-cell',
  templateUrl: './lc-html-report-cell.component.html',
  styleUrls: ['./lc-html-report-cell.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LcHtmlReportCellComponent implements OnInit, AfterViewInit {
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
  public borderWidth: string = '1px';
  @Input()
  public wrapText: boolean = true;
  @Input()
  public height: number;
  @Input()
  public padding: boolean = true;

  @ViewChild('cellTemplate')
  public template;
  public isComplete: boolean = false;
  public remainingHeight: number;
  public lines: string[];
  public pageValues: Map<number, string>;
  public classNames: string;
  public styles = {};
  public isCalculationCompleted: boolean;

  constructor(private htmlReportService: LcHtmlReportService,
              private changeDetectorRef: ChangeDetectorRef,
              @Optional() private htmlReportPrintComponent: LcHtmlReportPrintComponent) {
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

    if (this.borderWidth) {
      this.styles['border-width'] = this.borderWidth;
    }
  }

  public calculateNumberOfLines(weightPerRow: number): void {
    if (!this.isCalculationCompleted) {
      if (this.value) {
        const charactersPerLine: number = (this.weight / weightPerRow) * this.htmlReportService.MAX_CHARACTERS_PER_LINE;
        this.lines = this.htmlReportService.createListOfMultiLineTextLines(this.value, charactersPerLine, this.htmlReportPrintComponent.landscape);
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

  public addToPage(page: LcReportPage): number {
    let usedHeight: number = 0;

    if (this.lines && this.lines.length > 0) {
      usedHeight = this.addLines(page);
    } else {
      usedHeight = this.addCell();
    }

    return usedHeight;
  }

  public willFitOnPage(page: LcReportPage): boolean {
    const availableHeight: number = page.height * 1 - page.usedHeight * 1;
    return (this.isKeepTogether && this.remainingHeight <= availableHeight) || !this.isKeepTogether;
  }

  public determineHeightToAdd(page: LcReportPage): number {
    const availableHeight: number = page.height * 1 - page.usedHeight * 1;
    return this.remainingHeight < availableHeight ? this.remainingHeight : availableHeight;
  }

  private addLines(page: LcReportPage): number {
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
