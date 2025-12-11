import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrItemSyncDetailsComponent} from './ehr-item-sync-details.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {OfferApiService} from '../../services/offer-api.service';
import {OfferApiServiceMock} from '../../services/offer-api.service.mock';
import {AbiCatalogApiService} from '../../services/abi-catalog-api.service';
import {AbiCatalogApiServiceMock} from '../../services/abi-catalog-api.service.mock';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe} from '@angular/common';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {LcButtonComponent, LcReadonlyLabelValueComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {EhrInternalApiServiceMock} from '../../../services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../services/ehr-internal-api.service';
import {EhrOfferSearchComponent} from '../ehr-offer-search/ehr-offer-search.component';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('EhrItemSyncDetailsComponent', () => {
  let component: EhrItemSyncDetailsComponent;
  let fixture: ComponentFixture<EhrItemSyncDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
      NgxBootstrapModule.forRoot()],
      declarations: [
        EhrItemSyncDetailsComponent,
        LcReadonlyLabelValueComponent,
        LcSwitchComponent,
        LcButtonComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        EhrItemSyncService, LoggerService, CurrencyPipe, EhrOfferSearchComponent, UtilService,
        {provide: OfferApiService, useClass: OfferApiServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: AbiCatalogApiService, useClass: AbiCatalogApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrItemSyncDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});

