import {Component, ElementRef, HostListener, OnInit, ViewChild} from '@angular/core';
import {EdiOutboundTranslationService} from '../../services/edi-outbound-translation.service';
import {TranslationLineDiscrepancy} from '../../models/translation-line-discrepancy.model';

@Component({
  selector: 'lc-translate-outgoing-document',
  templateUrl: './translate-outgoing-document.component.html'
})
export class TranslateOutgoingDocumentComponent implements OnInit {

  @ViewChild('translationResultTextArea') public translationResultTextArea: ElementRef;
  @ViewChild('expectedResultTextArea') public expectedResultTextArea: ElementRef;

  constructor(public ediTranslationService: EdiOutboundTranslationService) {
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

  public enableFormatCompare(): boolean {
    if (this.ediTranslationService.expectedResult && !this.ediTranslationService.formattedResult) {
      return true;
    } else {
      return false;
    }
  }

  public translate() {
    this.clearExpected();
    this.ediTranslationService.translationResult = ' ';
    this.ediTranslationService.translateData();
  }

  public formatAndCompare() {
    this.ediTranslationService.formatAndCompare();
  }


  public clearExpected() {
    this.ediTranslationService.expectedResult = ' ';
    this.ediTranslationService.expectedTranslationSet = false;
    this.ediTranslationService.discrepantResults = new Array<TranslationLineDiscrepancy>();
    this.ediTranslationService.formattedResult = false;
  }

  public discrepantResultsNotNullOrNotEmpty() {
    return this.ediTranslationService.discrepantResults && this.ediTranslationService.discrepantResults.length > 0;
  }

  public onPasteResult($event: ClipboardEvent) {
    if ($event.clipboardData) {
      $event.preventDefault();
      this.ediTranslationService.expectedResult = $event.clipboardData.getData('text');
    }
  }

  @HostListener('scroll', ['$event'])
  public onResultScrolling(event) {
    this.expectedResultTextArea.nativeElement.scrollTop = this.translationResultTextArea.nativeElement.scrollTop;
  }

  @HostListener('scroll', ['$event'])
  public onExpectedScrolling(event) {
    this.translationResultTextArea.nativeElement.scrollTop = this.expectedResultTextArea.nativeElement.scrollTop;
  }

}
