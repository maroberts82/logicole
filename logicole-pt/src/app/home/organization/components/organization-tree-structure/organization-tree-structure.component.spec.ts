import {waitForAsync, ComponentFixture, fakeAsync, TestBed} from '@angular/core/testing';

import {OrganizationTreeStructureComponent} from './organization-tree-structure.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {OrganizationService} from '../../services/organization.service';
import {OrganizationServiceMock} from '../../services/organization.service.mock';
import {OrganizationApiService} from '../../services/organization-api.service';
import {OrganizationApiServiceMock} from '../../services/organization-api.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {OrganizationTreeStructureApiService} from '../../services/organization-tree-structure-api.service';
import {OrganizationTreeStructureApiServiceMock} from '../../services/organization-tree-structure-api.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';

describe('OrganizationTreeStructureComponent', () => {
  let component: OrganizationTreeStructureComponent;
  let fixture: ComponentFixture<OrganizationTreeStructureComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule],
      declarations: [ OrganizationTreeStructureComponent ],
      providers: [
        LoggerService,
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: OrganizationTreeStructureApiService, useClass: OrganizationTreeStructureApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationTreeStructureComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  fakeAsync(t => {
    it('should create', () => {
      expect(component).toBeTruthy();
    });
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
