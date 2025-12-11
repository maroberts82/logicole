import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PickListPrintComponent} from './pick-list-print.component';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule, PrintService} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FulfillmentPipesModule} from '../../pipes/fulfillment-pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {BrowserDynamicTestingModule} from '@angular/platform-browser-dynamic/testing';
import {PickListReportComponent} from '../pick-list-report/pick-list-report.component';

describe('PickListPrintComponent', () => {
  let component: PickListPrintComponent;
  let fixture: ComponentFixture<PickListPrintComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        PipesModule,
        FulfillmentPipesModule,
        BrowserAnimationsModule,
      ],
      declarations: [PickListPrintComponent, PickListReportComponent],
      providers: [
        LoggerService,
        PrintService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    }).overrideModule(BrowserDynamicTestingModule, { set: { entryComponents: [PickListPrintComponent, PickListReportComponent] } });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PickListPrintComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
