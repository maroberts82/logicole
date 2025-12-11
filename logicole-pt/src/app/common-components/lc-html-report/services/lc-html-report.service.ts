import {Injectable} from '@angular/core';
import {TextOverflow} from '../model/lc-report-text-overflow.model';

@Injectable({
  providedIn: 'root'
})
export class LcHtmlReportService {
  public readonly MAX_HEIGHT = 1215;
  public readonly MAX_LANDSCAPE_HEIGHT = 775;
  public readonly BORDER_HEIGHT = 2;
  public readonly PADDING_HEIGHT = 10;
  public readonly LINE_HEIGHT = 13.5;
  public readonly TABLE_ROW_HEIGHT = this.LINE_HEIGHT + this.PADDING_HEIGHT + this.BORDER_HEIGHT;
  public readonly MAX_CHARACTERS_PER_LINE = 142;
  public readonly MAX_LANDSCAPE_CHARACTERS_PER_LINE = 200;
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

  public createListOfMultiLineTextLines(text: string, charactersPerLine?: number, landscape?: boolean): string[] {
    const textLines: string[] = [];
    let remainingDescription = '' + text;
    let maxCharactersPerLine = landscape ? this.MAX_LANDSCAPE_CHARACTERS_PER_LINE : this.MAX_CHARACTERS_PER_LINE;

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

  public determineOverflowText(text: string, numberOfCharsPerLine: number, numberOfLines: number): TextOverflow {
    const textOverflow: TextOverflow = {text: '', overflowText: ''};
    let lines: number = 1;
    let workingText: string = text.trim();

    while ((workingText?.length || 0) > 0 && lines <= numberOfLines) {
      if (workingText.substr(0, numberOfCharsPerLine).split(/\n/).length > 1) {
        textOverflow.text += workingText.split(/\n/)[0] + '\n';
        workingText = workingText.split(/\n/).slice(1).join('\n');
      } else {
        if ((workingText?.length || 0) <= numberOfCharsPerLine) {
          textOverflow.text += workingText;
          workingText = '';
        } else {
          const index = workingText.substr(0, numberOfCharsPerLine).lastIndexOf(' ');
          textOverflow.text += workingText.substr(0, index);
          workingText = workingText.substr(index);
        }
      }
      lines++;
    }

    if ((workingText?.length || 0) > 0) {
      textOverflow.overflowText = workingText.trim();
    }

    return textOverflow;
  }
}
