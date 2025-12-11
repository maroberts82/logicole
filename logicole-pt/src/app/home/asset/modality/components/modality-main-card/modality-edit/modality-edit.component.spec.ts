import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ModalityEditComponent } from './modality-edit.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {ModalityService} from '../../../services/modality.service';
import {ModalityServiceMock} from '../../../services/modality.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {ModalityApiService} from '../../../services/modality-api.service';
import {CommonComponentsModule, LcTextInputComponent} from '@lc-common-components';
import {LcDropdownComponent} from '../../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {ModalityApiServiceMock} from '../../../services/modality-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ModalityEditComponent', () => {
  let component: ModalityEditComponent;
  let fixture: ComponentFixture<ModalityEditComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule
      ],
      declarations: [
        ModalityEditComponent,
        LcTextInputComponent,
        LcDropdownComponent
      ],
      providers: [
        LoggerService,
        {provide: ModalityApiService, useClass: ModalityApiServiceMock},
        {provide: ModalityService, useClass: ModalityServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ModalityEditComponent);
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

