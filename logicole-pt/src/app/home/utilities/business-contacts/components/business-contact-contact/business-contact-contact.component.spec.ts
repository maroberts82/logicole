import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommonComponentsModule} from '@lc-common-components';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {LoginService, NotificationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {FormsModule} from '@angular/forms';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {DirectivesModule} from '../../../../../directives/directives.module';

import {BusinessContactContactComponent} from './business-contact-contact.component';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {BusinessContactsServiceMock} from '../../services/business-contacts.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('BusinessContactContactComponent', () => {
  let component: BusinessContactContactComponent;
  let fixture: ComponentFixture<BusinessContactContactComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        DragDropModule,
        FormsModule,
        DirectivesModule,
        PipesModule.forRoot()
      ],
      declarations: [
        BusinessContactContactComponent
      ],
      providers: [
        LoggerService,
        {provide: BusinessContactsService, useClass: BusinessContactsServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessContactContactComponent);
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
