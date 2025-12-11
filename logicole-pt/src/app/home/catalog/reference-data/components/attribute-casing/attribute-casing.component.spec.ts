import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {AttributeCasingComponent} from './attribute-casing.component';
import {LoggerService} from '@lc-logger-service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AttributeCasingDetailComponent} from './attribute-casing-detail/attribute-casing-detail.component';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CatalogLookupService} from '../../../../order/catalog/catalog-search/services/catalog-lookup.service';
import {CatalogLookupServiceMock} from '../../../../order/catalog/catalog-search/services/catalog-lookup.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('AttributeCasingComponent', () => {
  let component: AttributeCasingComponent;
  let fixture: ComponentFixture<AttributeCasingComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule
      ],
      declarations: [
        AttributeCasingComponent,
        AttributeCasingDetailComponent,
        NgForm
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CatalogLookupService, useClass: CatalogLookupServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AttributeCasingComponent);
    component = fixture.componentInstance;
    component.attributeCasingWrapperComponent.populateDataList = function (testArray) {
    };
    component.attributeCasingWrapperComponent.recordCount = 10;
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
