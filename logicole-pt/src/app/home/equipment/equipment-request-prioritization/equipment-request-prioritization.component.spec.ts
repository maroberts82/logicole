import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DragDropModule} from '@angular/cdk/drag-drop';

import {EquipmentRequestPrioritizationComponent} from './equipment-request-prioritization.component';
import {CommonComponentsModule} from '@lc-common-components';
import {EquipmentRequestPrioritizationService} from './services/equipment-request-prioritization.service';
import {EquipmentRequestPrioritizationServiceMock} from './services/equipment-request-prioritization.service.mock';
import {PrioritizationTotalCostPipe} from './services/request-prioritization-total-cost.pipe';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {PipesModule} from '../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {RequestService} from '../equipment-requests/services/request.service';
import {RequestServiceMock} from '../equipment-requests/services/request.service.mock';
import {RequestApiService} from '../equipment-requests/services/request-api.service';
import {RequestApiServiceMock} from '../equipment-requests/services/request-api.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';

describe('EquipmentRequestPrioritizationComponent', () => {
  let component: EquipmentRequestPrioritizationComponent;
  let fixture: ComponentFixture<EquipmentRequestPrioritizationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule,
        DragDropModule,
        PipesModule
      ],
      declarations: [
        EquipmentRequestPrioritizationComponent
      ],
      providers: [
        PrioritizationTotalCostPipe,
        FilterOnPipe,
        {provide: EquipmentRequestPrioritizationService, useClass: EquipmentRequestPrioritizationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentRequestPrioritizationComponent);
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
