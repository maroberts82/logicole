import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UnspscCriticalItemCategoryMapDetailComponent} from './unspsc-critical-item-category-map-detail.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {AbiTaxonomyApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {AbiTaxonomyApiServiceMock} from '../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service.mock';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';


describe('UnspscCriticalItemCategoryMapDetailComponent', () => {
  let component: UnspscCriticalItemCategoryMapDetailComponent;
  let fixture: ComponentFixture<UnspscCriticalItemCategoryMapDetailComponent>;
  const loggerService: LoggerService = null;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [UnspscCriticalItemCategoryMapDetailComponent, NgForm],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UnspscCriticalItemCategoryMapDetailComponent);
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
