import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquivalentProductsComponent} from './equivalent-products.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CurrencyPipe} from '@angular/common';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiService} from '../../services/abi.service';
import {AbiServiceMock} from '../../services/abi.service.mock';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiProductSelectionServiceMock} from '../../services/abi-product-selection.service.mock';
import {StorageService} from '../../../../services/storage.service';
import {WindowService} from '../../../../services/window.service';
import {UtilService} from '../../../../services/util.service';
import {LoaderService} from '../../../../services/loader.service';
import {AbiProductApiService} from '../../services/abi-product-api.service';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {FormsModule} from '@angular/forms';


describe('EquivalentProductsComponent', () => {
  let component: EquivalentProductsComponent;
  let fixture: ComponentFixture<EquivalentProductsComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        EquivalentProductsComponent
      ],
      providers: [
        LoggerService, StorageService, UtilService, CurrencyPipe, LoaderService,
        AbiProductApiService,
        {provide: AbiService, useClass: AbiServiceMock},
        {provide: AbiProductSelectionService, useClass: AbiProductSelectionServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquivalentProductsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
