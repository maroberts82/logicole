import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductComparisonComponent} from './product-comparison.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService, LoggerService, StateNavigationService} from '@lc-services/*';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {CurrencyPipe} from '@angular/common';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiProductSelectionServiceMock} from '../../services/abi-product-selection.service.mock';
import {FileManagerService} from '../../../../services/file-manager.service';
import {StorageService} from '../../../../services/storage.service';
import {WindowService} from '../../../../services/window.service';
import {LoaderService} from '../../../../services/loader.service';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {AbiProductApiService} from '../../services/abi-product-api.service';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {FormsModule} from '@angular/forms';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';

describe('ProductComparisonComponent', () => {
  let component: ProductComparisonComponent;
  let fixture: ComponentFixture<ProductComparisonComponent>;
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
      declarations: [ProductComparisonComponent],
      imports: [
        FormsModule
      ],
      providers: [
        LoggerService, StorageService, CurrencyPipe, LoaderService,
        AbiProductApiService,
        {provide: AbiProductSelectionService, useClass: AbiProductSelectionServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProductComparisonComponent);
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
