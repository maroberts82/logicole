import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AbiSearchComponent} from './abi-search.component';
import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {CurrencyPipe} from '@angular/common';
import {StorageService} from '../../../../services/storage.service';
import {WindowService} from '../../../../services/window.service';
import {UtilService} from '../../../../services/util.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {TaxonomyService} from '../../services/taxonomy.service';
import {TaxonomyServiceMock} from '../../services/taxonomy.service.mock';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiService} from '../../services/abi.service';
import {AbiSecondarySearchService} from '../../services/abi-secondary-search.service';
import {AbiSecondarySearchServiceMock} from '../../services/abi-secondary-search.service.mock';
import {LoaderService} from '../../../../services/loader.service';
import {AbiProductApiService} from '../../services/abi-product-api.service';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {WindowServiceMock} from '../../../../services/window.service.mock';
import {AbiProductSelectionServiceMock} from '../../services/abi-product-selection.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {LcDataWrapperComponent, LcLeftSidePanelComponent, LcMessageBoxComponent, LcSearchFiltersComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {ArraySortPipePipe} from '../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../pipes/string-array-case-insensitive-sort.pipe';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('AbiSearchComponent', () => {
  let component: AbiSearchComponent;
  let fixture: ComponentFixture<AbiSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        AbiSearchComponent,
        LcDataWrapperComponent,
        LcMessageBoxComponent,
        LcLeftSidePanelComponent,
        LcSearchFiltersComponent
      ],
      providers: [
        LoggerService, StorageService, UtilService, CurrencyPipe,
        SidePanelService, AbiService, LoaderService, AbiProductApiService,
        HttpClient, HttpHandler, ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: TaxonomyService, useClass: TaxonomyServiceMock},
        {provide: AbiSecondarySearchService, useClass: AbiSecondarySearchServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: AbiProductSelectionService, useClass: AbiProductSelectionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiSearchComponent);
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
          logger.error(`${error}`);
        });
    }));
  });

});
