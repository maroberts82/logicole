import { ComponentFixture, TestBed } from '@angular/core/testing';

import {OrderSummary336OptionalFormComponent} from './order-summary-336-optional-form.component';
import {AuthenticationService, LoggerService, LoginService, MainNavService, StateNavigationService} from '@lc-services/*';
import {SsoSapTewlsApiService} from '../../../../../services/sso-sap-tewls-api.service';
import {SsoJmarService} from '../../../../../services/sso-jmar.service';
import {SsoJmarApiService} from '../../../../../services/sso-jmar-api.service';
import {StorageService} from '../../../../../services/storage.service';
import {WindowService} from '../../../../../services/window.service';
import {LoaderService} from '../../../../../services/loader.service';
import {CurrencyPipe} from '@angular/common';
import {BusinessIntelligenceService} from '../../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../../services/business-intelligence-api.service';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {UtilService} from '../../../../../services/util.service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NO_ERRORS_SCHEMA} from '@angular/core';

describe('OrderSummaryThreeSixtySixOptionalFormComponent', () => {
  let component: OrderSummary336OptionalFormComponent;
  let fixture: ComponentFixture<OrderSummary336OptionalFormComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CommonComponentsModule, NavigationTestModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule],
      schemas: [NO_ERRORS_SCHEMA],
      declarations: [ OrderSummary336OptionalFormComponent ],
      providers: [LoginService, StateNavigationService, SsoSapTewlsApiService, SsoJmarService, SsoJmarApiService,
        AuthenticationService, StorageService, WindowService, LoggerService, LoaderService, MainNavService,
        CurrencyPipe, BusinessIntelligenceService, BusinessIntelligenceApiService, HttpClient, HttpHandler,
        UtilService]
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OrderSummary336OptionalFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
