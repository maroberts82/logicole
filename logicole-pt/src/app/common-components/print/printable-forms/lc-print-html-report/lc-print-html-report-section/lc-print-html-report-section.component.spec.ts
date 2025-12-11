import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NgxBarcodeModule} from 'ngx-barcode';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcPrintHtmlReportSectionComponent} from './lc-print-html-report-section.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LcPrintHtmlReportService} from '../services/lc-print-html-report.service';

describe('LcPrintHtmlReportSectionComponent', () => {
  let component: LcPrintHtmlReportSectionComponent;
  let fixture: ComponentFixture<LcPrintHtmlReportSectionComponent>;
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
      declarations: [LcPrintHtmlReportSectionComponent],
      providers: [
        LoggerService,
        LcPrintHtmlReportService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.get(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcPrintHtmlReportSectionComponent);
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
