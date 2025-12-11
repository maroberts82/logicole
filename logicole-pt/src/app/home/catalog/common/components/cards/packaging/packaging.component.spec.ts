import {CUSTOM_ELEMENTS_SCHEMA, Input} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {PackagingComponent} from './packaging.component';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PackageUnitApiService} from '../../../../services/package-unit-api/package-unit-api.service';
import {PackageUnitApiServiceMock} from '../../../../services/package-unit-api/package-unit-api.service.mock';
import {PackagingLabelsService} from '../../../../services/packaging-labels/packaging-labels.service';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {Item} from '../../../../models/item.model';
import {ItemService} from '../../../../item-management/services/item.service';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {ItemServiceMock} from '../../../../item-management/services/item.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {CatalogPermissionsUtilityService} from '../../../../services/catalog-permissions-utility/catalog-permissions-utility.service';
import {CatalogPermissionsUtilityServiceMock} from '../../../../services/catalog-permissions-utility/catalog-permissions-utility.service.mock';

describe('PackagingComponent', () => {
  let component: PackagingComponent;
  let fixture: ComponentFixture<PackagingComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        PackagingComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock },
        LoaderService,
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: PackageUnitApiService, useClass: PackageUnitApiServiceMock},
        PackagingLabelsService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ItemService, useClass: ItemServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock },
        {provide: CatalogPermissionsUtilityService, useClass: CatalogPermissionsUtilityServiceMock},
        ItemUpdateService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingComponent);
    component = fixture.componentInstance;
    component.item = new Item();
    component.item.implant = 'y';
    component.isReadOnly = true;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
