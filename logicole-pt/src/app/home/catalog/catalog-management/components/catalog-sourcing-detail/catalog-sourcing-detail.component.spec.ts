import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CatalogSourcingDetailComponent} from './catalog-sourcing-detail.component';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../../services/util.service';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoaderService} from '../../../../../services/loader.service';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {CatalogItem} from '../../../models/catalog-item.model';
import {CatalogServiceMock} from '../../services/catalog-service.mock';
import {CatalogService} from '../../services/catalog.service';
import {ToastrModule} from 'ngx-toastr';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LcCurrencyInputComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {CurrencyPipe} from '@angular/common';
import {SourcingLookupService} from '../../services/sourcing-lookup.service';
import {PackageUnitApiService} from '../../../services/package-unit-api/package-unit-api.service';
import {PackageUnitApiServiceMock} from '../../../services/package-unit-api/package-unit-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('CatalogSourcingDetailComponent', () => {
  let component: CatalogSourcingDetailComponent;
  let fixture: ComponentFixture<CatalogSourcingDetailComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        ToastrModule.forRoot(),
        PaginationModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        CatalogSourcingDetailComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcNumberInputComponent,
        LcCurrencyInputComponent,
        CurrencyPipe,
        LcSwitchComponent,
      ],
      providers: [
        LoggerService,
        NgForm,
        LoaderService,
        CurrencyPipe,
        SourcingLookupService,
        { provide: CatalogService, useClass: CatalogServiceMock},
        { provide: AuthenticationService, useClass: AuthenticationServiceMock},
        { provide: UtilService, useClass: UtilServiceMock },
        { provide: NotificationService, useClass: NotificationServiceMock },
        { provide: PermissionService, useClass: PermissionServiceMock },
        { provide: PackageUnitApiService, useClass: PackageUnitApiServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogSourcingDetailComponent);
    component = fixture.componentInstance;
    component.inputId = 'foo';
    component.catalogItemRecord = new CatalogItem();
    component.isReadonly = false;
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
