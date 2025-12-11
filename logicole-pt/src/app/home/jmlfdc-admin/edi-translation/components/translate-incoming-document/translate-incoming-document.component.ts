import {Component, ElementRef, HostListener, OnInit, ViewChild} from '@angular/core';
import {EdiInboundTranslationService} from '../../services/edi-inbound-translation.service';

@Component({
  selector: 'lc-translate-incoming-document',
  templateUrl: './translate-incoming-document.component.html'
})
export class TranslateIncomingDocumentComponent implements OnInit {

  @ViewChild('inboundTranslationResultTextArea') public inboundTranslationResultTextArea: ElementRef;
  @ViewChild('inboundExpectedResultTextArea') public inboundExpectedResultTextArea: ElementRef;

  private readonly SHOW_DATA = 'Show Data';
  private readonly HIDE_DATA = 'Hide Data';
  private readonly SHOW_TITLE = 'Click to show JSON Data';
  private readonly HIDE_TITLE = 'Click to hide JSON Data';

  public showJsonData: boolean = false;
  public jsonDataButtonText: string = this.SHOW_DATA;
  public jsonDataButtonTitleText: string = this.SHOW_TITLE;

  constructor(public ediTranslationService: EdiInboundTranslationService) {

  }

  public ngOnInit() {
  }

  public enableTranslation(): boolean {
    if (this.ediTranslationService.documentType && this.ediTranslationService.translationData) {
      return true;
    } else {
      return false;
    }
  }

  public translate() {
    this.clearExpected();
    this.ediTranslationService.dmlssFormattedResult = '';
    this.ediTranslationService.translateData();
  }

  public enableFormatCompare(): boolean {
    if (this.ediTranslationService.expectedResult && !this.ediTranslationService.formattedResult) {
      return true;
    } else {
      return false;
    }
  }

  public dataButtonEnabled(): boolean {
    return (this.ediTranslationService.translationResult !== null);
  }

  public clearExpected() {
    this.ediTranslationService.clearExpected();
    this.ediTranslationService.formattedResult = false;
  }

  public discrepantResultsNotNullOrNotEmpty() {
    return this.ediTranslationService.discrepantResults && this.ediTranslationService.discrepantResults.length > 0;
  }

  public onPasteResult($event: ClipboardEvent) {
    if ($event.clipboardData) {
      $event.preventDefault();
      this.ediTranslationService.expectedResult = $event.clipboardData.getData('text');
      this.ediTranslationService.formattedResult = false;
    }
  }

  @HostListener('scroll', ['$event'])
  public onResultScrolling(event) {
    this.inboundExpectedResultTextArea.nativeElement.scrollTop = this.inboundTranslationResultTextArea.nativeElement.scrollTop;
  }

  @HostListener('scroll', ['$event'])
  public onExpectedScrolling(event) {
    this.inboundTranslationResultTextArea.nativeElement.scrollTop = this.inboundExpectedResultTextArea.nativeElement.scrollTop;
  }

  public showHideTranslationJsonData() {
    this.showJsonData = !this.showJsonData;
    this.jsonDataButtonText = this.showJsonData ? this.HIDE_DATA : this.SHOW_DATA;
    this.jsonDataButtonTitleText = this.showJsonData ? this.HIDE_TITLE : this.SHOW_TITLE;
  }
}
