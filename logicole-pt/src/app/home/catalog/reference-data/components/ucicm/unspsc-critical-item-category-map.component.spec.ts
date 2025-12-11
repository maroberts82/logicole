import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UnspscCriticalItemCategoryMapComponent} from './unspsc-critical-item-category-map.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UnspscCriticalItemCategoryMapDetailComponent} from './ucicm-detail/unspsc-critical-item-category-map-detail.component';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CatalogLookupService} from '../../../../order/catalog/catalog-search/services/catalog-lookup.service';
import {CatalogLookupServiceMock} from '../../../../order/catalog/catalog-search/services/catalog-lookup.service.mock';
import {AbiTaxonomyApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {AbiTaxonomyApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('UnspscCriticalItemCategoryMapComponent', () => {
  let component: UnspscCriticalItemCategoryMapComponent;
  let fixture: ComponentFixture<UnspscCriticalItemCategoryMapComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule
      ],
      declarations: [
        UnspscCriticalItemCategoryMapDetailComponent,
        UnspscCriticalItemCategoryMapComponent,
        NgForm
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CatalogLookupService, useClass: CatalogLookupServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UnspscCriticalItemCategoryMapComponent);
    component = fixture.componentInstance;
    component.unspscCriticalItemCategoryMapWrapperComponent.populateDataList = function (testArray) {
    };
    component.unspscCriticalItemCategoryMapWrapperComponent.recordCount = 10;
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
