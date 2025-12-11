import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DaForm4283Component} from './da-form4283.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {NgxBarcodeModule} from 'ngx-barcode';
import {LcHtmlReportService} from '../../../../../common-components/lc-html-report/services/lc-html-report.service';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('DaForm4283Component', () => {
  let component: DaForm4283Component;
  let fixture: ComponentFixture<DaForm4283Component>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        DirectivesModule,
        NgxBarcodeModule
      ],
      declarations: [DaForm4283Component],
      providers: [
        LoggerService,
        LcHtmlReportService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DaForm4283Component);
    component = fixture.componentInstance;
    component.workOrders = [];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));

});

