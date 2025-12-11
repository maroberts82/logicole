import { Component, OnInit } from '@angular/core';
import {LcPrintHtmlReportService} from '../services/lc-print-html-report.service';

@Component({
  selector: 'lc-print-html-report-print',
  templateUrl: './lc-print-html-report-print.component.html',
  styleUrls: ['./lc-print-html-report-print.component.scss']
})
export class LcPrintHtmlReportPrintComponent implements OnInit {

  constructor(private htmlReportService: LcPrintHtmlReportService) {
  }

  public ngOnInit(): void {
    this.htmlReportService.resetPageNumbers();
  }

}
