import {Component, Input, TemplateRef, ViewChild} from '@angular/core';

@Component({
  selector: 'lc-print-html-report-footer',
  templateUrl: './lc-print-html-report-footer.component.html'
})
export class LcPrintHtmlReportFooterComponent {
  @Input()
  public primaryText: string;
  @Input()
  public secondaryText: string;
  @Input()
  public additionalText: string;
  @Input()
  public custom: TemplateRef<void>;
  @Input()
  public height: number = 0;
  @ViewChild(TemplateRef, {static: false})
  public template;

  constructor() { }

  public getHeight(): number {
    return this.height * 1;
  }
}
