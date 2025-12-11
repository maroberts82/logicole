import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {NetContentComponent} from './net-content.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NetContentDetailComponent} from './net-content-detail/net-content-detail.component';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CatalogLookupService} from '../../../../order/catalog/catalog-search/services/catalog-lookup.service';
import {CatalogLookupServiceMock} from '../../../../order/catalog/catalog-search/services/catalog-lookup.service.mock';
import {AbiStagingManagementApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {AbiStagingManagementApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiServiceMock} from '../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';

describe('NetContentComponent', () => {
  let component: NetContentComponent;
  let fixture: ComponentFixture<NetContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule
      ],
      declarations: [
        NetContentComponent,
        NetContentDetailComponent,
        NgForm
      ],
      providers: [
        LoggerService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CatalogLookupService, useClass: CatalogLookupServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NetContentComponent);
    component = fixture.componentInstance;
    component.netContentWrapperComponent.populateDataList = function (testArray) {
    };
    component.netContentWrapperComponent.recordCount = 10;
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
