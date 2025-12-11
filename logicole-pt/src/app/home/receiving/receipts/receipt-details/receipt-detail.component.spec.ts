import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ReceiptDetailComponent } from './receipt-detail.component';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CurrencyPipe} from '@angular/common';
import {DueInService} from '../../dueIns/services/duein.service';
import {DueInServiceMock} from '../../dueIns/services/duein.service.mock';
import {DueInApiService} from '../../dueIns/services/duein-api.service';
import {DueInApiServiceMock} from '../../dueIns/services/duein-api.service.mock';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {ReceiptService} from '../services/receipt.service';
import {ReceiptServiceMock} from '../services/receipt.service.mock';
import {ReceiptDetailService} from '../services/receipt-detail-service';
import {ReceiptDetailServiceMock} from '../services/receipt-detail.service.mock';

describe('ReceiptDetailComponent', () => {
  let component: ReceiptDetailComponent;
  let fixture: ComponentFixture<ReceiptDetailComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [ReceiptDetailComponent],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DueInService, useClass: DueInServiceMock},
        {provide: DueInApiService, useClass: DueInApiServiceMock},
        {provide: ReceiptService, useClass: ReceiptServiceMock},
        {provide: ReceiptDetailService, useClass: ReceiptDetailServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReceiptDetailComponent);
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
