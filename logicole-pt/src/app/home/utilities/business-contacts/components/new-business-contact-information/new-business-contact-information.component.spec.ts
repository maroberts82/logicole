import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewBusinessContactInformationComponent} from './new-business-contact-information.component';
import {BusinessContactInformationComponent} from '../business-contact-information/business-contact-information.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule} from '@lc-test-modules';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {FormsModule} from '@angular/forms';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {BusinessContactsServiceMock} from '../../services/business-contacts.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {BusinessContactsApiServiceMock} from '../../services/business-contacts-api-service.mock';
import {BusinessContactsApiService} from '../../services/business-contacts-api-service';

describe('NewBusinessContactInformationComponent', () => {
  let component: BusinessContactInformationComponent;
  let fixture: ComponentFixture<BusinessContactInformationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        DragDropModule,
        FormsModule,
        DirectivesModule,
        PipesModule.forRoot()
      ],
      declarations: [
        BusinessContactInformationComponent
      ],
      providers: [
        LoggerService,
        {provide: BusinessContactsService, useClass: BusinessContactsServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: BusinessContactsApiService, useClass: BusinessContactsApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessContactInformationComponent);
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
