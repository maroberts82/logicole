import {async, ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { OrderSummary1155FormComponent } from './order-summary-1155-form.component';
import {
  AuthenticationService,
  LoggerService,
  LoginService,
  MainNavService,
  StateNavigationService
} from '@lc-services/*';

import {CurrencyPipe} from '@angular/common';

import {HttpClient, HttpHandler} from '@angular/common/http';

import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {SsoSapTewlsApiService} from '../../../../../services/sso-sap-tewls-api.service';
import {SsoJmarService} from '../../../../../services/sso-jmar.service';
import {SsoJmarApiService} from '../../../../../services/sso-jmar-api.service';
import {StorageService} from '../../../../../services/storage.service';
import {WindowService} from '../../../../../services/window.service';
import {LoaderService} from '../../../../../services/loader.service';
import {BusinessIntelligenceService} from '../../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../../services/business-intelligence-api.service';
import {UtilService} from '../../../../../services/util.service';
import {OrderItemsRecordForm} from "../../../models/order-items-record-form-model";

describe('OrderSummary1155FormComponent', () => {
  let component: OrderSummary1155FormComponent;
  let fixture: ComponentFixture<OrderSummary1155FormComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CommonComponentsModule, NavigationTestModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule],
      schemas: [NO_ERRORS_SCHEMA],
      declarations: [ OrderSummary1155FormComponent ],
      providers: [LoginService, StateNavigationService, SsoSapTewlsApiService, SsoJmarService, SsoJmarApiService,
        AuthenticationService, StorageService, WindowService, LoggerService, LoaderService, MainNavService,
        CurrencyPipe, BusinessIntelligenceService, BusinessIntelligenceApiService, HttpClient, HttpHandler,
        UtilService]
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OrderSummary1155FormComponent);
    component = fixture.componentInstance;
    component.reportData = new OrderItemsRecordForm();
    component.reportData.orderItems = [];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
