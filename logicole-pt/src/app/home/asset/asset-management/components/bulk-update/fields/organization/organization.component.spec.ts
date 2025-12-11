import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {OrganizationComponent} from './organization.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../../services/asset-management-bulk-update.service.mock';
import {AssetApiService} from '../../../../services/asset-api.service';
import {AssetApiServiceMock} from '../../../../services/asset-api.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('OrganizationComponent', () => {
  let component: OrganizationComponent;
  let fixture: ComponentFixture<OrganizationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        OrganizationComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
