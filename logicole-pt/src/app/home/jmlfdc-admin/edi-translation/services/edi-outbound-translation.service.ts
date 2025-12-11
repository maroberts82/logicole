import {Injectable} from '@angular/core';
import {EdiTranslationApiService} from './edi-translation-api.service';
import {LoggerService} from '@lc-logger-service';
import {InputData} from '../models/input-data.model';
import {TranslationLineDiscrepancy} from '../models/translation-line-discrepancy.model';
import {NotificationService} from '@lc-services/*';

@Injectable({
  providedIn: 'root'
})
export class EdiOutboundTranslationService {

  public inTranslation: boolean = false;

  private readonly DOCUMENT_TYPE_511 = {value: '511', text: '511'};
  private readonly DOCUMENT_TYPE_517 = {value: '517', text: '517'};
  private readonly DOCUMENT_TYPE_527 = {value: '527', text: '527'};
  private readonly DOCUMENT_TYPE_810 = {value: '810', text: '810'};
  private readonly DOCUMENT_TYPE_812 = {value: '812', text: '812'};
  private readonly DOCUMENT_TYPE_814 = {value: '814', text: '814'};
  private readonly DOCUMENT_TYPE_821 = {value: '821', text: '821'};
  private readonly DOCUMENT_TYPE_830 = {value: '830', text: '830'};
  private readonly DOCUMENT_TYPE_832 = {value: '832', text: '832'};
  private readonly DOCUMENT_TYPE_846 = {value: '846', text: '846'};
  private readonly DOCUMENT_TYPE_850 = {value: '850', text: '850'};
  private readonly DOCUMENT_TYPE_856 = {value: '856', text: '856'};
  private readonly DOCUMENT_TYPE_860 = {value: '860', text: '860'};
  private readonly DOCUMENT_TYPE_861 = {value: '861', text: '861'};
  private readonly DOCUMENT_TYPE_864 = {value: '864', text: '864'};
  private readonly DOCUMENT_TYPE_867 = {value: '867', text: '867'};
  private readonly DOCUMENT_TYPE_869 = {value: '869', text: '869'};
  private readonly DOCUMENT_TYPE_940 = {value: '940', text: '940'};
  private readonly DOCUMENT_TYPE_947 = {value: '947', text: '947'};


  private readonly _documentTypes = [this.DOCUMENT_TYPE_511, this.DOCUMENT_TYPE_517, this.DOCUMENT_TYPE_527,
    this.DOCUMENT_TYPE_810, this.DOCUMENT_TYPE_812, this.DOCUMENT_TYPE_814, this.DOCUMENT_TYPE_821,
    this.DOCUMENT_TYPE_830, this.DOCUMENT_TYPE_832, this.DOCUMENT_TYPE_846, this.DOCUMENT_TYPE_850,
    this.DOCUMENT_TYPE_856, this.DOCUMENT_TYPE_860, this.DOCUMENT_TYPE_861, this.DOCUMENT_TYPE_864,
    this.DOCUMENT_TYPE_867, this.DOCUMENT_TYPE_869, this.DOCUMENT_TYPE_940, this.DOCUMENT_TYPE_947];

  public get documentTypes(): Array<any> {
    return this._documentTypes;
  }

  public documentType: string;
  public translationData: string;

  public translationResult: string;

  public expectedResult: string;

  public expectedTranslationSet: boolean = false;

  public formattedResult: boolean = false;

  public discrepantResults: Array<TranslationLineDiscrepancy>;

  constructor(private loggerService: LoggerService, private ediTranslationApiService: EdiTranslationApiService, private notificationService: NotificationService) {
    this.documentType = this.documentTypes[0].value;
  }

  public clearTranslation() {
    this.translationData = null;
    this.translationResult = null;
    this.discrepantResults = new Array<TranslationLineDiscrepancy>();
    this.expectedTranslationSet = false;
    this.formattedResult = false;
    this.expectedResult = null;
  }

  public translateData() {
    if (this.documentType && this.translationData) {
      this.inTranslation = true;
      const inputData: InputData = new InputData();

      inputData.translationRecords = this.convertTranslationData(this.translationData);
      if (this.validateTranslationData(inputData, this.documentType)) {
        this.ediTranslationApiService.translateOutboundData(this.documentType, inputData)
          .subscribe(translation => {
              this.translationResult = this.formatTranslationResult(translation);
              this.inTranslation = false;
            }, error1 => {
              this.loggerService.debug(`error is: ${JSON.stringify(error1)}`);
              this.inTranslation = false;
            }
          );
      } else {
        this.notificationService.warningMsg('The document type does not appear in the selected before image');
      }

    } else {
      this.notificationService.errorMsg('Please select a document type and paste translation data to the text area');
    }
  }

  private convertTranslationData(rawData: string): Array<string> {
    return rawData.split('\n');
  }

  private validateTranslationData(inputData: InputData, documentType: string): boolean {
    let doesTranslationMatchDocumentType = true;
    if (inputData.translationRecords && inputData.translationRecords.length > 0) {
      doesTranslationMatchDocumentType = inputData.translationRecords[0].indexOf(documentType) > 0;
    } else {
      doesTranslationMatchDocumentType = false;
    }
    return doesTranslationMatchDocumentType;
  }

  public formatAndCompare() {
    this.expectedResult = this.formatTranslationResult(this.expectedResult);
    this.expectedTranslationSet = true;

    this.compareTranslations();


  }

  public formatTranslationResult(translationResult: String) {
    const endOfLine = '\n';
    let result = '';
    if (translationResult && translationResult.length > 105) {
      const segTerm = translationResult.substr(105, 1);

      const re = new RegExp(segTerm, 'g');

      result = translationResult.trim().replace(re, (segTerm + endOfLine));
    }
    return result;
  }


  public compareTranslations() {

    const expectedResultLines = this.expectedResult.split('\n');
    const translationResultLines = this.translationResult.split('\n');

    this.discrepantResults = new Array<TranslationLineDiscrepancy>();
    const length = translationResultLines.length;
    let lineNumber = 0;
    for (let i = 0; i < length; i++) {
      lineNumber += 1;
      if (translationResultLines[i] !== expectedResultLines[i]) {
        const discrepantLine = new TranslationLineDiscrepancy();
        discrepantLine.lineNumber = lineNumber;
        discrepantLine.translationSegment = translationResultLines[i];
        discrepantLine.expectedSegment = expectedResultLines[i];
        this.discrepantResults.push(discrepantLine);
      }
    }
    this.formattedResult = true;
  }

}
