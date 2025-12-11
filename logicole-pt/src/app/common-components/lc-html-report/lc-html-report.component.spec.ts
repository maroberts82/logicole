import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcHtmlReportComponent} from './lc-html-report.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../directives/directives.module';
import {NgxBarcodeModule} from 'ngx-barcode';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../spec-helper/a11y-tests.spec';
import {LcHtmlReportService} from './services/lc-html-report.service';
import {StateNavigationService} from '../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../services/state-navigation.service.mock';

describe('LcHtmlReportComponent', () => {
  let component: LcHtmlReportComponent;
  let fixture: ComponentFixture<LcHtmlReportComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule,
        NgxBarcodeModule
      ],
      declarations: [LcHtmlReportComponent],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        LcHtmlReportService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcHtmlReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));

});

