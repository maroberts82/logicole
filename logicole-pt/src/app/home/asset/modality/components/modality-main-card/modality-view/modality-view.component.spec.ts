import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ModalityViewComponent } from './modality-view.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {AssetClassificationApiService} from '../../../../classification/services/asset-classification-api.service';
import {AssetClassificationApiServiceMock} from '../../../../classification/services/asset-classification-api.service.mock';
import {ModalityService} from '../../../services/modality.service';
import {ModalityServiceMock} from '../../../services/modality.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ModalityViewComponent', () => {
  let component: ModalityViewComponent;
  let fixture: ComponentFixture<ModalityViewComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        PipesModule.forRoot()
      ],
      declarations: [ ModalityViewComponent ],
      providers: [
        LoggerService,
        {provide: AssetClassificationApiService, useClass: AssetClassificationApiServiceMock},
        {provide: ModalityService, useClass: ModalityServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ModalityViewComponent);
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
