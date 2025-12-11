import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrAbiSearchDetailsComponent} from './ehr-abi-search-details.component';
import {AbiCatalogApiService} from '../../services/abi-catalog-api.service';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {OfferApiService} from '../../services/offer-api.service';
import {LoggerService} from '@lc-logger-service';
import {AbiCatalogApiServiceMock} from '../../services/abi-catalog-api.service.mock';
import {OfferApiServiceMock} from '../../services/offer-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {EhrInternalApiServiceMock} from '../../../services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../services/ehr-internal-api.service';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('EhrAbiSearchDetailsComponent', () => {
  let component: EhrAbiSearchDetailsComponent;
  let fixture: ComponentFixture<EhrAbiSearchDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
      NgxBootstrapModule.forRoot()
      ],
      declarations: [
        EhrAbiSearchDetailsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        EhrItemSyncService, LoggerService,
        {provide: OfferApiService, useClass: OfferApiServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: AbiCatalogApiService, useClass: AbiCatalogApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrAbiSearchDetailsComponent);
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
