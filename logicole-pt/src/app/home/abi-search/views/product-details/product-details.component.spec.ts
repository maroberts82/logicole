import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductDetailsComponent} from './product-details.component';
import {AuthenticationService, LoggerService, StateNavigationService} from '@lc-services/*';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiProductSelectionServiceMock} from '../../services/abi-product-selection.service.mock';
import {FileManagerService} from '../../../../services/file-manager.service';
import {AbiSecondarySearchService} from '../../services/abi-secondary-search.service';
import {AbiSecondarySearchServiceMock} from '../../services/abi-secondary-search.service.mock';
import {StorageService} from '../../../../services/storage.service';
import {WindowService} from '../../../../services/window.service';
import {LoaderService} from '../../../../services/loader.service';
import {FileManagerServiceMock} from '../../../../services/file-manager.service.mock';
import {AbiProductApiService} from '../../services/abi-product-api.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {LcPagination2Component} from '../../../../common-components/lc-pagination2/lc-pagination2.component';

describe('ProductDetailsComponent', () => {
  let component: ProductDetailsComponent;
  let fixture: ComponentFixture<ProductDetailsComponent>;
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
        FormsModule,
        PaginationModule.forRoot(),
      ],
      declarations: [ProductDetailsComponent, LcPagination2Component],
      providers: [
        LoggerService, CurrencyPipe, LoaderService, AbiProductApiService,
        StorageService,
        {provide: AbiProductSelectionService, useClass: AbiProductSelectionServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AbiSecondarySearchService, useClass: AbiSecondarySearchServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProductDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    // component.paginationProducts = [];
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
