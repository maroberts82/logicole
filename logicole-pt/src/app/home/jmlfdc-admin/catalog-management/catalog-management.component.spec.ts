import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {CatalogManagementComponent} from './catalog-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CatalogManagementApiService} from './services/catalog-management-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../services/util.service';
import {FormsModule} from '@angular/forms';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {CatalogManagementApiServiceMock} from './services/catalog-management-api.service.mock';

describe('CatalogManagementComponent', () => {
  let component: CatalogManagementComponent;
  let fixture: ComponentFixture<CatalogManagementComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
      ],
      declarations: [CatalogManagementComponent],
      providers: [
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CatalogManagementApiService, useClass: CatalogManagementApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogManagementComponent);
    component = fixture.componentInstance;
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
