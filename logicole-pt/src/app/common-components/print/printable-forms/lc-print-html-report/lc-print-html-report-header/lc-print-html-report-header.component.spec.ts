import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NgxBarcodeModule} from 'ngx-barcode';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcPrintHtmlReportHeaderComponent} from './lc-print-html-report-header.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LcPrintHtmlReportService} from '../services/lc-print-html-report.service';

describe('LcPrintHtmlReportHeaderComponent', () => {
  let component: LcPrintHtmlReportHeaderComponent;
  let fixture: ComponentFixture<LcPrintHtmlReportHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule,
        NgxBarcodeModule
      ],
      declarations: [LcPrintHtmlReportHeaderComponent],
      providers: [
        LoggerService,
        LcPrintHtmlReportService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.get(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcPrintHtmlReportHeaderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', async(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));

});
