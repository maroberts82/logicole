import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductNounDetailComponent} from './product-noun-detail.component';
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
import {AbiStagingManagementApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {AbiStagingManagementApiServiceMock} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service.mock';

describe('ProductNounDetailComponent', () => {
  let component: ProductNounDetailComponent;
  let fixture: ComponentFixture<ProductNounDetailComponent>;
  const loggerService: LoggerService = null;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProductNounDetailComponent, NgForm],
      providers: [
        LoggerService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProductNounDetailComponent);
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
