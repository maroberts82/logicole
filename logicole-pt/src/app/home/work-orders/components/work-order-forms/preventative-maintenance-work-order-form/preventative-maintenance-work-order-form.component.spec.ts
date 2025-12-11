import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../services/work-orders-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {NgxBarcodeModule} from 'ngx-barcode';
import {PreventativeMaintenanceWorkOrderFormComponent} from './preventative-maintenance-work-order-form.component';
import {LcHtmlReportService} from '../../../../../common-components/lc-html-report/services/lc-html-report.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('PreventativeMaintenanceWorkOrderFormComponent', () => {
  let component: PreventativeMaintenanceWorkOrderFormComponent;
  let fixture: ComponentFixture<PreventativeMaintenanceWorkOrderFormComponent>;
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
      declarations: [PreventativeMaintenanceWorkOrderFormComponent],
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
    fixture = TestBed.createComponent(PreventativeMaintenanceWorkOrderFormComponent);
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
