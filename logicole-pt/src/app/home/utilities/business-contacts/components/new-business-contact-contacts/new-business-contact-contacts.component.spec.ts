import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewBusinessContactContactsComponent} from './new-business-contact-contacts.component';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommonComponentsModule} from '@lc-common-components';
import {BusinessContactsServiceMock} from '../../services/business-contacts.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {LoginService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {HttpTestModule} from '@lc-test-modules';
import {DragDropModule} from '@angular/cdk/drag-drop';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('NewBusinessContactContactsComponent', () => {
  let component: NewBusinessContactContactsComponent;
  let fixture: ComponentFixture<NewBusinessContactContactsComponent>;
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
        NewBusinessContactContactsComponent
      ],
      providers: [
        LoggerService,
        {provide: BusinessContactsService, useClass: BusinessContactsServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewBusinessContactContactsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, logger);
  }));
});
