import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {OrganizationRefListComponent} from './organization-ref-list.component';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {OrganizationApiService} from '../services/organization-api.service';
import {OrganizationApiServiceMock} from '../services/organization-api.service.mock';
import {OrganizationService} from '../services/organization.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';

describe('OrganizationRefListComponent', () => {
  let component: OrganizationRefListComponent;
  let fixture: ComponentFixture<OrganizationRefListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        OrganizationRefListComponent,
        LcDataWrapperComponent,
        LcButtonComponent
      ],
      providers: [
        OrganizationService, LoggerService, ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},

      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationRefListComponent);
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
