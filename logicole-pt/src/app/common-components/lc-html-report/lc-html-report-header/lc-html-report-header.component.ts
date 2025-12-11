import {AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnInit, TemplateRef, ViewChild} from '@angular/core';

@Component({
  selector: 'lc-html-report-header',
  templateUrl: './lc-html-report-header.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LcHtmlReportHeaderComponent implements OnInit, AfterViewInit {
  @Input()
  public title: string;
  @Input()
  public isContinued: boolean;
  @Input()
  public pageNumber: number;
  @Input()
  public filterLabel: string;
  @Input()
  public filterValue: string;
  @Input()
  public height: number = 0;
  @Input()
  public custom: TemplateRef<void>;
  public currentDate: Date;
  @ViewChild('headerTemplate')
  public template;

  constructor(private changeDetectorRef: ChangeDetectorRef) {
  }

  public ngOnInit() {
    this.currentDate = new Date();
  }

  public ngAfterViewInit(): void {
    this.changeDetectorRef.detectChanges();
  }

  public getHeight(): number {
    return this.height * 1;
  }
}
