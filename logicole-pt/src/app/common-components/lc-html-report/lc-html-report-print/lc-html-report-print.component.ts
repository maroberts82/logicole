import {Component, ElementRef, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LcHtmlReportService} from '../services/lc-html-report.service';
import {StateNavigationService} from '../../../services/state-navigation.service';

@Component({
  selector: 'lc-html-report-print',
  templateUrl: './lc-html-report-print.component.html',
  styleUrls: ['./lc-html-report-print.component.scss']
})
export class LcHtmlReportPrintComponent implements OnInit {
  @Input() public landscape: boolean;
  @Input() public margin: string;
  @Input() public showFouoText: boolean = true;
  @Output() public isCanceled = new EventEmitter<boolean>();

  constructor(private htmlReportService: LcHtmlReportService,
              private navigationService: StateNavigationService,
              private elementRef: ElementRef) {
  }

  public ngOnInit(): void {
    this.htmlReportService.resetPageNumbers();
  }

  public onCancel(): void {
    // if there are observers on isCanceled, then emit; otherwise, just go back.
    if (this.isCanceled.observers.length > 0) {
      this.isCanceled.emit(true);
    } else {
      this.navigationService.back();
    }
  }

  public printForms(): void {
    const printStyleNode = document.createElement('style');

    if (!this.margin || this.margin === '') {
      this.margin = '0';
    }

    printStyleNode.innerHTML = '@media print {' +
      '@page{size: ' + (this.landscape ? '11in 8.5in' : '8.5in 11in') + '; margin: ' + this.margin + ';}' +
      'br {display: none !important;}' +
      'body * {visibility: hidden;}' +
      '.print-page, .print-page *' + (this.showFouoText ? ', .classificationText' : '') + ' {visibility: visible;}' +
      '}';

    this.elementRef.nativeElement.appendChild(printStyleNode);
    window.print();
  }
}
