import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {SelectSupplierPackagingComponent} from './select-supplier-packaging.component';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {CatalogService} from '../../../services/catalog.service';
import {CatalogServiceMock} from '../../../services/catalog-service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {BuyerSellerAccountDTO} from '../../../../../order/models/buyer-seller-account-dto.model';
import {CatalogItem} from '../../../../models/catalog-item.model';
import {PackagingDetail} from '../../../../models/packaging-detail.model';
import {PackageUnitApiService} from '../../../../services/package-unit-api/package-unit-api.service';
import {PackageUnitApiServiceMock} from '../../../../services/package-unit-api/package-unit-api.service.mock';
import {PackageUnit} from '../../../../../abi-search/models/package-unit.model';

describe('SelectSupplierPackagingComponent', () => {
  let component: SelectSupplierPackagingComponent;
  let fixture: ComponentFixture<SelectSupplierPackagingComponent>;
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
        SelectSupplierPackagingComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcNumberInputComponent,
        LcSwitchComponent,
      ],
      providers: [
        LoggerService,
        NgForm,
        LoaderService,
        { provide: CatalogService, useClass: CatalogServiceMock},
        { provide: AuthenticationService, useClass: AuthenticationServiceMock},
        { provide: UtilService, useClass: UtilServiceMock },
        { provide: PackageUnitApiService, useClass: PackageUnitApiServiceMock},
        { provide: NotificationService, useClass: NotificationServiceMock }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SelectSupplierPackagingComponent);
    component = fixture.componentInstance;
    component.inputId = 'foo';
    component.label = "spanky";
    component.supplierPackaging = new PackageUnit();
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
