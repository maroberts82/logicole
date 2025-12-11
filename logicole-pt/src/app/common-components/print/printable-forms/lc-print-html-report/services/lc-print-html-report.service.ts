import {Injectable} from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class LcPrintHtmlReportService {
  public readonly MAX_HEIGHT = 1215;
  public readonly BORDER_HEIGHT = 2;
  public readonly PADDING_HEIGHT = 10;
  public readonly LINE_HEIGHT = 13.5;
  public readonly TABLE_ROW_HEIGHT = this.LINE_HEIGHT + this.PADDING_HEIGHT + this.BORDER_HEIGHT;
  public readonly MAX_CHARACTERS_PER_LINE = 142;
  private pageNumber: number;

  constructor() {
  }

  public calculateHeightOfRows(numberOfRows: number): number {
    return numberOfRows * this.TABLE_ROW_HEIGHT;
  }

  public calculateHeightOfLines(numberOfLines: number): number {
    return numberOfLines * this.LINE_HEIGHT;
  }

  public getNextPageNumber(): number {
    return this.pageNumber++;
  }

  public resetPageNumbers(): void {
    this.pageNumber = 1;
  }

  public createListOfMultiLineTextLines(text: string, charactersPerLine?: number): string[] {
    const textLines: string[] = [];
    let remainingDescription = '' + text;
    let maxCharactersPerLine = this.MAX_CHARACTERS_PER_LINE;

    if (charactersPerLine) {
      maxCharactersPerLine = charactersPerLine;
    }

    while (remainingDescription.length > 0) {
      const textLine = remainingDescription.substr(0, maxCharactersPerLine);
      const lineBreaks = textLine.split(/\r\n|\r|\n/);

      if (lineBreaks && lineBreaks.length > 0) {
        lineBreaks.forEach(lineBreak => {
          textLines.push(lineBreak + '\n');
        });

        const lastLine = textLines[textLines.length - 1];
        textLines[textLines.length - 1] = lastLine.substr(0, lastLine.length - 1);
      }

      remainingDescription = remainingDescription.replace(textLine, '');
    }

    return textLines;
  }
}
