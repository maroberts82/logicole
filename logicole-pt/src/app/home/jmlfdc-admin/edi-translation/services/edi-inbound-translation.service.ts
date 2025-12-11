import { Injectable } from '@angular/core';
import {TranslationLineDiscrepancy} from '../models/translation-line-discrepancy.model';
import {LoggerService} from '@lc-logger-service';
import {EdiTranslationApiService} from './edi-translation-api.service';
import {NotificationService} from '@lc-services/*';
import {InboundTranslationResult} from '../models/inbound-translation-result.model';

@Injectable({
  providedIn: 'root'
})
export class EdiInboundTranslationService {

  public inTranslation: boolean = false;
  private comparisonCompleted = false;

  private readonly DOCUMENT_TYPE_511 = {value: '511', text: '511'};
  private readonly DOCUMENT_TYPE_517 = {value: '517', text: '517'};
  private readonly DOCUMENT_TYPE_527 = {value: '527', text: '527'};
  private readonly DOCUMENT_TYPE_824 = {value: '824', text: '824'};
  private readonly DOCUMENT_TYPE_846 = {value: '846', text: '846'};
  private readonly DOCUMENT_TYPE_855 = {value: '855', text: '855'};
  private readonly DOCUMENT_TYPE_856 = {value: '856', text: '856'};
  private readonly DOCUMENT_TYPE_861 = {value: '861', text: '861'};
  private readonly DOCUMENT_TYPE_864 = {value: '864', text: '864'};
  private readonly DOCUMENT_TYPE_865 = {value: '865', text: '865'};
  private readonly DOCUMENT_TYPE_870 = {value: '870', text: '870'};
  private readonly DOCUMENT_TYPE_945 = {value: '945', text: '945'};
  private readonly DOCUMENT_TYPE_997 = {value: '997', text: '997'};


  private readonly _documentTypes = [
    this.DOCUMENT_TYPE_511, this.DOCUMENT_TYPE_517, this.DOCUMENT_TYPE_527,
    this.DOCUMENT_TYPE_824, this.DOCUMENT_TYPE_846, this.DOCUMENT_TYPE_855,
    this.DOCUMENT_TYPE_856, this.DOCUMENT_TYPE_861, this.DOCUMENT_TYPE_864,
    this.DOCUMENT_TYPE_865, this.DOCUMENT_TYPE_870, this.DOCUMENT_TYPE_945,
    this.DOCUMENT_TYPE_997];

  public get documentTypes(): Array<any> {
    return this._documentTypes;
  }

  public documentType: string;
  public translationData: string;

  public translationResult: InboundTranslationResult;

  public expectedResult: string;

  public expectedTranslationSet: boolean = false;

  public discrepantResults: Array<TranslationLineDiscrepancy>;

  public formattedResult: boolean = false;

  public dataDisplay: string = '';

  private leftPad2: string = '  ';
  private leftPad4: string = '    ';

  public dmlssFormattedResult: string = '';



  constructor(private loggerService: LoggerService,
              private ediTranslationApiService: EdiTranslationApiService,
              private notificationService: NotificationService) {
    this.documentType = this.documentTypes[0].value;
  }

  public translateData() {
    if (this.documentType && this.translationData) {
      this.inTranslation = true;
      if (this.validateTranslationData(this.translationData, this.documentType)) {
        this.ediTranslationApiService.translateInboundDocument(this.documentType, this.translationData)
          .subscribe(translation => {
              this.translationResult = translation;
              this.formatDmlssStyleResults(this.translationResult.dmlssStyleResults);

            this.inTranslation = false;
              this.convertDataToString();
            }, error1 => {
              this.loggerService.debug(`error is: ${JSON.stringify(error1)}`);
              this.inTranslation = false;
            }
          );
      } else {
        this.notificationService.warningMsg('The document type does not appear in the selected before image');
        this.inTranslation = false;
      }

    } else {
      this.notificationService.errorMsg('Please select a document type and paste translation data to the text area');
    }
  }

  private formatDmlssStyleResults(dmlssStyleResults: Array<string>) {

    const length = dmlssStyleResults.length;
    for (let i = 0; i < length; i++) {
      this.dmlssFormattedResult += dmlssStyleResults[i] + '\n';
    }

  }

  public clearTranslation() {
    this.translationData = null;
    this.translationResult = null;
    this.discrepantResults = new Array<TranslationLineDiscrepancy>();
    this.expectedTranslationSet = false;
    this.expectedResult = null;
    this.dmlssFormattedResult = '';
    this.dataDisplay = '';
    this.comparisonCompleted = false;
    this.formattedResult = false;
  }

  public clearExpected() {
    this.expectedResult = null;
    this.expectedTranslationSet = false;
    this.discrepantResults = new Array<TranslationLineDiscrepancy>();
    this.comparisonCompleted = false;

  }

  private validateTranslationData(inputData: string, documentType: string): boolean {
    let doesTranslationMatchDocumentType = false;
    const stValue = 'ST';
    if (inputData && inputData.length > 0 && inputData.indexOf(stValue) > 0) {
      const stStartIndex =  inputData.indexOf(stValue);
      const stSegment = inputData.substring(stStartIndex, stStartIndex + 7);

      doesTranslationMatchDocumentType =  stSegment.indexOf(documentType) > 0;
    }

    return doesTranslationMatchDocumentType;
  }

  public formatAndCompare() {
    this.comparisonCompleted = false;
    this.expectedTranslationSet = true;

    this.compareTranslations();


  }


  public compareTranslations() {

    const expectedResultLines: Array<string> = this.expectedResult.split('\n');
    const formattedStyleResults: Array<string> = this.dmlssFormattedResult.split('\n');

    this.discrepantResults = new Array<TranslationLineDiscrepancy>();
    const length = formattedStyleResults.length;
    let lineNumber = 0;
    for (let i = 0; i < length; i++) {
      lineNumber += 1;
      if (expectedResultLines[i] === undefined || formattedStyleResults[i] === undefined) {
        this.loggerService.debug(`${i} is undefined`);
        continue;
      }
      const formatted = formattedStyleResults[i].trim();
      const expected = expectedResultLines[i].trim();

      if (formatted !== expected) {
        const discrepantLine = new TranslationLineDiscrepancy();
        discrepantLine.lineNumber = lineNumber;
        discrepantLine.translationSegment = formatted;
        discrepantLine.expectedSegment = expected;
        this.discrepantResults.push(discrepantLine);
      }
    }
    this.comparisonCompleted = true;
    this.formattedResult = true;

  }

  public comparisonCompleteAndNoDiscrepanciesFound() {
    return this.discrepantResults && this.discrepantResults.length < 1 && this.comparisonCompleted;

  }

  private convertDataToString() {
    if (this.translationResult && this.translationResult.translationResults) {
      const re = new RegExp(',|\{|\}|\[|\]');
      this.dataDisplay += '[\n';
      this.translationResult.translationResults.forEach(t => {
        this.dataDisplay += this.leftPad2 + '{\n';
        const dataValues = JSON.stringify(t).split(re);
        dataValues.forEach(d => {
          if (d || d !== undefined) {
            this.dataDisplay += this.leftPad4 + d + '\n';
          }
        });
        this.dataDisplay += this.leftPad2 + '},\n';
      });
      this.dataDisplay += ']\n';
    }
  }



}
