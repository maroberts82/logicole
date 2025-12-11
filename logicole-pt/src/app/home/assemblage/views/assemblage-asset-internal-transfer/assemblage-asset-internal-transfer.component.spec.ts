import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CatalogSearchService} from '../../../order/catalog/catalog-search/services/catalog-search.service';
import {AssemblageAssetInternalTransferComponent} from './assemblage-asset-internal-transfer.component';
import {StateNavigationServiceMock} from "../../../../services/state-navigation.service.mock";
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {InventoryApiServiceMock} from '../../../inventory/services/inventory-api.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../services/loader.service';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {OrderPipesModule} from '../../../order/pipes/order-pipes.module';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('AssemblageAssetInternalTransferComponent', () => {
  let component: AssemblageAssetInternalTransferComponent;
  let fixture: ComponentFixture<AssemblageAssetInternalTransferComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      declarations: [AssemblageAssetInternalTransferComponent],
      providers: [
        CatalogSearchService, FilterOnPipe, LoaderService, LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageAssetInternalTransferComponent);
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
