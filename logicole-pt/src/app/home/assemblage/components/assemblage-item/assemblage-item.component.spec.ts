import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageItemComponent} from './assemblage-item.component';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {FormsModule} from '@angular/forms';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {LoaderService} from '../../../../services/loader.service';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {PermissionService} from '../../../../services/permission.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {CatalogSearchService} from '../../../order/catalog/catalog-search/services/catalog-search.service';
import {ItemService} from '../../../catalog/item-management/services/item.service';
import {ItemServiceMock} from '../../../catalog/item-management/services/item.service.mock';
import {AssemblageApiServiceMock} from '../../services/assemblage-api.service.mock';
import {AssemblageServiceMock} from '../../services/assemblage.service.mock';
import {AssemblageLookupApiServiceMock} from '../../services/assemblage-lookup-api.service.mock';

describe('AssemblageItemComponent', () => {
  let component: AssemblageItemComponent;
  let fixture: ComponentFixture<AssemblageItemComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpClientTestingModule],
      declarations: [AssemblageItemComponent],
      providers: [
        CatalogSearchService, FilterOnPipe, LoaderService, LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ItemService, useClass: ItemServiceMock},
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
    fixture = TestBed.createComponent(AssemblageItemComponent);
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
