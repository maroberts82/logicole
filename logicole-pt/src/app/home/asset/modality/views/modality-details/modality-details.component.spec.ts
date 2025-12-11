import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ModalityDetailsComponent } from './modality-details.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {ModalityService} from '../../services/modality.service';
import {ModalityServiceMock} from '../../services/modality.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {Transition} from '@uirouter/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('ModalityDetailsComponent', () => {
  let component: ModalityDetailsComponent;
  let fixture: ComponentFixture<ModalityDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule ],
      declarations: [ ModalityDetailsComponent ],
      providers: [
        LoggerService,
        {provide: ModalityService, useClass: ModalityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ModalityDetailsComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});

